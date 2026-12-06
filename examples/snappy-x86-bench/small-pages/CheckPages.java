import java.io.BufferedReader;
import java.lang.invoke.MethodHandle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Random;

public class CheckPages {
    public static void main(String[] args) throws Throwable {
        MethodHandle[] decoders={Compare.decoder("pr1"),Compare.decoder("pr2"),Compare.decoder("pr3")};
        int rows=0, valid=0, shared=0;
        var random=new Random(20261206);
        try (BufferedReader cases=Files.newBufferedReader(Path.of(args[0]));
             BufferedReader answers=Files.newBufferedReader(Path.of(args[1]))) {
            String record;
            while ((record=cases.readLine())!=null) {
                rows++;
                String[] in=record.split(":",-1);
                int limit=Integer.parseInt(in[0]);
                byte[] wire=HexFormat.of().parseHex(in[1]);
                String expected=answers.readLine();
                boolean ok=!expected.equals("reject");
                byte[] bytes=ok ? HexFormat.of().parseHex(expected.split(":",-1)[5]) : null;
                if (ok) valid++;
                boolean alias=rows%4==0;
                int off=random.nextInt(33)+(alias ? limit : 0);
                byte[] input=new byte[off+wire.length+random.nextInt(33)];
                random.nextBytes(input);
                System.arraycopy(wire,0,input,off,wire.length);
                byte[] destination=alias ? input : new byte[limit+32];
                if (alias) shared++;
                else random.nextBytes(destination);
                String firstError=null;
                for (int i=0; i<decoders.length; i++) {
                    byte[] dst=destination.clone(), src=alias ? dst : input.clone();
                    String error=null;
                    try {
                        decoders[i].invokeExact(src,off,wire.length,dst,limit);
                    } catch (RuntimeException ex) {
                        error=ex.getClass().getName()+": "+ex.getMessage();
                    }
                    if (ok!=(error==null) || (ok && !Arrays.equals(dst,0,limit,bytes,0,bytes.length))
                        || !Arrays.equals(dst,limit,dst.length,destination,limit,destination.length)
                        || (!alias && !Arrays.equals(input,src))) throw new AssertionError("row "+rows+", decoder "+i);
                    if (i==0) firstError=error;
                    else if (!java.util.Objects.equals(error,firstError)) throw new AssertionError("exception on row "+rows);
                }
            }
            if (answers.readLine()!=null) throw new AssertionError("extra oracle record");
        }
        System.out.printf("%d records, %d valid, %d rejected, %d disjoint slices sharing the output array%n",rows,valid,rows-valid,shared);
    }
}
