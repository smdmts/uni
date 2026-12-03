import java.io.ByteArrayOutputStream;
import java.lang.invoke.MethodHandle;
import java.util.*;
public class WordOutputCheck {
    static class Stream {
        final byte[] raw=new byte[2048];
        final ByteArrayOutputStream tags=new ByteArrayOutputStream();
        int op;
        void literal(int n, Random r){
            if(n<=60)tags.write((n-1)<<2);else{tags.write(60<<2);tags.write(n-1);}
            for(int j=0;j<n;j++){raw[op]=(byte)r.nextInt();tags.write(raw[op++]);}
        }
        void word(int shape,int off,boolean bad,Random r){
            int l=1+(shape>>>1),k=1+(shape&1),len=8-l;
            literal(l,r);
            if(bad && off!=0)off=op+1;
            if(k==1)tags.write(((off>>>8)<<5)|((len-4)<<2)|1);else tags.write(((len-1)<<2)|2);
            tags.write(off&255);if(k==2)tags.write(off>>>8);
            for(int j=0;j<len;j++){if(!bad)raw[op]=raw[op-off];op++;}
        }
    }
    public static void main(String[] args)throws Throwable{
        Props.versions=args;Props.decoders=new MethodHandle[args.length];
        for(int i=0;i<args.length;i++)Props.decoders[i]=Compare.decoder(args[i]);
        int[] offsets={1,7,8,9,15,16,23,24,31,32,127,256};
        long cases=0,invalid=0,failedDiff=0;
        for(int mask=0;mask<256;mask++)for(int j=0;j<offsets.length+3;j++)for(int phase=0;phase<2;phase++){
            var r=new Random((mask*32771L+137*j)*2+phase);
            var s=new Stream();s.literal(192,r);
            for(int i=0;i<72;i++)s.word(phase==0?(mask&3):r.nextInt(4),32+r.nextInt(128),false,r);
            for(int i=0;i<4;i++)s.word((mask>>>(i*2))&3,32,false,r);
            boolean bad=j>=offsets.length+1;
            int off=j<offsets.length?offsets[j]:j==offsets.length?s.op+1:j==offsets.length+1?0:1;
            s.word(mask&3,off,bad,r);s.literal(129,r);
            long before=Props.rejected;
            Props.check(Differential.frame(s.op,s.tags.toByteArray()),s.op,bad?null:s.raw,r);
            if((Props.rejected!=before)!=bad)throw new AssertionError("rejection");
            if(bad) {
                byte[] input=Differential.frame(s.op,s.tags.toByteArray());
                int prefix=s.op-129-(8-(1+((mask&3)>>>1)));
                byte[] old=new byte[s.op+32]; r.nextBytes(old); byte[] next=old.clone(), untouched=old.clone();
                var a=Differential.invoke(Props.decoders[0],input,0,input.length,old,s.op);
                var b=Differential.invoke(Props.decoders[1],input,0,input.length,next,s.op);
                if(a==null||!Objects.equals(a,b))throw new AssertionError("exception");
                if(!Arrays.equals(old,0,prefix,s.raw,0,prefix)||!Arrays.equals(next,0,prefix,s.raw,0,prefix))
                    throw new AssertionError("valid prefix");
                if((!Arrays.equals(old,s.op,old.length,untouched,s.op,untouched.length)||!Arrays.equals(next,s.op,next.length,untouched,s.op,untouched.length)))throw new AssertionError("guard");
                if(!Arrays.equals(old,next))failedDiff++;
            }
            cases++;if(bad)invalid++;
        }
        System.out.printf("word sequences: %d checked, %d rejected%n",cases,invalid); System.out.println("different full buffers after rejected pairs: "+failedDiff+" / "+invalid);
    }
}
