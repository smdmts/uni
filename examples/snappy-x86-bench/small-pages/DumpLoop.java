import wvlet.uni.io.codec.Snappy;
import wvlet.uni.io.codec.SnappyCompressor;
import java.util.Random;

public class DumpLoop {
    static volatile int sink;
    public static void main(String[] args) {
        byte[][] inputs = new byte[12][];
        int[] sizes={128,256,512,1024,4095,4096,4097,8192,16384,256,2048,65536};
        byte[] out=new byte[65536];
        var rng=new Random(1703);
        for(int i=0;i<inputs.length;i++){
            byte[] data=new byte[sizes[i]];
            rng.nextBytes(data);
            for(int k=32;k<data.length;k++) if((k%11)<8) data[k]=data[k-32];
            inputs[i]=SnappyCompressor.compress(data,data.length);
        }
        for(int r=0;r<6000;r++) for(int i=0;i<inputs.length;i++){
            Snappy.decompressInto(inputs[i],0,inputs[i].length,out,sizes[i]);
            sink+=out[sizes[i]-1];
        }
    }
}
