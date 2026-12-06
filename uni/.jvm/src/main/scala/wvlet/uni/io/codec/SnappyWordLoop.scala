package wvlet.uni.io.codec

import java.lang.invoke.MethodHandles
import java.nio.ByteOrder

private[codec] object SnappyWordLoop:
  private val words = MethodHandles.byteArrayViewVarHandle(
    classOf[Array[Long]],
    ByteOrder.LITTLE_ENDIAN
  )

  private inline def read(bytes: Array[Byte], pos: Int): Long = words
    .get(bytes, pos)
    .asInstanceOf[Long]

  private inline def write(bytes: Array[Byte], pos: Int, word: Long): Unit = words.set(
    bytes,
    pos,
    word
  )

  private inline def state(ip: Int, op: Int): Long = (ip.toLong << 32) | op

  private inline def tagMask(inline literalBytes: Int, inline offsetBytes: Int): Long =
    val copyMask =
      if offsetBytes == 1 then
        0x1fL
      else
        0xffL
    0xffL | (copyMask << (8 * (1 + literalBytes)))

  private inline def tagBits(inline literalBytes: Int, inline offsetBytes: Int): Long =
    val copyLength = 8 - literalBytes
    val copyTag    =
      if offsetBytes == 1 then
        ((copyLength - 4) << 2) | 1
      else
        ((copyLength - 1) << 2) | 2
    ((literalBytes - 1) << 2).toLong | (copyTag.toLong << (8 * (1 + literalBytes)))

  private inline def matches(
      word: Long,
      inline literalBytes: Int,
      inline offsetBytes: Int
  ): Boolean = (word & tagMask(literalBytes, offsetBytes)) == tagBits(literalBytes, offsetBytes)

  private inline val Literal1Copy1 = 1
  private inline val Literal1Copy2 = 2
  private inline val Literal2Copy1 = 3
  private inline val Literal2Copy2 = 4
  private inline val MaxMisses     = 8
  // A run of n >= 2 pairs pays for 2n - 1 misses, so pages with one pair between misses, or two
  // misses per pair, return to the general loop, which decodes copies faster than checkedTag.
  // Three misses per two pairs must not end the loop: SF1's ps_suppkey dictionaries have
  // stretches of them before runs of hundreds of pairs.
  private inline val CreditRunBytes = 16

  private def shape(word: Long): Int =
    if matches(word, 1, 1) then
      Literal1Copy1
    else if matches(word, 1, 2) then
      Literal1Copy2
    else if matches(word, 2, 1) then
      Literal2Copy1
    else if matches(word, 2, 2) then
      Literal2Copy2
    else
      0

  private inline def literalLength(word: Long, code: Int, extra: Int): Long =
    if extra == 0 then
      code + 1L
    else
      1L + ((word >>> 8) & ((1L << (8 * extra)) - 1))

  def startsWithPair(src: Array[Byte], start: Int, end: Int): Boolean =
    val word = read(src, start)
    // The first eight-byte value may start with a longer literal than the following values.
    if shape(word) != 0 || matches(word, 3, 1) || matches(word, 3, 2) || matches(word, 4, 1) ||
      matches(word, 4, 2)
    then
      true
    else if (word & 3) == 0 then
      val code  = (word.toInt & 0xff) >>> 2
      val extra = math.max(0, code - 59)
      val data  = start + 1 + extra
      val len   = literalLength(word, code, extra)
      len <= end - data - 8 && shape(read(src, data + len.toInt)) != 0
    else
      false

  def prefersWords(src: Array[Byte], start: Int, end: Int): Boolean =
    if end - start < SnappyLoop.MIN_SAMPLE_BYTES then
      return false
    var ip         = start
    var tags       = 0
    var pairedTags = 0
    var previous   = 0
    var run        = 0
    var longest    = 0
    while tags < 128 && ip <= end - 8 do
      val word    = read(src, ip)
      val current = shape(word)
      if current != 0 then
        run =
          if current == previous then
            run + 1
          else
            // A new run of n pairs ends at tag tags + 2n <= 129: past tag 81, n < 24
            if longest < 24 && tags > 81 then
              return false
            1
        longest = math.max(longest, run)
        pairedTags += 2
        tags += 2
        ip += (
          current match
            case Literal1Copy1 =>
              4
            case Literal2Copy2 =>
              6
            case _ =>
              5
        )
      else
        run = 0
        tags += 1
        // Past 25 other tags the 80% share is out of reach, and a 24-pair run that starts after
        // 12 of them seldom pays for the rest of this scan.
        val others = tags - pairedTags
        if others > 25 || (longest < 24 && (others > 12 || tags > 81)) then
          return false
        val tag  = word.toInt & 0xff
        val kind = tag & 3
        if kind != 0 then
          ip += (
            if kind == 3 then
              5
            else
              kind + 1
          )
        else
          val code   = tag >>> 2
          val extra  = math.max(0, code - 59)
          val length = literalLength(word, code, extra)
          if length > end - ip - 1 - extra then
            return false
          ip += 1 + extra + length.toInt
      end if
      previous = current
    end while
    pairedTags * 100 >= tags * 80 && longest >= 24

  end prefersWords

  private inline def distance(word: Long, inline literalBytes: Int, inline offsetBytes: Int): Int =
    val copyTag = (word >>> (8 * (1 + literalBytes))).toInt
    if offsetBytes == 1 then
      ((copyTag & 0xe0) << 3) | ((copyTag >>> 8) & 0xff)
    else
      (copyTag >>> 8) & 0xffff

  private inline def patch(history: Long, word: Long, inline literalBytes: Int): Long =
    val mask = (1L << (8 * literalBytes)) - 1
    (history & ~mask) | ((word >>> 8) & mask)

  private inline def decodeRun(
      src: Array[Byte],
      start: Int,
      end: Int,
      out: Array[Byte],
      output: Int,
      limit: Int,
      inline literalBytes: Int,
      inline offsetBytes: Int
  ): Long =
    val stride      = 2 + literalBytes + offsetBytes
    val signature   = tagBits(literalBytes, offsetBytes)
    var ip          = start
    var op          = output
    var independent = true
    while independent && ip <= end - 8 - 3 * stride && op <= limit - 32 do
      val w0         = read(src, ip)
      val w1         = read(src, ip + stride)
      val w2         = read(src, ip + 2 * stride)
      val w3         = read(src, ip + 3 * stride)
      val mismatches = (w0 ^ signature) | (w1 ^ signature) | (w2 ^ signature) | (w3 ^ signature)
      // Align the history word with the output word so the literal replaces its low bytes.
      val h0 = op - distance(w0, literalBytes, offsetBytes)
      val h1 = op + 8 - distance(w1, literalBytes, offsetBytes)
      val h2 = op + 16 - distance(w2, literalBytes, offsetBytes)
      val h3 = op + 24 - distance(w3, literalBytes, offsetBytes)
      // All four loads must fit in the history that exists before the first store.
      val last   = op - 8
      val bounds =
        h0 | h1 | h2 | h3 |
          (last - h0) |
          (last - h1) |
          (last - h2) |
          (last - h3)
      if (mismatches & tagMask(literalBytes, offsetBytes)) != 0 || bounds < 0 then
        independent = false
      else
        val a = read(out, h0)
        val b = read(out, h1)
        val c = read(out, h2)
        val d = read(out, h3)
        write(out, op, patch(a, w0, literalBytes))
        write(out, op + 8, patch(b, w1, literalBytes))
        write(out, op + 16, patch(c, w2, literalBytes))
        write(out, op + 24, patch(d, w3, literalBytes))
        ip += 4 * stride
        op += 32
    end while
    var matching = true
    while matching && ip <= end - 8 && op <= limit - 8 do
      val word    = read(src, ip)
      val history = op - distance(word, literalBytes, offsetBytes)
      if !matches(word, literalBytes, offsetBytes) || history < 0 || history > op - 8 then
        matching = false
      else
        write(out, op, patch(read(out, history), word, literalBytes))
        ip += stride
        op += 8
    state(ip, op)

  end decodeRun

  private def literal1Copy1(
      src: Array[Byte],
      ip: Int,
      end: Int,
      out: Array[Byte],
      op: Int,
      limit: Int
  ): Long = decodeRun(src, ip, end, out, op, limit, 1, 1)

  private def literal1Copy2(
      src: Array[Byte],
      ip: Int,
      end: Int,
      out: Array[Byte],
      op: Int,
      limit: Int
  ): Long = decodeRun(src, ip, end, out, op, limit, 1, 2)

  private def literal2Copy1(
      src: Array[Byte],
      ip: Int,
      end: Int,
      out: Array[Byte],
      op: Int,
      limit: Int
  ): Long = decodeRun(src, ip, end, out, op, limit, 2, 1)

  private def literal2Copy2(
      src: Array[Byte],
      ip: Int,
      end: Int,
      out: Array[Byte],
      op: Int,
      limit: Int
  ): Long = decodeRun(src, ip, end, out, op, limit, 2, 2)

  def decode(src: Array[Byte], start: Int, end: Int, out: Array[Byte], limit: Int): Long =
    var ip = start
    var op = 0
    // Allow eight extra misses while a short dictionary builds its first usable history.
    var misses =
      if limit <= SnappyLoop.SMALL_PAGE_BYTES then
        -MaxMisses
      else
        0
    while ip <= end - 8 && op <= limit - 8 do
      val batch =
        shape(read(src, ip)) match
          case Literal1Copy1 =>
            literal1Copy1(src, ip, end, out, op, limit)
          case Literal1Copy2 =>
            literal1Copy2(src, ip, end, out, op, limit)
          case Literal2Copy1 =>
            literal2Copy1(src, ip, end, out, op, limit)
          case Literal2Copy2 =>
            literal2Copy2(src, ip, end, out, op, limit)
          case _ =>
            state(ip, op)
      val next =
        if batch.toInt == op then
          misses += 1
          if misses == MaxMisses then
            return batch
          Snappy.checkedTag(src, ip, end, out, op, limit)
        else
          val bytes = batch.toInt - op
          if bytes >= CreditRunBytes then
            misses = math.max(0, misses + 1 - (bytes >>> 2))
          batch
      ip = (next >>> 32).toInt
      op = next.toInt
    state(ip, op)

  end decode

end SnappyWordLoop
