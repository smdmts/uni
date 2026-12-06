package wvlet.uni.io.codec;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

final class SnappyLoop {
  static final boolean enabled = true;

  private static final VarHandle LONGS =
      MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.LITTLE_ENDIAN);

  // A short tag advances up to 7 bytes before the next 16-byte input window is loaded.
  private static final int INPUT_MARGIN = 24;
  // A copy sends the unused 8-byte literal store to op + 64, inside the remaining output.
  private static final int OUTPUT_MARGIN = 72;
  private static final int LONG_MOVE = 64;
  // Smaller pages skip the selector: its scan slows text pages, and word-shaped pages that small
  // give up the word loop's gain.
  private static final int WORD_MIN_OUTPUT = 4096;

  // Bits 3-5 hold the input length, 6 flags a copy, and 8-10 hold the high offset bits.
  // Bits 11-15 hold the output length and 16-31 mask the offset bytes following the tag.
  private static final int[] TAGS = new int[256];

  static {
    for (int tag = 0; tag < 256; tag++) {
      int x = tag >>> 2;
      int e = 0;
      switch (tag & 3) {
        case 0:
          // Leave the next tag in lo. Offset 256 supplies the unused copy source for a literal.
          if (x + 1 <= 6) {
            e = ((x + 2) << 3) | (1 << 8) | ((x + 1) << 11);
          }
          break;
        case 1:
          e = (2 << 3) | 64 | ((tag >>> 5) << 8) | ((4 + (x & 7)) << 11) | (0xff << 16);
          break;
        case 2:
          if (x + 1 <= 16) {
            e = (3 << 3) | 64 | ((x + 1) << 11) | (0xffff << 16);
          }
          break;
        default:
          break;
      }
      TAGS[tag] = e;
    }
  }

  private SnappyLoop() {}

  private static long state(int ip, int op) {
    return ((long) ip << 32) | op;
  }

  /**
   * Returns the first unconsumed tag's input position (high 32 bits) and output position (low 32).
   */
  static long run(byte[] src, int ip, int end, byte[] out, int op, int limit) {
    // Near the end of a page runTags takes no tag, so a small page skips the call. Larger pages
    // keep it: without these calls C2 compiles runTags' early exit as a trap that deoptimizes.
    if (limit < WORD_MIN_OUTPUT && (ip > end - INPUT_MARGIN || op > limit - OUTPUT_MARGIN)) {
      return state(ip, op);
    }
    // Pages whose tags are no shorter than their output, such as all-literal dictionaries, hold
    // too few pairs for the word loop, and C2 does not inline the selector to scan them cheaply.
    if (op == 0 && limit >= WORD_MIN_OUTPUT && end - ip < limit && src != out
        && SnappyWordLoop.prefersWords(src, ip, end)) {
      return SnappyWordLoop.decode(src, ip, end, out, limit);
    }
    return runTags(src, ip, end, out, op, limit);
  }

  private static long runTags(byte[] src, int ip, int end, byte[] out, int op, int limit) {
    final int ipLimit = end - INPUT_MARGIN;
    final int opLimit = limit - OUTPUT_MARGIN;
    while (ip <= ipLimit && op <= opLimit) {
      long lo = (long) LONGS.get(src, ip);
      long hi = (long) LONGS.get(src, ip + 8);
      long t = lo;
      // Each short tag consumes at most 7 input bytes and advances the output by at most 16.
      int n = Math.min((ipLimit - ip) / 7, (opLimit - op) >>> 4) + 1;
      int tag = 0;
      // Writes lag by one tag. The first iteration copies the existing bytes onto themselves.
      int dFrom = op;
      int dOp = op;
      int dStore = 0;
      long dBytes = (long) LONGS.get(out, op);
      for (; n > 0; n--) {
        copy16(out, dFrom, out, dOp);
        LONGS.set(out, dOp + dStore, dBytes);
        tag = (int) t & 0xff;
        int e = TAGS[tag];
        int off = ((int) (lo >>> 8) & (e >>> 16)) | (e & 0x700);
        // A zero table entry also fails the 8 <= off <= op check.
        if (((off - 8) | (op - off)) < 0) {
          break;
        }
        dFrom = op - off;
        dOp = op;
        dStore = e & 64;
        dBytes = lo >>> 8;
        op += (e >>> 11) & 31;
        // The low six bits of e give the shift in bits. t holds the next tag before hi is merged.
        t = lo >>> e;
        lo = t | (hi << -e);
        ip += (e >>> 3) & 7;
        hi = (long) LONGS.get(src, ip + 8);
      }
      // Flush the pending tag. On an early exit this repeats its writes at the same positions.
      copy16(out, dFrom, out, dOp);
      LONGS.set(out, dOp + dStore, dBytes);
      if (n == 0) {
        continue;
      }
      if (ip > end - (LONG_MOVE + 1) || op > limit - LONG_MOVE) {
        break;
      }
      int kind = tag & 3;
      int x = tag >>> 2;
      int len;
      int next;
      byte[] from;
      int fp;
      if (kind == 0) {
        len = x + 1;
        if (len > 60) {
          break;
        }
        from = src;
        fp = ip + 1;
        next = ip + 1 + len;
      } else {
        int off;
        if (kind == 1) {
          len = 4 + (x & 7);
          off = ((tag >>> 5) << 8) | ((int) (lo >>> 8) & 0xff);
        } else if (kind == 2) {
          len = x + 1;
          off = (int) (lo >>> 8) & 0xffff;
        } else {
          break;
        }
        if (off < 8 || off > op) {
          break;
        }
        from = out;
        fp = op - off;
        next = ip + kind + 1;
      }
      copy64(from, fp, out, op);
      ip = next;
      op += len;
    }
    return state(ip, op);
  }

  // Copy forward one word at a time. An overlapping match can read the word just written.
  private static void copy64(byte[] src, int sp, byte[] dst, int dp) {
    for (int i = 0; i < 64; i += 8) {
      LONGS.set(dst, dp + i, (long) LONGS.get(src, sp + i));
    }
  }

  // At offset 8 the second load reads the first store.
  private static void copy16(byte[] src, int sp, byte[] dst, int dp) {
    LONGS.set(dst, dp, (long) LONGS.get(src, sp));
    LONGS.set(dst, dp + 8, (long) LONGS.get(src, sp + 8));
  }
}
