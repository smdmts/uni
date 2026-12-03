import java.io.*;
import java.lang.invoke.MethodHandle;
import java.nio.file.*;
import java.util.*;


public class Differential {
    static final int[] boundaries = {1, 2, 5, 6, 7, 8, 9, 15, 16, 17, 23, 24, 25, 31, 32,
            59, 60, 61, 63, 64, 65, 71, 72, 73, 127, 128, 129, 255, 256, 257};
    static final int[] distances = {1, 2, 4, 7, 8, 9, 15, 16, 17, 63, 64, 65, 255, 256, 257,
            2047, 2048, 65535, 65536};
    static final String[] modes = {"valid", "mutated", "bad_offset", "disjoint_shared_array", "overlapping_arrays"};
    static final Stats[] stats = new Stats[modes.length];
    static MethodHandle old, cur;
    static int cases, nativeErrors;

    static class Stats {
        long n, bothSuccess, bothThrew, status, error, successOutput, failureOutput, guard, oracle, validPrefix;
        int minCounterexample = Integer.MAX_VALUE;
    }
    record Error(String type, String message) {}

    static int pick(Random r, int[] xs) { return xs[r.nextInt(xs.length)]; }
    static byte[] frame(int size, byte[] body) {
        var out = new ByteArrayOutputStream();
        int n = size;
        while (n >= 128) { out.write(n | 128); n >>>= 7; }
        out.write(n);
        out.writeBytes(body);
        return out.toByteArray();
    }
    static class Stream {
        byte[] plain = new byte[512];
        int n;
        ByteArrayOutputStream tags = new ByteArrayOutputStream();
        void reserve(int add) {
            if (n + add > plain.length) plain = Arrays.copyOf(plain, Math.max(n + add, plain.length * 2));
        }
        void literal(Random random, int len) {
            if (len == 0) return;
            reserve(len);
            int x = len - 1;
            if (x < 60) tags.write(x << 2);
            else {
                int width = (32 - Integer.numberOfLeadingZeros(x) + 7) / 8;
                tags.write((59 + width) << 2);
                for (int b = 0; b < width; b++) tags.write(x >>> (8 * b));
            }
            byte[] data = new byte[len];
            random.nextBytes(data);
            tags.writeBytes(data);
            System.arraycopy(data, 0, plain, n, len);
            n += len;
        }
        void copy(Random r, int form, int len) {
            int max = Math.min(n, form == 1 ? 2047 : form == 2 ? 65535 : n);
            int off = r.nextBoolean() ? 1 + r.nextInt(max) : Math.min(max, pick(r, distances));
            if (form == 1) tags.write(((off >>> 8) << 5) | ((len - 4) << 2) | 1);
            else tags.write(((len - 1) << 2) | (form == 2 ? 2 : 3));
            for (int b = 0; b < form; b++) tags.write(off >>> (8 * b));
            reserve(len);
            for (int i = 0; i < len; i++) { plain[n] = plain[n - off]; n++; }
        }
    }
    static Stream generate(Random r, int index) {
        Stream s = new Stream();
        if (index % 97 == 0) return s;
        int initial = index % 512 == 1 ? 65535 + r.nextInt(3) : pick(r,boundaries);
        s.literal(r, initial);
        if (index % 4 != 0) {
            int count = r.nextInt(72);
            for (int i = 0; i < count; i++) {
                switch (r.nextInt(8)) {
                case 0, 1 -> s.literal(r, 1 + r.nextInt(6));
                case 2 -> s.literal(r, pick(r,boundaries));
                case 3, 4 -> s.copy(r,1,4+r.nextInt(8));
                case 5, 6 -> s.copy(r,2,1+r.nextInt(64));
                default -> s.copy(r,4,1+r.nextInt(64));
                }
            }
        }
        return s;
    }
    record Test(byte[] stream, int expected) {}
    static Test mutate(Random r, byte[] encoded, int n, byte[] tags) {
        byte[] changed = encoded.clone();
        switch (r.nextInt(9)) {
        case 0 -> changed = Arrays.copyOf(changed, r.nextInt(changed.length));
        case 1 -> changed[r.nextInt(changed.length)] ^= (byte)(1 << r.nextInt(8));
        case 2 -> { for (int i = 0; i < 1+r.nextInt(4); i++) changed[r.nextInt(changed.length)] = (byte)r.nextInt(); }
        case 3 -> { int pos = r.nextInt(changed.length); System.arraycopy(changed,pos+1,changed,pos,changed.length-pos-1); changed = Arrays.copyOf(changed,changed.length-1); }
        case 4 -> { int pos = r.nextInt(changed.length+1); changed = Arrays.copyOf(changed,changed.length+1); System.arraycopy(changed,pos,changed,pos+1,changed.length-pos-1); changed[pos]=(byte)r.nextInt(); }
        case 5 -> n = Math.max(0,n + (r.nextBoolean() ? 1 : -1));
        case 6 -> { n += 1+r.nextInt(64); changed=frame(n,tags); }
        case 7 -> { byte[] noise = new byte[r.nextInt(200)]; r.nextBytes(noise); n=r.nextInt(400); changed=frame(n,noise); }
        case 8 -> { changed=Arrays.copyOf(changed,changed.length+5); Arrays.fill(changed,changed.length-5,changed.length,(byte)255); }
        }
        return new Test(changed,n);
    }
    static Error invoke(MethodHandle h, byte[] src, int start, int len, byte[] out, int n) throws Throwable {
        try { h.invokeExact(src,start,len,out,n); return null; }
        catch (RuntimeException e) { return new Error(e.getClass().getName(),e.getMessage()); }
    }
    static void check(int mode, byte[] wire, int n, byte[] expected, boolean prefix, Random r, long seed, int index) throws Throwable {
        Stats z = stats[mode];
        int gap = r.nextInt(17), slack = r.nextInt(81);
        boolean shared = mode == 3 || mode == 4;
        int offset = mode == 3 ? n + gap : mode == 4 ? r.nextInt(Math.max(1,n)) : gap;
        int len = shared ? Math.max(n+slack,offset+wire.length+gap) : n+slack;
        byte[] init = new byte[len];
        if (index % 3 == 1) Arrays.fill(init,(byte)0x5a);
        else if (index % 3 == 2) r.nextBytes(init);
        byte[] src = shared ? init : new byte[offset+wire.length+gap];
        if (!shared) r.nextBytes(src);
        System.arraycopy(wire,0,src,offset,wire.length);
        byte[] a=init.clone(), b=init.clone();
        Error x=invoke(old,shared ? a : src,offset,wire.length,a,n);
        Error y=invoke(cur,shared ? b : src,offset,wire.length,b,n);
        z.n++;
        if ((x==null)!=(y==null)) z.status++;
        if (x!=null && y!=null) {
            z.bothThrew++;
            if (!x.equals(y)) z.error++;
            if (!Arrays.equals(a,b)) z.failureOutput++;
        }
        if (x==null && y==null) {
            z.bothSuccess++;
            if (!Arrays.equals(a,b)) z.successOutput++;
        }
        if (!Arrays.equals(a,n,len,init,n,len) || !Arrays.equals(b,n,len,init,n,len)) z.guard++;
        if (expected!=null && !prefix && (x!=null || y!=null || !Arrays.equals(a,0,n,expected,0,n) || !Arrays.equals(b,0,n,expected,0,n))) z.oracle++;
        if (prefix && (!Arrays.equals(a,0,expected.length,expected,0,expected.length)
                    || !Arrays.equals(b,0,expected.length,expected,0,expected.length))) z.validPrefix++;
        if ((!Arrays.equals(a,b) || !Objects.equals(x,y)) && wire.length < z.minCounterexample) {
            z.minCounterexample = wire.length;
            int diff = Arrays.mismatch(a,b);
            String name = "witness-"+modes[mode];
            Files.write(Path.of(name+".snappy"),wire);
            Files.writeString(Path.of(name+".txt"), String.format(
              "seed=%d index=%d source_offset=%d wire_bytes=%d expected=%d first_diff=%d old_byte=%d new_byte=%d old_error=%s new_error=%s%n",seed,index,offset,wire.length,n,diff,diff<0?-1:a[diff]&255,diff<0?-1:b[diff]&255,x,y));
        }
    }
    public static void main(String[] args) throws Throwable {
        old=Compare.decoder(args[0]); cur=Compare.decoder(args[1]);
        Arrays.setAll(stats,i -> new Stats());
        for (int run = 0; run < 20; run++) {
            long seed = 0x5eedcafeL + 65537L*run;
            var r = new Random(seed);
            for (int i=0;i<5000;i++) {
                var s=generate(r,i); var tags=s.tags.toByteArray(); var data=frame(s.n,tags);
                byte[] plain=Arrays.copyOf(s.plain,s.n);
                check(0,data,s.n,plain,false,r,seed,i);
                var m=mutate(r,data,s.n,tags);
                check(1,m.stream,m.expected,null,false,r,seed,i);
                int extra=pick(r,boundaries), invalidLen;
                var bad=new ByteArrayOutputStream(); bad.writeBytes(tags);
                if (r.nextBoolean()) {bad.write(1); bad.write(0); invalidLen=4;}
                else {bad.write(3); int off=s.n+1; for(int b=0;b<4;b++) bad.write(off >>> (8*b)); invalidLen=1;}
                var tail = new Stream(); tail.literal(r,extra); bad.writeBytes(tail.tags.toByteArray());
                int claimed=s.n+invalidLen+extra;
                check(2,frame(claimed,bad.toByteArray()),claimed,plain,true,r,seed,i);
                if ((i & 7)==(run & 7)) check(3,data,s.n,plain,false,r,seed,i);
                if ((i & 15)==(run & 15) && s.n>0) check(4,data,s.n,null,false,r,seed,i);
                cases++;
            }
        }
        var summary = new StringBuilder("group,cases,both_success,both_threw,status_diff,exception_diff,success_buffer_diff,failure_buffer_diff,guard_violation,oracle_violation,pre_error_prefix_violation\n");
        for (int i=0;i<modes.length;i++) {
            var z=stats[i];
            summary.append(String.format("%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",modes[i],z.n,z.bothSuccess,z.bothThrew,z.status,z.error,z.successOutput,z.failureOutput,z.guard,z.oracle,z.validPrefix));
        }
        Files.writeString(Path.of("properties.csv"),summary);
        System.out.print(summary);
        System.out.printf("%d generated streams, 20 fixed seeds, %n",cases);
    }
}
