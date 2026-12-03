import java.io.PrintWriter;
import java.lang.invoke.MethodHandle;
import java.lang.management.ManagementFactory;
import java.util.*;

public class SimdBench {
    static final String[] NAMES = System.getProperty("variants").split(",");
    static final String[] TABLES = System.getProperty("tables").split(",");
    static final java.lang.management.ThreadMXBean CPU = ManagementFactory.getThreadMXBean();
    static final MethodHandle[] DEC = new MethodHandle[NAMES.length];
    static volatile int sink;

    static void pass(MethodHandle decoder, Compare.Page[] pages, byte[] out) throws Throwable {
        for (var p : pages) decoder.invokeExact(p.src(),p.start(),p.len(),out,p.raw());
        sink += out[pages[pages.length - 1].raw() - 1];
    }
    static void verify(Compare.Input input, byte[][] out) throws Throwable {
        for (var p : input.pages()) {
            for (int v = 0; v < NAMES.length; v++) {
                DEC[v].invokeExact(p.src(),p.start(),p.len(),out[v],p.raw());
                if (v!=0 && !Arrays.equals(out[0],0,p.raw(),out[v],0,p.raw()))
                    throw new AssertionError(NAMES[v]+" "+input.name());
            }
        }
        System.err.println("verified "+input.name()+" "+input.pages().length+" pages");
    }
    public static void main(String[] args) throws Throwable {
        int fork = Integer.parseInt(args[0]);
        if (!CPU.isCurrentThreadCpuTimeSupported()) throw new AssertionError("thread CPU time unavailable");
        if (!CPU.isThreadCpuTimeEnabled()) CPU.setThreadCpuTimeEnabled(true);
        var inputs = new ArrayList<Compare.Input>();
        for (var name : TABLES) inputs.add((name.equals("fixed8") || name.equals("mixed8")) ? RecordPages.make(name) : name.equals("random_bytes") || name.equals("repeated_byte") ? Compare.synthetic(name.equals("random_bytes")) : Compare.parquet(name));
        int max = inputs.stream().flatMap(t->Arrays.stream(t.pages())).mapToInt(Compare.Page::raw).max().orElseThrow();
        byte[][] out = new byte[NAMES.length][max];
        for (int v=0; v<NAMES.length; v++) {
            int id = (v+fork)%NAMES.length;
            DEC[id] = Compare.decoder(NAMES[id]);
        }
        for (var t : inputs) verify(new Compare.Input(t.name(),t.warm(),t.warm(),0),out);
        for (int r=0; r<60; r++)
            for (var input : inputs)
                for (int k=0; k<NAMES.length; k++) {
                    int v=(fork+r+k)%NAMES.length;
                    pass(DEC[v],input.warm(),out[v]);
                }
        if (inputs.stream().noneMatch(t -> t.name().equals("fixed8"))) {
            for(int r=0; r<2; r++)
                for(var input: inputs)
                    for(int k=0; k<NAMES.length; k++){
                        int v=(fork+(r==0?k:NAMES.length-1-k))%NAMES.length;
                        pass(DEC[v],input.pages(),out[v]);
                    }
            System.err.println("full corpus priming complete");
        }
        System.err.printf("warmed fork %d at %d ms%n",fork,ManagementFactory.getRuntimeMXBean().getUptime());
        try (var csv = new PrintWriter("measure-"+fork+".csv")) {
            csv.println("fork,round,table,variant,position,raw_bytes,pages,wall_ns,cpu_ns");
            for (int r=0; r<Integer.getInteger("rounds",4); r++)
                for (int t=0; t<inputs.size(); t++) {
                    int tableIndex=(t+fork)%inputs.size();
                    var input=inputs.get(tableIndex);
                    for (int k=0; k<NAMES.length; k++) {
                        int v=(fork+tableIndex+(r%2==0?k:NAMES.length-1-k))%NAMES.length;
                        long cpu=CPU.getCurrentThreadCpuTime();
                        long wall=System.nanoTime();
                        pass(DEC[v],input.pages(),out[v]);
                        long elapsed=System.nanoTime()-wall;
                        long cpuTime=CPU.getCurrentThreadCpuTime()-cpu;
                        if (cpuTime<=0 || elapsed<=0) throw new AssertionError("clock");
                        csv.printf(Locale.ROOT,"%d,%d,%s,%s,%d,%d,%d,%d,%d%n",fork,r,input.name(),NAMES[v],k,input.bytes(),input.pages().length,elapsed,cpuTime);
                    }
                    csv.flush();
                }
        }
        System.err.printf("timing done fork %d at %d ms%n",fork,ManagementFactory.getRuntimeMXBean().getUptime());
        if (fork==0) for (var input : inputs) verify(input,out);
    }
}
