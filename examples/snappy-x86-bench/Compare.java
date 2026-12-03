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

public class Compare {
    record Page(byte[] src, int start, int len, int raw) {}
    record Input(String name, Page[] pages, Page[] warm, long bytes) {
        static Input of(String name, List<Page> pages) {
            long bytes = pages.stream().mapToLong(Page::raw).sum();
            if (pages.isEmpty()) throw new AssertionError(name);
            int step = Math.max(1, (int)(bytes / 6_000_000));
            List<Page> sample = new ArrayList<>();
            for (int i = 0; i < pages.size(); i += step) sample.add(pages.get(i));
            return new Input(name, pages.toArray(Page[]::new), sample.toArray(Page[]::new), bytes);
        }
    }

    static Input parquet(String table) throws Exception {
        String path = table + ".parquet";
        var pages = new ArrayList<Page>();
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
                            pages.add(new Page(src, pos + levels, h.compressedSize() - levels, h.uncompressedSize() - levels));
                        pos += h.compressedSize();
                    }
                    if (pos != end) throw new AssertionError(path);
                }
            }
        }
        return Input.of(table, pages);
    }

    static Input synthetic(boolean random) throws Exception {
        var pages = new ArrayList<Page>();
        var rng = new Random(1701);
        for (int i = 0; i < 32; i++) {
            byte[] raw = new byte[1 << 20];
            if (random) rng.nextBytes(raw); else Arrays.fill(raw, (byte)i);
            byte[] compressed = SnappyCompressor.compress(raw,raw.length);
            pages.add(new Page(compressed, 0, compressed.length, raw.length));
        }
        return Input.of(random ? "random_bytes" : "repeated_byte", pages);
    }

    static MethodHandle decoder(String dir) throws Exception {
        var urls = new ArrayList<URL>();
        var override = Path.of(dir).toRealPath().toUri().toURL();
        urls.add(override);
        for (String path : System.getProperty("java.class.path").split(File.pathSeparator))
            if (!Path.of(path).toRealPath().equals(Path.of(System.getProperty("base.jar")).toRealPath())) urls.add(Path.of(path).toRealPath().toUri().toURL());
        var loader = new URLClassLoader(urls.toArray(URL[]::new), ClassLoader.getPlatformClassLoader());
        for (String type : List.of("SnappyLoop", "Snappy", "Word8")) {
            if (!loader.loadClass("wvlet.uni.io.codec." + type).getProtectionDomain().getCodeSource().getLocation().equals(override))
                throw new AssertionError("wrong Uni build: " + dir + " " + type);
        }
        boolean words = loader.getResource("wvlet/uni/io/codec/SnappyWordLoop$.class") != null;
        if (words != (dir.equals("pr2") || dir.equals("pr3"))) throw new AssertionError("wrong packaged decoder for " + dir);
        var available = loader.loadClass("wvlet.uni.io.codec.SnappyJava").getDeclaredField("available");
        available.setAccessible(true);
        if (loader.getResource("org/xerial/snappy/Snappy.class") != null || available.getBoolean(null))
            throw new AssertionError("unexpected native decoder for " + dir);
        System.err.println(dir + ": native dispatch false");
        return MethodHandles.publicLookup().findStatic(loader.loadClass("wvlet.uni.io.codec.Snappy"), "decompressInto",
            MethodType.methodType(void.class, byte[].class, int.class, int.class, byte[].class, int.class));
    }

}
