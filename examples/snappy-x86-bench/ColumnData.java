import java.io.*;
import java.lang.invoke.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.lang.management.ManagementFactory;
import wvlet.uni.io.codec.SnappyCompressor;
import wvlet.uni.cloud.parquet.ParquetFile;
import wvlet.uni.cloud.parquet.format.*;
import wvlet.uni.cloud.parquet.io.ByteReader;
import wvlet.uni.cloud.parquet.thrift.CompactProtocol;

public class ColumnData {
    static Map<String,Compare.Input> read(String table) throws Exception {
        String path = table + ".parquet";
        var groups = new LinkedHashMap<String,ArrayList<Compare.Page>>();
        try (var file = new RandomAccessFile(path,"r")) {
            byte[] tail = new byte[8];
            file.seek(file.length()-8);
            file.readFully(tail);
            var footer = ParquetFile.footerRange(tail,file.length(),path);
            int footerLength = ((Number)footer._2()).intValue();
            byte[] footerBytes = new byte[footerLength];
            file.seek(((Number)footer._1()).longValue());
            file.readFully(footerBytes);
            var meta = ParquetFile.parseFooter(footerBytes,0,footerLength);
            for (var rg = meta.rowGroups().iterator(); rg.hasNext();) {
                for (var cs = rg.next().columns().iterator(); cs.hasNext();) {
                    var c = cs.next();
                    var column = table+"."+c.path().mkString(".");
                    var pages = groups.computeIfAbsent(column,k -> new ArrayList<Compare.Page>());
                    if (c.codec() != CompressionCodec.valueOf("SNAPPY")) throw new AssertionError(c.codec());
                    int end = Math.toIntExact(c.totalCompressedSize());
                    byte[] src = new byte[end];
                    file.seek(c.startOffset());
                    file.readFully(src);
                    int pos = 0;
                    while (pos < end) {
                        var r = new ByteReader(src, pos, src.length);
                        var h = MetadataDecoder.pageHeader(CompactProtocol.readStruct(r));
                        pos = r.pos();
                        int levels = 0;
                        if (h.pageType() == PageType.valueOf("DATA_PAGE_V2")) {
                            var v2 = h.dataPageV2().get();
                            levels = v2.isCompressed() ? v2.definitionLevelsByteLength() + v2.repetitionLevelsByteLength() : -1;
                        }
                        if (h.pageType() != PageType.valueOf("INDEX_PAGE") && levels >= 0 && h.uncompressedSize() > levels)
                            pages.add(new Compare.Page(src, pos + levels, h.compressedSize() - levels, h.uncompressedSize() - levels));
                        pos += h.compressedSize();
                    }
                    if (pos != end) throw new AssertionError(path);
                }
            }
        }
        var result = new LinkedHashMap<String,Compare.Input>();
        groups.forEach((k,v)->result.put(k,Compare.Input.of(k,v)));
        return result;
    }

}
