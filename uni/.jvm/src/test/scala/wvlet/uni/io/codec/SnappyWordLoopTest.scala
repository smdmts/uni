package wvlet.uni.io.codec

import wvlet.uni.test.UniTest

class SnappyWordLoopTest extends UniTest:
  test("resume the general decoder when an eight-byte prefix gives way to ordinary copies") {
    val seed       = Array[Byte](0xf0.toByte, 0xff.toByte) ++ Array.tabulate[Byte](256)(_.toByte)
    val pair       = Array[Byte](4, 17, 23, 9, 64)
    val copy       = Array[Byte](46, 32, 0)
    val shortBreak = Array.fill(7)(copy).flatten ++ pair
    val prefix     = seed ++ Array.fill(80)(pair).flatten ++ shortBreak ++ shortBreak
    val tags       = prefix ++ Array.fill(64)(copy).flatten
    val prefixSize = 256 + 80 * 8 + 2 * (7 * 12 + 8)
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

end SnappyWordLoopTest
