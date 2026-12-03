import java.lang.invoke.MethodHandle;
import java.util.*;

public class Props {
    static MethodHandle[] decoders;
    static String[] versions;
    static long rejected;

    static void check(byte[] stream, int n, byte[] expected, Random r) throws Throwable {
        int start=r.nextInt(17);
        byte[] src=new byte[start+stream.length+r.nextInt(17)];
        r.nextBytes(src);System.arraycopy(stream,0,src,start,stream.length);
        byte[] dirty=new byte[n+32];r.nextBytes(dirty);
        byte[] ref=dirty.clone();
        var status=Differential.invoke(decoders[0],src,start,stream.length,ref,n);
        if (expected!=null && (status!=null || !Arrays.equals(ref,0,n,expected,0,n))) throw new AssertionError("oracle");
        if (status!=null) rejected++;
        for(int j=1;j<decoders.length;j++){
            byte[] out=dirty.clone();
            var actual=Differential.invoke(decoders[j],src,start,stream.length,out,n);
            if(!Objects.equals(actual,status) || (actual==null && !Arrays.equals(ref,0,n,out,0,n)) || !Arrays.equals(out,n,out.length,dirty,n,dirty.length))
                throw new AssertionError(versions[j]+" "+actual+" "+status+" n="+n);
        }
    }

    public static void main(String[] args) throws Throwable {
        versions=args;decoders=new MethodHandle[args.length];
        for(int i=0;i<args.length;i++)decoders[i]=Compare.decoder(args[i]);
        for(int seed=0;seed<20;seed++){
            Random r=new Random(0x5eedcafeL+65537L*seed);
            for(int i=0;i<5000;i++){
                var s=Differential.generate(r,i);
                byte[] body=s.tags.toByteArray(),wire=Differential.frame(s.n,body);
                check(wire,s.n,s.plain,r);
                var bad=Differential.mutate(r,wire,s.n,body);
                check(bad.stream(),bad.expected(),null,r);
            }
        }
        // Every 2/3-byte progression across at least two windows, followed by a long literal.
        for(int mask=0;mask<65536;mask++){
            Random r=new Random(mask);var s=new Differential.Stream();
            s.literal(r,72);
            for(int i=0;i<16;i++)s.literal(r,1+((mask>>>i)&1));
            s.literal(r,831);
            check(Differential.frame(s.n,s.tags.toByteArray()),s.n,s.plain,r);
        }
        System.out.println("passed 100000 valid, 100000 mutated ("+rejected+" rejected), 65536 boundary patterns; 32-byte guards checked");
    }
}
