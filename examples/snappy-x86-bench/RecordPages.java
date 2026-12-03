import java.io.ByteArrayOutputStream;
import java.util.*;
public class RecordPages {
    static Compare.Input make(String name) {
        var pages=new ArrayList<Compare.Page>();
        for(int seed=0;seed<32;seed++){
            var rng=new Random(1771+seed);
            var encoded=new ByteArrayOutputStream();
            int total=1<<20, initial=1024;
            for(int n=total;;n>>>=7){encoded.write((n&127)|(n>=128?128:0));if(n<128)break;}
            encoded.write(61<<2);encoded.write((initial-1)&255);encoded.write((initial-1)>>>8);
            var literal=new byte[initial];rng.nextBytes(literal);encoded.writeBytes(literal);
            for(int i=initial;i<total;i+=8){
                int shape=name.equals("fixed8")?2:rng.nextInt(4);
                int l=1+(shape>>>1),kind=1+(shape&1),off=32+rng.nextInt(992);
                encoded.write((l-1)<<2);for(int j=0;j<l;j++)encoded.write(rng.nextInt());
                if(kind==1)encoded.write(((off>>>8)<<5)|((8-l-4)<<2)|1);
                else encoded.write(((8-l-1)<<2)|2);
                encoded.write(off&255);if(kind==2)encoded.write(off>>>8);
            }
            byte[] bytes=encoded.toByteArray();pages.add(new Compare.Page(bytes,0,bytes.length,total));
        }
        return Compare.Input.of(name,pages);
    }
}
