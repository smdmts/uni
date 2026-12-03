import java.util.*;
import wvlet.uni.io.codec.SnappyWordLoop;
public class Scan {
 static void analyze(Compare.Input data){
   int[] budgets={8,16,32,64,128};
   long[] kept=new long[budgets.length], checked=new long[budgets.length];
   long total=0;
   for(var p:data.pages()){
     byte[] a=p.src(); int ip=p.start(),end=ip+p.len(),op=0;
     while ((a[ip++]&128)!=0){}
     if(!SnappyWordLoop.prefersWords(a,ip,end))continue;
     int miss=0,longest=0;
     while(ip<=end-8 && op<=p.raw()-8){
       int tag=a[ip]&255, len=(tag>>>2)+1;
       if(tag==0||tag==4){
         int ci=ip+1+len,c=a[ci]&255,k=c&3,offset=0;
         if(k==1 && 4+((c>>>2)&7)==8-len)offset=((c&224)<<3)|(a[ci+1]&255);
         if(k==2 && (c>>>2)+1==8-len)offset=(a[ci+1]&255)|((a[ci+2]&255)<<8);
         if(offset>=8 && offset<=op){
           for(int i=0;i<budgets.length;i++)if(longest<budgets[i])kept[i]++;
           total++;ip=ci+1+k;op+=8;miss=0;continue;
         }
       }
       for(int i=0;i<budgets.length;i++)if(longest<budgets[i])checked[i]++;
       longest=Math.max(longest,++miss);
       switch(tag&3){
         case 0 -> {
           int extra=Math.max(0,len-60);
           if(extra>0){len=0;for(int j=0;j<extra;j++)len|=(a[ip+1+j]&255)<<(8*j);len++;}
           ip+=1+extra+len;op+=len;
         }
         case 1 ->{ip+=2;op+=4+((tag>>>2)&7);}
         case 2 ->{ip+=3;op+=len;}
         case 3 ->{ip+=5;op+=len;}
       }
     }
   }
   System.out.printf("%s fullPairs=%d budgets=%s per-budget word pairs=%s checked tags=%s%n",data.name(),total,Arrays.toString(budgets),Arrays.toString(kept),Arrays.toString(checked));
 }
 public static void main(String[] args)throws Exception{
   for(String n:List.of("orders","part"))for(var t:ColumnData.read(n).values())if(t.name().equals("orders.o_orderkey")||t.name().equals("part.p_partkey"))analyze(t);
 }
}
