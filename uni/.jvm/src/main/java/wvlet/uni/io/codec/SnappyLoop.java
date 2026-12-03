package wvlet.uni.io.codec;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

/**
 * The JVM's fast loop for {@link Snappy}: it decodes the common tags of a stream and returns at
 * the first tag it leaves to the caller's checked decoder, or near the end of the input or the
 * output.
 *
 * <p>The next 16 input bytes sit in two registers, {@code lo} and {@code hi}. A tag's fields come
 * from {@code lo} and a 256-entry table, and both registers then shift by the tag's length, which
 * the table gives in the low 6 bits of its entry, so finding the next tag waits on one table load
 * and one shift. Literals of 1 to 6 bytes and copies of up to 16 bytes with an offset of 8 or more
 * share one body with no branch on the tag kind:
 *
 * <ul>
 *   <li>A 16-byte move from {@code op - offset} to {@code op}. For a literal the table gives an
 *       offset of 256, so the move writes bytes that the next step and later tags overwrite.
 *   <li>An 8-byte store of the literal's bytes, which are bytes 1 to 7 of {@code lo}. For a copy
 *       the store goes 64 bytes ahead, where later tags overwrite it.
 * </ul>
 *
 * <p>Each tag's two writes run one step later, while the next tag is parsed, from values already
 * in registers. A tag of this body reads at most 7 input bytes and writes at most 16 output bytes,
 * so the inner loop runs a counted number of tags with no limit checks, and C2 moves its safepoint
 * poll out of it. Literals of 7 to 60 bytes and copies of 17 to 64 bytes are moved as 64 bytes,
 * still in the loop. Written in Java for the same reason as {@link Word8}: Scala boxes the result
 * of VarHandle.get.
 */
final class SnappyLoop {
  /** Tells the shared decoder that this platform has the loop */
  static final boolean enabled = true;

  private static final VarHandle LONGS =
      MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.LITTLE_ENDIAN);

  /** Input bytes the loop may read from a tag's first byte: two 8-byte loads, after 7 bytes */
  private static final int INPUT_MARGIN = 24;

  /** Output bytes the loop may write from a tag's first output byte: a copy's store at op + 64 */
  private static final int OUTPUT_MARGIN = 72;

  /** Bytes that a literal of 7-60 bytes or a copy of 17-64 bytes moves, as one 64-byte move */
  private static final int LONG_MOVE = 64;

  /**
   * One entry per tag byte, 0 for the tags the body leaves to the long-move path:
   *
   * <ul>
   *   <li>bits 3-5: the tag's input length in bytes, so the low 6 bits are 8 bits per input byte
   *   <li>bit 6: set for a copy, the distance ahead of {@code op} of the literal store
   *   <li>bits 8-10: the high offset bits of a copy with a 1-byte offset; 1 for a literal
   *   <li>bits 11-15: the number of output bytes
   *   <li>bits 16-31: the mask for the two bytes after the tag, which hold a copy's offset
   * </ul>
   *
   * An entry of 0 gives an offset of 0, which fails the offset check, so the loop needs no
   * separate test for these tags. The table stays {@code static final}: read through a field that
   * isn't, it costs a bounds check and a register, which measured slower than C2 rebuilding its
   * constant address.
   */
  private static final int[] TAGS = new int[256];

  static {
    for (int tag = 0; tag < 256; tag++) {
      int x = tag >>> 2;
      int e = 0;
      switch (tag & 3) {
        case 0:
          // A literal of up to 6 bytes: with its tag it leaves a byte of lo for the next tag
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

  /** The input and output positions as one value: ip in the high 32 bits, op in the low 32 */
  private static long state(int ip, int op) {
    return ((long) ip << 32) | op;
  }

  /**
   * Decodes tags from src[ip] on, writing from out[op] on and never at or past out[limit]. Returns
   * the new ip in the high 32 bits and the new op in the low 32. It stops, having consumed whole
   * tags only, at a tag it doesn't decode (a corrupt one included), within 24 bytes of {@code end},
   * or within 72 bytes of {@code limit}; the caller decodes one tag and may call again.
   */
  static long run(byte[] src, int ip, int end, byte[] out, int op, int limit) {
    final int ipLimit = end - INPUT_MARGIN;
    final int opLimit = limit - OUTPUT_MARGIN;
    // No call may go in this loop: C2 saves no register across a call, so values the loop keeps
    // in registers would be stored and reloaded on every tag
    while (ip <= ipLimit && op <= opLimit) {
      long lo = (long) LONGS.get(src, ip);
      long hi = (long) LONGS.get(src, ip + 8);
      // lo before hi's bytes are merged in: enough for the tag byte, and ready a step earlier
      long t = lo;
      int n = Math.min((ipLimit - ip) / 7, (opLimit - op) >>> 4) + 1;
      int tag = 0;
      // The previous tag's writes; at first a move of out[op..op+16) onto itself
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
        // One test for an offset below 8, an offset before the output's start, and an entry of 0
        if (((off - 8) | (op - off)) < 0) {
          break;
        }
        dFrom = op - off;
        dOp = op;
        dStore = e & 64;
        dBytes = lo >>> 8;
        op += (e >>> 11) & 31;
        // A long shift uses the low 6 bits of its count, which are 8 times the tag's input length
        t = lo >>> e;
        lo = t | (hi << -e);
        ip += (e >>> 3) & 7;
        hi = (long) LONGS.get(src, ip + 8);
      }
      // The last tag's writes. After a break they repeat writes just made, which changes nothing.
      copy16(out, dFrom, out, dOp);
      LONGS.set(out, dOp + dStore, dBytes);
      if (n == 0) {
        continue;
      }
      // A literal of 7-60 bytes or a copy of 17-64 bytes with an offset of 8 or more, moved as 64
      // bytes. Written here rather than in a method, which C2 doesn't inline into this loop.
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
        // Offsets under 8 repeat a short pattern, which the caller's decoder copies byte by byte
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

  /**
   * Copies 64 bytes as eight 8-byte moves, the lowest first: with an offset of 8 or more, each move
   * reads bytes that are final or that an earlier move wrote
   */
  private static void copy64(byte[] src, int sp, byte[] dst, int dp) {
    for (int i = 0; i < 64; i += 8) {
      LONGS.set(dst, dp + i, (long) LONGS.get(src, sp + i));
    }
  }

  /** Copies 16 bytes as two 8-byte moves, the low one first */
  private static void copy16(byte[] src, int sp, byte[] dst, int dp) {
    LONGS.set(dst, dp, (long) LONGS.get(src, sp));
    LONGS.set(dst, dp + 8, (long) LONGS.get(src, sp + 8));
  }
}
