package wvlet.uni.io.codec

import wvlet.uni.test.UniTest

class SnappyWordLoopTest extends UniTest:
  // A 4 KiB literal, so that Snappy.decodeInto tries the word loop on these pages
  private val seed =
    Array[Byte](0xf4.toByte, 0xff.toByte, 0x0f.toByte) ++ Array.tabulate[Byte](4096)(_.toByte)

  private val pair = Array[Byte](4, 17, 23, 9, 64)
  private val copy = Array[Byte](46, 32, 0)

  test("resume the general decoder when an eight-byte prefix gives way to ordinary copies") {
    // Two pairs after each group of three copies pay for the copies and keep the word loop going
    val shortBreak = Array.fill(3)(copy).flatten ++ pair ++ pair
    val prefix     = seed ++ Array.fill(80)(pair).flatten ++ shortBreak ++ shortBreak
    val tags       = prefix ++ Array.fill(64)(copy).flatten
    val prefixSize = 4096 + 80 * 8 + 2 * (3 * 12 + 16)
    val size       = prefixSize + 64 * 12
    val header     = Array(((size & 127) | 128).toByte, (size >>> 7).toByte)
    val frame      = header ++ tags
    val expected   = org.xerial.snappy.Snappy.uncompress(frame)
    val out        = Array.fill[Byte](size + 16)(0x5a)

    SnappyWordLoop.prefersWords(tags, 0, tags.length) shouldBe true
    val cursor = SnappyWordLoop.decode(tags, 0, tags.length, out, size)
    (cursor >>> 32).toInt shouldBe prefix.length + 7 * copy.length
    cursor.toInt shouldBe prefixSize + 7 * 12
    out.take(cursor.toInt).toSeq shouldBe expected.take(cursor.toInt).toSeq

    Snappy.decodeInto(frame, 0, frame.length, out, size)
    out.take(size).toSeq shouldBe expected.toSeq
    out.drop(size).toSeq shouldBe Seq.fill(16)(0x5a.toByte)
    for index <- Seq(7, 8) do
      val invalid = frame.clone()
      invalid(header.length + prefix.length + index * copy.length + 1) = 0
      val e = intercept[CodecException] {
        Snappy.decodeInto(invalid, 0, invalid.length, out, size)
      }
      e.getMessage shouldContain "copy offset 0 "
      out.drop(size).toSeq shouldBe Seq.fill(16)(0x5a.toByte)
  }

  test("single pairs between copies do not keep the word loop going") {
    // Seven copies and one pair, repeated: the eighth copy ends the word loop
    val shortBreak = Array.fill(7)(copy).flatten ++ pair
    val prefix     = seed ++ Array.fill(80)(pair).flatten
    val tags       = prefix ++ Array.fill(40)(shortBreak).flatten
    val size       = 4096 + 80 * 8 + 40 * (7 * 12 + 8)
    val header     = Array(((size & 127) | 128).toByte, (size >>> 7).toByte)
    val frame      = header ++ tags
    val expected   = org.xerial.snappy.Snappy.uncompress(frame)
    val out        = Array.fill[Byte](size + 16)(0x5a)

    SnappyWordLoop.prefersWords(tags, 0, tags.length) shouldBe true
    val cursor = SnappyWordLoop.decode(tags, 0, tags.length, out, size)
    (cursor >>> 32).toInt shouldBe prefix.length + shortBreak.length
    cursor.toInt shouldBe 4096 + 80 * 8 + 7 * 12 + 8
    out.take(cursor.toInt).toSeq shouldBe expected.take(cursor.toInt).toSeq

    Snappy.decodeInto(frame, 0, frame.length, out, size)
    out.take(size).toSeq shouldBe expected.toSeq
    out.drop(size).toSeq shouldBe Seq.fill(16)(0x5a.toByte)
  }

  test("two copies per pair end the word loop") {
    // Four copies and two pairs, repeated: each group adds a miss, and the fifth group's fourth
    // copy is the eighth
    val shortBreak = Array.fill(4)(copy).flatten ++ pair ++ pair
    val prefix     = seed ++ Array.fill(80)(pair).flatten
    val tags       = prefix ++ Array.fill(40)(shortBreak).flatten
    val size       = 4096 + 80 * 8 + 40 * (4 * 12 + 16)
    val header     = Array(((size & 127) | 128).toByte, (size >>> 7).toByte)
    val frame      = header ++ tags
    val expected   = org.xerial.snappy.Snappy.uncompress(frame)
    val out        = Array.fill[Byte](size + 16)(0x5a)

    SnappyWordLoop.prefersWords(tags, 0, tags.length) shouldBe true
    val cursor = SnappyWordLoop.decode(tags, 0, tags.length, out, size)
    (cursor >>> 32).toInt shouldBe prefix.length + 4 * shortBreak.length + 3 * copy.length
    cursor.toInt shouldBe 4096 + 80 * 8 + 4 * (4 * 12 + 16) + 3 * 12
    out.take(cursor.toInt).toSeq shouldBe expected.take(cursor.toInt).toSeq

    Snappy.decodeInto(frame, 0, frame.length, out, size)
    out.take(size).toSeq shouldBe expected.toSeq
    out.drop(size).toSeq shouldBe Seq.fill(16)(0x5a.toByte)
  }

  test("four pairs pay for seven copies") {
    // Seven copies and four pairs, repeated, then copies: the eighth trailing copy ends the loop
    val shortBreak = Array.fill(7)(copy).flatten ++ Array.fill(4)(pair).flatten
    val prefix     = seed ++ Array.fill(80)(pair).flatten ++ Array.fill(20)(shortBreak).flatten
    val tags       = prefix ++ Array.fill(16)(copy).flatten
    val prefixSize = 4096 + 80 * 8 + 20 * (7 * 12 + 32)
    val size       = prefixSize + 16 * 12
    val header     = Array(((size & 127) | 128).toByte, (size >>> 7).toByte)
    val frame      = header ++ tags
    val expected   = org.xerial.snappy.Snappy.uncompress(frame)
    val out        = Array.fill[Byte](size + 16)(0x5a)

    SnappyWordLoop.prefersWords(tags, 0, tags.length) shouldBe true
    val cursor = SnappyWordLoop.decode(tags, 0, tags.length, out, size)
    (cursor >>> 32).toInt shouldBe prefix.length + 7 * copy.length
    cursor.toInt shouldBe prefixSize + 7 * 12
    out.take(cursor.toInt).toSeq shouldBe expected.take(cursor.toInt).toSeq

    Snappy.decodeInto(frame, 0, frame.length, out, size)
    out.take(size).toSeq shouldBe expected.toSeq
  }

  test("a 24-pair run selects a page only if it ends by tag 129, where the sample ends") {
    // Pairs of two shapes, alternating, then a run of one shape. The seed is tag 1, so a run that
    // starts after k alternating pairs ends at tag 1 + 2 * k + 48.
    val other           = Array[Byte](0, 17, 13, 64)
    def selects(k: Int) =
      val alternating =
        Seq.tabulate(k)(i =>
          if (k - 1 - i) % 2 == 0 then
            other
          else
            pair
        )
      val tags = seed ++ alternating.flatten ++ Array.fill(64)(pair).flatten
      SnappyWordLoop.prefersWords(tags, 0, tags.length)
    selects(40) shouldBe true
    selects(41) shouldBe false
  }

  test("past tag 81 the selector stops only when no 24-pair run can still end in the sample") {
    val other               = Array[Byte](0, 17, 13, 64)
    def alternating(k: Int) =
      Array
        .tabulate(k)(i =>
          if i % 2 == 0 then
            other
          else
            pair
        )
        .flatten
    def selects(parts: Array[Byte]*) =
      val tags = seed ++ parts.flatten
      SnappyWordLoop.prefersWords(tags, 0, tags.length)
    val run = Array.fill(64)(pair).flatten
    // Other tags 80 and 81, then a run from tag 82 to 129; with a third, the run starts at 83
    selects(alternating(39), copy, copy, run) shouldBe true
    selects(alternating(39), copy, copy, copy, run) shouldBe false
    // A 24-pair run found early keeps the page when new runs start after tag 81
    selects(Array.fill(24)(pair).flatten, alternating(40)) shouldBe true
  }

  test("the general loop consumes a tag at its input and output margins") {
    // 8-byte copies at offset 8, two input bytes each
    val size                       = 8192
    val tags                       = Array.fill(200)(Array[Byte](17, 8)).flatten
    def advances(ip: Int, op: Int) =
      val cursor = SnappyLoop.run(tags, ip, tags.length, new Array[Byte](size), op, size)
      (cursor >>> 32).toInt > ip
    advances(tags.length - 24, 100) shouldBe true
    advances(0, size - 72) shouldBe true
  }

  test("the selector gives up at 13 other tags before a 24-pair run, or at 26 in all") {
    def selects(parts: (Array[Byte], Int)*) =
      val tags = seed ++ parts.flatMap((t, n) => Array.fill(n)(t).flatten)
      SnappyWordLoop.prefersWords(tags, 0, tags.length)
    // The seed literal is the first other tag. Each stream fills the 128-tag sample above 80%.
    selects(copy -> 11, pair -> 80) shouldBe true
    selects(copy -> 12, pair -> 80) shouldBe false
    selects(pair -> 24, copy -> 12, pair -> 40) shouldBe true
    selects(pair -> 23, copy -> 12, pair -> 40) shouldBe false
    selects(pair -> 50, copy -> 24, pair -> 10) shouldBe true
    // The 26th other tag ends the scan: the next eight-byte read would run off the array
    val tags = seed ++ Array.fill(24)(pair).flatten ++ Array.fill(25)(copy).flatten
    SnappyWordLoop.prefersWords(tags ++ Array.fill[Byte](7)(0), 0, tags.length + 8) shouldBe false
  }

  test("small pages try the word loop when pairs follow their initial literal") {
    for size <- Seq(4095, 4096, 4097) do
      val n    = size - 80 * 8
      val tags =
        Array[Byte](0xf4.toByte, (n - 1).toByte, ((n - 1) >>> 8).toByte) ++
          Array.tabulate[Byte](n)(_.toByte) ++ Array.fill(80)(pair).flatten
      val frame = Array(((size & 127) | 128).toByte, (size >>> 7).toByte) ++ tags
      val out   = Array.fill[Byte](size + 16)(0x5a)
      SnappyLoop.useFastLoop(tags, 0, tags.length, out, size) shouldBe true
      val literals = Array.fill[Byte](size / 2)(0)
      SnappyLoop.useFastLoop(literals, 0, literals.length, out, size) shouldBe (size > 4096)
      SnappyLoop.useFastLoop(tags, 0, tags.length, tags, size) shouldBe (size > 4096)
      Snappy.decodeInto(frame, 0, frame.length, out, size)
      out.take(size).toSeq shouldBe org.xerial.snappy.Snappy.uncompress(frame).toSeq
      out.drop(size).toSeq shouldBe Seq.fill(16)(0x5a.toByte)
  }

  test("small dictionaries can build history before a run of word pairs") {
    for
      literal <- 1 to 4;
      kind    <- 1 to 2
    do
      val value     = Array.tabulate[Byte](literal)(_.toByte)
      val len       = 8 - literal
      val firstCopy =
        if kind == 1 then
          Array[Byte]((((len - 4) << 2) | 1).toByte, 1)
        else
          Array[Byte]((((len - 1) << 2) | 2).toByte, 1, 0)
      val ordinary = Array[Byte](46, 8, 0)
      val tags     =
        Array(((literal - 1) << 2).toByte) ++ value ++ firstCopy ++
          Array.fill(6)(ordinary).flatten ++ Array.fill(80)(pair).flatten
      val size  = 8 + 6 * 12 + 80 * 8
      val frame = Array(((size & 127) | 128).toByte, (size >>> 7).toByte) ++ tags
      val out   = Array.ofDim[Byte](size)
      SnappyLoop.useFastLoop(tags, 0, tags.length, out, size) shouldBe true
      SnappyWordLoop.prefersWords(tags, 0, tags.length) shouldBe true
      val cursor = SnappyWordLoop.decode(tags, 0, tags.length, out, size)
      (cursor.toInt >= size - 8) shouldBe true
      Snappy.decodeInto(frame, 0, frame.length, out, size)
      out.toSeq shouldBe org.xerial.snappy.Snappy.uncompress(frame).toSeq
  }

  test("the small-page prefix check stays inside the declared input") {
    val out   = Array.ofDim[Byte](4096)
    val bytes = Array.fill[Byte](256)(0)
    pair.copyToArray(bytes)
    SnappyWordLoop.startsWithPair(bytes, 0, 192) shouldBe true
    SnappyLoop.useFastLoop(bytes, 0, 191, out, out.length) shouldBe false
    bytes(0) = 0xf0.toByte
    bytes(1) = 181.toByte
    pair.copyToArray(bytes, 184)
    SnappyWordLoop.startsWithPair(bytes, 0, 192) shouldBe true
    bytes(1) = 182.toByte
    SnappyWordLoop.startsWithPair(bytes, 0, 192) shouldBe false
    java.util.Arrays.fill(bytes, 0, 5, 0xff.toByte)
    bytes(0) = 0xfc.toByte
    SnappyWordLoop.startsWithPair(bytes, 0, 192) shouldBe false
  }

  test("a single matching pair leaves a small page on the shared loop") {
    val literal = Array[Byte](0xf0.toByte, 63) ++ Array.tabulate[Byte](64)(_.toByte)
    val tags    = literal ++ pair ++ Array.fill(64)(copy).flatten
    val size    = 64 + 8 + 64 * 12
    val frame   = Array(((size & 127) | 128).toByte, (size >>> 7).toByte) ++ tags
    val out     = Array.ofDim[Byte](size)
    SnappyWordLoop.startsWithPair(tags, 0, tags.length) shouldBe true
    SnappyLoop.useFastLoop(tags, 0, tags.length, out, size) shouldBe false
    Snappy.decodeInto(frame, 0, frame.length, out, size)
    out.toSeq shouldBe org.xerial.snappy.Snappy.uncompress(frame).toSeq
  }

  test("only pages whose tags are shorter than their output try the word loop") {
    // A long literal, 80 pairs, then k one-byte copies with four offset bytes: each takes five
    // input bytes for one output byte, so at k = 60 the tags outgrow the output
    val n           = 3456
    val farCopy     = Array[Byte](3, 8, 0, 0, 0)
    def run(k: Int) =
      val size = n + 80 * 8 + k
      val tags =
        Array[Byte](0xf4.toByte, (n - 1).toByte, ((n - 1) >>> 8).toByte) ++
          Array.tabulate[Byte](n)(_.toByte) ++ Array.fill(80)(pair).flatten ++
          Array.fill(k)(farCopy).flatten
      SnappyWordLoop.prefersWords(tags, 0, tags.length) shouldBe true
      (tags.length < size) shouldBe (k < 60)
      SnappyLoop.run(tags, 0, tags.length, new Array[Byte](size), 0, size)
    (run(59).toInt > 0) shouldBe true
    run(60).toInt shouldBe 0
  }

end SnappyWordLoopTest
