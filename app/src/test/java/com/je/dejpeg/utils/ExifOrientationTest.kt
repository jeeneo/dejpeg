package com.je.dejpeg.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class ExifOrientationTest {

    /** Tiny big/little endian writer so the fixtures read like the TIFF structure they model. */
    private class Bytes {
        private val out = ByteArrayOutputStream()

        fun u8(vararg v: Int) = apply { v.forEach { out.write(it and 0xFF) } }
        fun le16(v: Int) = u8(v and 0xFF, (v shr 8) and 0xFF)
        fun be16(v: Int) = u8((v shr 8) and 0xFF, v and 0xFF)
        fun le32(v: Int) =
            u8(v and 0xFF, (v shr 8) and 0xFF, (v shr 16) and 0xFF, (v shr 24) and 0xFF)

        fun be32(v: Int) =
            u8((v shr 24) and 0xFF, (v shr 16) and 0xFF, (v shr 8) and 0xFF, v and 0xFF)

        fun ascii(s: String) = apply {
            s.toByteArray(Charsets.US_ASCII).forEach { out.write(it.toInt()) }
        }

        fun bytes(): ByteArray = out.toByteArray()
    }

    /** The APP1 payload the parser expects: "Exif\0\0" followed by a TIFF header and one IFD. */
    private fun app1Payload(orientation: Int, bigEndian: Boolean): ByteArray {
        val b = Bytes().ascii("Exif").u8(0, 0)
        if (bigEndian) {
            b.ascii("MM").be16(0x002A).be32(8)
            b.be16(1) // one directory entry
            b.be16(0x0112).be16(3).be32(1) // tag Orientation, type SHORT, count 1
            b.be16(orientation).be16(0) // value plus padding
            b.be32(0) // no next IFD
        } else {
            b.ascii("II").le16(0x002A).le32(8)
            b.le16(1)
            b.le16(0x0112).le16(3).le32(1)
            b.le16(orientation).le16(0)
            b.le32(0)
        }
        return b.bytes()
    }

    private fun jpegWithApp1(payload: ByteArray): ByteArray =
        Bytes().u8(0xFF, 0xD8).u8(0xFF, 0xE1).be16(payload.size + 2).bytes() + payload

    private fun orientationOf(bytes: ByteArray): Int =
        ExifOrientation.getOrientation(ByteArrayInputStream(bytes))

    @Test
    fun `reads every orientation from a little endian segment`() {
        for (expected in 1..8) {
            assertEquals(
                "orientation $expected",
                expected,
                orientationOf(jpegWithApp1(app1Payload(expected, bigEndian = false)))
            )
        }
    }

    @Test
    fun `reads a big endian segment`() {
        for (expected in listOf(1, 3, 6, 8)) {
            assertEquals(
                "orientation $expected",
                expected,
                orientationOf(jpegWithApp1(app1Payload(expected, bigEndian = true)))
            )
        }
    }

    @Test
    fun `out of range orientation falls back to normal`() {
        assertEquals(
            ExifOrientation.ORIENTATION_NORMAL,
            orientationOf(jpegWithApp1(app1Payload(9, bigEndian = false)))
        )
    }

    @Test
    fun `non jpeg input falls back to normal`() {
        val pngMagic = byteArrayOf(
            0x89.toByte(), 0x50.toByte(), 0x4E.toByte(), 0x47.toByte()
        )
        assertEquals(ExifOrientation.ORIENTATION_NORMAL, orientationOf(pngMagic))
    }

    @Test
    fun `empty input falls back to normal`() {
        assertEquals(ExifOrientation.ORIENTATION_NORMAL, orientationOf(ByteArray(0)))
    }

    @Test
    fun `scan start without app1 falls back to normal`() {
        val bytes = Bytes().u8(0xFF, 0xD8).u8(0xFF, 0xDA).be16(2).bytes()
        assertEquals(ExifOrientation.ORIENTATION_NORMAL, orientationOf(bytes))
    }

    @Test
    fun `truncated app1 falls back to normal`() {
        val bytes = Bytes().u8(0xFF, 0xD8).u8(0xFF, 0xE1).be16(40).bytes()
        assertEquals(ExifOrientation.ORIENTATION_NORMAL, orientationOf(bytes))
    }

    @Test
    fun `transposed covers the rotation and mirror cases`() {
        (1..4).forEach { assertFalse(ExifOrientation.isTransposed(it)) }
        (5..8).forEach { assertTrue(ExifOrientation.isTransposed(it)) }
    }
}
