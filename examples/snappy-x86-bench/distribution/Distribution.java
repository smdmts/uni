import java.io.PrintWriter;
import java.lang.invoke.MethodHandle;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import wvlet.uni.io.codec.SnappyCompressor;
import wvlet.uni.io.codec.SnappyWordLoop;

public class Distribution {
    static final String[] TABLES = {"lineitem","orders","partsupp","customer","part","store_sales"};
    static final String[] NAMES = {"pr1", "pr3", "repeat-pr1"};
    static final MethodHandle[] decode = new MethodHandle[3];
    static final java.lang.management.ThreadMXBean cpu = ManagementFactory.getThreadMXBean();
    static final int SAMPLES = 768;
    static byte[][] out;
    static volatile int sink;

    record Work(String name, String route, Compare.Page[] pages, long bytes, int hits) {}
    record Row(String column, int index, boolean hit, Compare.Page page) {}

    static boolean hit(Compare.Page p) {
        int pos = p.start(), end = pos + p.len();
        while ((p.src()[pos++] & 128) != 0) {}
        return SnappyWordLoop.prefersWords(p.src(), pos, end);
    }

    static Work work(String name, String route, List<Compare.Page> pages) {
        long bytes = 0;
        int hits = 0;
        for (var p : pages) {
            bytes += p.raw();
            if (hit(p)) hits++;
        }
        return new Work(name, route, pages.toArray(Compare.Page[]::new), bytes, hits);
    }

    static long repetitions(long bytes, long target) {
        return Math.max(1, (target + bytes - 1) / bytes);
    }

    static void pass(MethodHandle decoder, Compare.Page[] pages, byte[] dst, long repeats) throws Throwable {
        for (long i = 0; i < repeats; i++) {
            for (var p : pages) decoder.invokeExact(p.src(), p.start(), p.len(), dst, p.raw());
            sink += dst[pages[pages.length - 1].raw() - 1];
        }
    }

    static void verify(Work g) throws Throwable {
        for (var p : g.pages()) {
            for (int v = 0; v < 2; v++) decode[v].invokeExact(p.src(), p.start(), p.len(), out[v], p.raw());
            if (!Arrays.equals(out[0], 0, p.raw(), out[1], 0, p.raw())) throw new AssertionError(g.name());
        }
    }

    static List<Work> real(List<Row> rows) throws Exception {
        var groups = new ArrayList<Work>();
        for (String table : TABLES) {
            for (var entry : ColumnData.read(table).entrySet()) {
                var accepted = new ArrayList<Compare.Page>();
                var rejected = new ArrayList<Compare.Page>();
                var pages = entry.getValue().pages();
                for (int i=0; i<pages.length; i++) {
                    boolean chosen = hit(pages[i]);
                    (chosen ? accepted : rejected).add(pages[i]);
                    rows.add(new Row(entry.getKey(), i, chosen, pages[i]));
                }
                if (!accepted.isEmpty()) groups.add(work(entry.getKey(), "selected", accepted));
                if (!rejected.isEmpty()) groups.add(work(entry.getKey(), "general", rejected));
            }
        }
        return groups;
    }

    static List<Work> blocks() throws Exception {
        var groups = new ArrayList<Work>();
        for (String family : List.of("scala","markdown","json","random")) {
            byte[] source = family.equals("random") ? null : Files.readAllBytes(Path.of(family + ".bin"));
            for (int size : new int[]{128,256,512,1024,4096,16384,65536}) {
                var pages = new ArrayList<Compare.Page>();
                var rng = new Random(20261205L + size);
                for (int i=0; i<64; i++) {
                    byte[] raw = new byte[size];
                    if (source == null) rng.nextBytes(raw);
                    else System.arraycopy(source, rng.nextInt(source.length - size + 1), raw, 0, size);
                    byte[] wire = SnappyCompressor.compress(raw, size);
                    pages.add(new Compare.Page(wire, 0, wire.length, size));
                }
                groups.add(work(family + "." + size, "mixed", pages));
            }
        }
        return groups;
    }

