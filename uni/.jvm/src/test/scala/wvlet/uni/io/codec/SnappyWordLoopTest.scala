package wvlet.uni.io.codec

import wvlet.uni.test.UniTest

class SnappyWordLoopTest extends UniTest:
  // A 4 KiB literal, so that Snappy.decodeInto tries the word loop on these pages
  private val seed =
    Array[Byte](0xf4.toByte, 0xff.toByte, 0x0f.toByte) ++ Array.tabulate[Byte](4096)(_.toByte)

  private val pair = Array[Byte](4, 17, 23, 9, 64)
  private val copy = Array[Byte](46, 32, 0)

  test("resume the general decoder when an eight-byte prefix gives way to ordinary copies") {
    // Two pairs after each group of seven copies keep the word loop going
    val shortBreak = Array.fill(7)(copy).flatten ++ pair ++ pair
    val prefix     = seed ++ Array.fill(80)(pair).flatten ++ shortBreak ++ shortBreak
    val tags       = prefix ++ Array.fill(64)(copy).flatten
    val prefixSize = 4096 + 80 * 8 + 2 * (7 * 12 + 16)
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

  test("only pages of 4 KiB or more try the word loop") {
    for size <- Seq(4095, 4096) do
      val n    = size - 80 * 8
      val tags =
        Array[Byte](0xf4.toByte, (n - 1).toByte, ((n - 1) >>> 8).toByte) ++
          Array.tabulate[Byte](n)(_.toByte) ++ Array.fill(80)(pair).flatten
      // The general loop returns at the long literal; the word loop decodes it and the pairs
      val cursor = SnappyLoop.run(tags, 0, tags.length, new Array[Byte](size), 0, size)
      (cursor.toInt > 0) shouldBe (size >= 4096)
  }

end SnappyWordLoopTest
