import java.io.BufferedReader;
import java.lang.invoke.MethodHandle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Random;
import wvlet.uni.io.codec.SnappyWordLoop;

public class Replay {
    static void require(boolean ok, int row, String property) {
        if (!ok) throw new AssertionError("row " + row + ": " + property);
    }

    public static void main(String[] args) throws Throwable {
        String[] versions = {"main", "pr1", "pr2", "pr3"};
        MethodHandle[] dec = new MethodHandle[versions.length];
        for (int i = 0; i < versions.length; i++) dec[i] = Compare.decoder(versions[i]);
        int rows = 0, accepted = 0, chosen = 0, early = 0, shared = 0;
        var random = new Random(0x5eeda11L);
        try (BufferedReader inputs = Files.newBufferedReader(Path.of(args[0]));
             BufferedReader oracle = Files.newBufferedReader(Path.of(args[1]))) {
            for (String record; (record = inputs.readLine()) != null;) {
                rows++;
                String result = oracle.readLine();
                require(result != null, rows, "missing oracle record");
                var parts = record.split(":", -1);
                int limit = Integer.parseInt(parts[0]);
                byte[] wire = HexFormat.of().parseHex(parts[1]);
                int start = (rows-1) % 32;
                byte[] input = new byte[start + wire.length + random.nextInt(33)];
                random.nextBytes(input);
                System.arraycopy(wire, 0, input, start, wire.length);
                byte[] original = input.clone();
                byte[] initial = new byte[limit + random.nextInt(33)];
                random.nextBytes(initial);
                boolean valid = !result.equals("reject");
                String[] expected = result.split(":", -1);
                byte[] bytes = valid ? HexFormat.of().parseHex(expected[5]) : null;
                String firstError = null;
                for (int i = 0; i < dec.length; i++) {
                    byte[] out = initial.clone();
                    String error = null;
                    try {
                        dec[i].invokeExact(input, start, wire.length, out, limit);
                    } catch (RuntimeException ex) {
                        error = ex.getClass().getName() + ": " + ex.getMessage();
                    }
                    require(valid == (error == null), rows, versions[i] + " verdict");
                    if (valid) require(Arrays.equals(bytes, 0, limit, out, 0, limit), rows, versions[i] + " output");
                    else if (i == 0) firstError = error;
                    else require(error.equals(firstError), rows, versions[i] + " exception");
                    require(Arrays.equals(initial, limit, initial.length, out, limit, out.length), rows, versions[i] + " guard");
                    require(Arrays.equals(input, original), rows, versions[i] + " input stability");
                }
                if (!valid) continue;
                accepted++;
                int body = start + Integer.parseInt(expected[1]);
                boolean selected = SnappyWordLoop.prefersWords(input, body, start + wire.length);
                require(selected == Boolean.parseBoolean(expected[2]), rows, "sampler");
                if (selected) chosen++;
                // Exercise the cursor on both sampler outcomes, with nonzero source offsets.
                byte[] out = initial.clone();
                long cursor = SnappyWordLoop.decode(input, body, start + wire.length, out, limit);
                int ip = (int)(cursor >>> 32), op = (int)cursor;
                require(ip == start + Integer.parseInt(expected[3]) && op == Integer.parseInt(expected[4]), rows, "cursor");
                require(Arrays.equals(bytes, 0, op, out, 0, op), rows, "word prefix");
                require(Arrays.equals(initial, limit, initial.length, out, limit, out.length), rows, "word guard");
                if (selected && ip + 8 <= start + wire.length && op + 8 <= limit) early++;
                if (rows % 5 == 0) {
                    // Input and output share a backing array with a disjoint compressed slice.
                    int off = limit + 1 + start;
                    byte[] arr = new byte[off + wire.length + 1];
                    random.nextBytes(arr);
                    System.arraycopy(wire, 0, arr, off, wire.length);
                    for (var h : dec) {
                        byte[] a = arr.clone();
                        h.invokeExact(a, off, wire.length, a, limit);
                        require(Arrays.equals(bytes, 0, limit, a, 0, limit)
                                && Arrays.equals(arr, limit, arr.length, a, limit, a.length), rows, "shared array");
                    }
                    shared++;
                }
            }
            require(oracle.readLine() == null, rows, "extra oracle record");
        }
        System.out.printf("rows=%d accepted=%d rejected=%d selected=%d selectedEarlyHandOff=%d shared=%d%n",
                rows, accepted, rows-accepted, chosen, early, shared);
    }
}
