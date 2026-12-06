import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.util.*;

public class SmallPages extends Distribution {
    record Item(String id, Compare.Page page) {}

    static String sizeBand(int size) {
        if (size < 4096) return "under4K";
        if (size < 65536) return "under64K";
        return "64Kplus";
    }

    static Work group(String name, String band, List<Compare.Page> pages) {
        long bytes = pages.stream().mapToLong(Compare.Page::raw).sum();
        return new Work(name, band, pages.toArray(Compare.Page[]::new), bytes, 0);
    }

    static List<Work> tables(List<Work> sample) throws Exception {
        List<Item> rows = new ArrayList<>();
        List<Work> grouped = new ArrayList<>();
        for (String table : TABLES) {
            Map<String,List<Compare.Page>> bands = new LinkedHashMap<>();
            for (var col : ColumnData.read(table).entrySet()) {
                Compare.Page[] pages = col.getValue().pages();
                for (int i=0; i<pages.length; i++) {
                    Compare.Page p = pages[i];
                    rows.add(new Item(col.getKey()+"@"+i, p));
                    bands.computeIfAbsent(sizeBand(p.raw()), k -> new ArrayList<>()).add(p);
                }
            }
            bands.forEach((band,pages) -> grouped.add(group(table, band, pages)));
        }
        Collections.shuffle(rows, new Random(20261205));
        for (Item row : rows.subList(0, SAMPLES)) {
            sample.add(group(row.id(), sizeBand(row.page().raw()), List.of(row.page())));
        }
        return grouped;
    }

    static void checkOutputs(Work g) throws Throwable {
        for (Compare.Page p : g.pages()) {
            for (int i=0; i<3; i++) {
                decode[i].invokeExact(p.src(), p.start(), p.len(), out[i], p.raw());
                if (!Arrays.equals(out[0], 0, p.raw(), out[i], 0, p.raw())) {
                    throw new AssertionError(g.name());
                }
            }
        }
    }

    static void measure(PrintWriter csv, String kind, List<Work> groups, int fork, int rounds,
                        long target, int minReps) throws Throwable {
        for (int r=0; r<rounds; r++) {
            var order = new ArrayList<>(groups);
            Collections.shuffle(order, new Random(49157L + fork*17+r));
            for (Work g : order) {
                timed(csv, kind, fork, r, groups.indexOf(g), g,
                      Math.max(minReps, repetitions(g.bytes(), target)), true);
            }
            csv.flush();
        }
    }

    public static void main(String[] args) throws Throwable {
        int fork = Integer.parseInt(args[0]);
        boolean isBlock = args[1].equals("blocks");
        // Compare.decoder's two word-enabled slots load the original PR and the candidate.
        String[] slots = {"pr1", "pr2", "pr3"};
        for (int i=0; i<3; i++) {
            int v=(fork+i)%3;
            decode[v]=Compare.decoder(slots[v]);
        }
        NAMES[0]="pr1";
        NAMES[1]="original";
        NAMES[2]="candidate";
        cpu.setThreadCpuTimeEnabled(true);
        List<Work> sample=new ArrayList<>();
        List<Work> groups=isBlock ? blocks() : tables(sample);
        int max=groups.stream().flatMap(g -> Arrays.stream(g.pages())).mapToInt(Compare.Page::raw).max().orElseThrow();
        out=new byte[3][max];
        if (fork==0) for (Work g : groups) checkOutputs(g);
        for (int r=0; r<60; r++) for (Work g : groups) {
            var pages=g.pages();
            var page=pages[(int)((long)r*(pages.length-1)/59)];
            for (int i=0; i<3; i++) {
                int v=(r+fork+i)%3;
                pass(decode[v],new Compare.Page[]{page},out[v],repetitions(page.raw(),16384));
            }
        }
        for (int r=0; r<2; r++) for (Work g : groups) for (int i=0; i<3; i++) {
            int v=(r+fork+i)%3;
            pass(decode[v],g.pages(),out[v],isBlock ? repetitions(g.bytes(),262144) : 1);
        }
        System.err.printf("Warm-up complete at %d ms%n", ManagementFactory.getRuntimeMXBean().getUptime());
        try (var csv=new PrintWriter(args[1]+"-"+fork+".csv")) {
            csv.println("kind,fork,round,name,band,pages,unused,bytes,reps,version,position,wall_ns,cpu_ns");
            if (isBlock) {
                measure(csv,"blocks",groups,fork,6,2097152,1);
            } else {
                for (String band : List.of("under4K","under64K","64Kplus")) {
                    var subset=groups.stream().filter(g -> g.route().equals(band)).toList();
                    boolean large=band.equals("64Kplus");
                    measure(csv,"real",subset,fork,large ? 2 : 6,large ? 524288 : 8388608,1);
                }
            }
            measure(csv,"sample",sample,fork,6,131072,2);
        }
    }
}
