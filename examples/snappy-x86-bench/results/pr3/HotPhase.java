public class HotPhase {
    public static void main(String[] args) throws Throwable {
        int fork = Integer.parseInt(args[0]);
        Rare.init();
        Rare.Stream s = new Rare.Stream();
        s.literal(new byte[256]);
        for (int i=0; i<80; i++) s.pair(2,1,64,i);
        for (int i=0; i<96; i++) s.copy(12,32,2);
        byte[] in = s.encoded(), out = new byte[s.op];
        if (!s.selected(in)) throw new AssertionError("not selected");
        for (int i=0; i<24_000; i++) {
            for (int j=0; j<4; j++) {
                int v = (fork+i+j)%4;
                Rare.dec[v].invokeExact(in, 0, in.length, out, s.op);
                Rare.sink += out[s.op-1];
            }
        }
        Rare.bench(fork);
    }
}
