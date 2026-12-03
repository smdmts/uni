import java.io.*;
import java.util.*;
import java.lang.invoke.*;
import wvlet.uni.io.codec.SnappyWordLoop;

public class Rare {
    static class Stream {
        byte[] raw=new byte[1<<20]; int op;
        final ByteArrayOutputStream tags=new ByteArrayOutputStream();
        void literal(byte... bytes){
            int l=bytes.length-1;
            if(l<60)tags.write(l<<2);
            else{
                int n=(32-Integer.numberOfLeadingZeros(l)+7)/8;
                tags.write((59+n)<<2);for(int i=0;i<n;i++)tags.write(l>>>(8*i));
            }
            tags.writeBytes(bytes);System.arraycopy(bytes,0,raw,op,bytes.length);op+=bytes.length;
        }
        void copy(int len,int off,int form){
            tags.write(form==1? ((off>>>8)<<5)|((len-4)<<2)|1:((len-1)<<2)|2);
            tags.write(off); if(form==2)tags.write(off>>>8);
            for(int i=0;i<len;i++){raw[op]=raw[op-off];op++;}
        }
        void pair(int lit,int form,int off,int i){
            byte[] b=new byte[lit];b[0]=(byte)(i*91);if(lit==2)b[1]=(byte)(i*23);literal(b);copy(8-lit,off,form);
        }
        byte[] encoded(){
            var s=new ByteArrayOutputStream();int n=op;
            do{int b=n&127;n>>>=7;s.write(n==0?b:b|128);}while(n!=0);
            s.writeBytes(tags.toByteArray());return s.toByteArray();
        }
        boolean selected(byte[] in){int i=0;while((in[i++]&128)!=0){}return SnappyWordLoop.prefersWords(in,i,in.length);}
    }
    static final String[] tags={"main","pr1","pr2","pr3"};
    static final MethodHandle[] dec=new MethodHandle[tags.length];
    static void init()throws Exception{for(int i=0;i<tags.length;i++)dec[i]=Compare.decoder(tags[i]);}
    static void validate(Stream s,byte[] in) throws Throwable{
        for(var h:dec){
            byte[] out=new byte[s.op+32];Arrays.fill(out,(byte)90);
            h.invokeExact(in,0,in.length,out,s.op);
            if(!Arrays.equals(s.raw,0,s.op,out,0,s.op))throw new AssertionError("oracle");
            for(int j=s.op;j<out.length;j++)if(out[j]!=90)throw new AssertionError("guard");
        }
    }
    static String status(MethodHandle h,byte[] in,int start,int len,byte[] out,int expected){
        try{h.invokeExact(in,start,len,out,expected);return "ok";}
        catch(Throwable e){return e.getClass().getName()+" "+e.getMessage();}
    }
    static void edges()throws Throwable{
        byte[] seed=new byte[65536];new Random(2811).nextBytes(seed);
        int cases=0,refs=0,shorts=0;
        for(int lit=1;lit<=2;lit++)for(int form=1;form<=2;form++)for(int shift=0;shift<4;shift++){
            var s=new Stream();s.literal(seed);
            for(int i=0;i<72+shift;i++)s.pair(lit,form,64,i);
            int max=form==1?2047:65535;
            for(int off=1;off<=max;off++)s.pair(lit,form,off,off);
            byte[] in=s.encoded();if(!s.selected(in))throw new AssertionError("not selected");
            validate(s,in);cases++;refs+=max;
        }
        for(int lit=1;lit<=2;lit++)for(int form=1;form<=2;form++){
            var s=new Stream();s.literal(Arrays.copyOf(seed,256));
            for(int i=0;i<92;i++)s.pair(lit,form,64,i);
            byte[] wire=s.encoded();if(!s.selected(wire))throw new AssertionError("not selected");
            for(int cut=0;cut<wire.length;cut++)for(boolean pad:List.of(false,true)){
                int start=3;
                byte[] in=new byte[start+(pad?wire.length+11:cut)];Arrays.fill(in,(byte)3);System.arraycopy(wire,0,in,start,pad?wire.length:cut);
                String previous=null;
                for(var h:dec){
                    byte[] out=new byte[s.op+32];Arrays.fill(out,(byte)90);
                    String result=status(h,in,start,cut,out,s.op);
                    if(result.equals("ok")||previous!=null&&!previous.equals(result))throw new AssertionError(cut+" "+previous+" / "+result);
                    for(int i=s.op;i<out.length;i++)if(out[i]!=90)throw new AssertionError("slice guard");
                    previous=result;
                }
                shorts++;
            }
        }
        System.out.printf("selected pages %d, distance probes %d; truncated slices %d, identical exceptions and guards%n",cases,refs,shorts);
        byte[] outside=new byte[16];Arrays.fill(outside,(byte)1);outside[0]=0;outside[2]=0;
        for(int j=0;j<tags.length;j++)System.out.println("invalid API input slice, "+tags[j]+": "+status(dec[j],outside,0,300,new byte[16],0));
    }
    static Stream mixed(boolean selected,int salt){
        var s=new Stream();byte[] seed=new byte[256];new Random(413+salt).nextBytes(seed);s.literal(seed);
        for(int i=0;i<80;i++){
            if(selected)s.pair(2,1,64,i);
            else {
                int start=s.op;byte[] b=new byte[8];b[0]=(byte)(i*91);b[1]=(byte)(i*23);
                System.arraycopy(s.raw,start+2-64,b,2,6);s.literal(b);
            }
        }
        for(int i=0;i<49152;i++)s.copy(12,32+(i*13%992),2);
        return s;
    }
    static volatile long sink;
    static void pass(MethodHandle m,byte[][] input,int n,byte[] out)throws Throwable{
        for(var a:input){m.invokeExact(a,0,a.length,out,n);sink+=out[n-1];}
    }
    static void bench(int fork)throws Throwable{
        byte[][][] wire=new byte[2][12][];int size=0;
        for(int i=0;i<12;i++){
            var a=mixed(false,i);var b=mixed(true,i);if(!Arrays.equals(a.raw,b.raw))throw new AssertionError("different contents");
            size=a.op;
            wire[0][i]=a.encoded();wire[1][i]=b.encoded();
            if(a.selected(wire[0][i])||!b.selected(wire[1][i]))throw new AssertionError("selector");
            validate(a,wire[0][i]);validate(b,wire[1][i]);
        }
        byte[][] out=new byte[tags.length][size];
        for(int j=0;j<60;j++)for(int k=0;k<2;k++)for(int w=0;w<tags.length;w++){
            int v=(w+j+fork)%tags.length;pass(dec[v],wire[k],size,out[v]);
        }
        for(int j=0;j<6;j++)for(int k=0;k<2;k++)for(int w=0;w<tags.length;w++){
            int v=(fork+k+(j%2==0?w:tags.length-1-w))%tags.length;long start=System.nanoTime();pass(dec[v],wire[k],size,out[v]);
            System.out.printf("%d,%d,%d,%s,%d,%d%n",fork,j,k,tags[v],(long)size*wire[k].length,System.nanoTime()-start);
        }
    }
    public static void main(String[] args)throws Throwable{init();if(args.length==0)edges();else bench(Integer.parseInt(args[0]));}
}