    static void timed(PrintWriter csv, String kind, int fork, int round, int idx, Work g,
                      long reps, boolean repeatControl) throws Throwable {
        int variants = repeatControl ? 3 : 2;
        for (int k=0; k<variants; k++) {
            int slot = round%2==0 ? k : variants-1-k;
            int v = Math.floorMod(fork + idx + round/2 + slot, variants);
            long c = cpu.getCurrentThreadCpuTime();
            long start = System.nanoTime();
            pass(decode[v], g.pages(), out[v], reps);
            long elapsed = System.nanoTime() - start;
            long used = cpu.getCurrentThreadCpuTime() - c;
            csv.printf(Locale.ROOT,"%s,%d,%d,%s,%s,%d,%d,%d,%d,%s,%d,%d,%d%n", kind, fork, round,
                       g.name(), g.route(), g.pages().length, g.hits(), g.bytes(), reps, NAMES[v], k, elapsed, used);
        }
    }

    public static void main(String[] args) throws Throwable {
        int fork = Integer.parseInt(args[0]);
        boolean small = args[1].equals("blocks");
        for (int i=0; i<2; i++) {
            int v = (fork+i)%2;
            decode[v] = Compare.decoder(NAMES[v]);
        }
        decode[2] = decode[0];
        cpu.setThreadCpuTimeEnabled(true);
        var rows = new ArrayList<Row>();
        List<Work> groups = small ? blocks() : real(rows);
        int max = groups.stream().flatMap(g -> Arrays.stream(g.pages())).mapToInt(Compare.Page::raw).max().orElseThrow();
        out = new byte[3][max];
        if (fork == 0) for (Work g : groups) verify(g);
        var sample = new ArrayList<Work>();
        Collections.shuffle(rows, new Random(20261205));
        for (Row r : rows.subList(0, Math.min(rows.size(), SAMPLES))) {
            sample.add(work(r.column()+"@"+r.index(), r.hit() ? "selected" : "general", List.of(r.page())));
        }
        for (int i=0; i<30; i++) for (Work g : groups) {
            var pts = g.pages();
            var p = pts[(int)((long)i*(pts.length-1)/29)];
            for (int j=0;j<2;j++) {
                int v=(j+i+fork)%2;
                pass(decode[v], new Compare.Page[]{p}, out[v], repetitions(p.raw(), 16384));
            }
        }
        for (int i=0; i<2; i++) for (Work g : groups) for (int k=0; k<2; k++) {
            int v=(i+k+fork)%2;
            pass(decode[v],g.pages(),out[v],small ? repetitions(g.bytes(), 262144) : 1);
        }
        System.err.printf("warm complete %s fork %d at %d ms%n", args[1], fork,
                          ManagementFactory.getRuntimeMXBean().getUptime());
        try (var csv = new PrintWriter(args[1]+"-"+fork+".csv")) {
            csv.println("kind,fork,round,name,route,pages,hits,bytes,reps,version,position,wall_ns,cpu_ns");
            for (int r=0;r<(small?6:2);r++) {
                var order = new ArrayList<>(groups);
                Collections.shuffle(order,new Random(49157L + fork*17 + r));
                for (Work g : order) {
                    timed(csv,args[1],fork,r,groups.indexOf(g),g,
                          repetitions(g.bytes(),small?2097152:524288),small);
                }
                csv.flush();
            }
            for (int r=0;r<6;r++) {
                var order = new ArrayList<>(sample);
                Collections.shuffle(order,new Random(7193L + 13*fork + r));
                for (Work g : order) {
                    timed(csv,"pages",fork,r,sample.indexOf(g),g,
                          Math.max(2,repetitions(g.bytes(),131072)),true);
                }
                csv.flush();
            }
        }
        System.err.printf("timing complete at %d ms%n", ManagementFactory.getRuntimeMXBean().getUptime());
    }
}
