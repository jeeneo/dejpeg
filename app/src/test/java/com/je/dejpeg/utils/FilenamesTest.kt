package com.je.dejpeg.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FilenamesTest {

    @Test
    fun `surrounding whitespace is trimmed`() {
        assertEquals("photo", sanitizeFilename("  photo  "))
    }

    @Test
    fun `characters the filesystem rejects are replaced`() {
        assertEquals("a_b_c_d_e_f_g_h_i", sanitizeFilename("a/b\\c:d*e?f\"g<h>i"))
    }

    @Test
    fun `blank input falls back`() {
        assertEquals("image", sanitizeFilename("   "))
        assertEquals("untitled", sanitizeFilename("", "untitled"))
    }

    @Test
    fun `dots and spaces inside the name are kept`() {
        assertEquals("my.photo 2", sanitizeFilename("my.photo 2"))
    }

    @Test
    fun `a typed image extension is stripped`() {
        assertEquals("photo", withoutImageExtension("photo.jpg"))
        assertEquals("photo", withoutImageExtension("photo.PNG"))
        assertEquals("my.photo", withoutImageExtension("my.photo.jpeg"))
        assertEquals("photo", withoutImageExtension("  photo.webp  "))
    }

    @Test
    fun `dotted names that are not image extensions are kept`() {
        assertEquals("v2.0", withoutImageExtension("v2.0"))
        assertEquals("photo_1x_StarSample_V2.0_Lite_NS", withoutImageExtension("photo_1x_StarSample_V2.0_Lite_NS"))
    }

    @Test
    fun `control characters are dropped from import names`() {
        assertEquals("photo.png", displayFilename("pho\u0000to\n.png"))
    }

    @Test
    fun `long import names keep their extension`() {
        val result = displayFilename("a".repeat(200) + ".jpeg")
        assertEquals("a".repeat(MAX_FILENAME_LENGTH) + ".jpeg", result)
    }

    @Test
    fun `blank import names fall back`() {
        assertEquals("image", displayFilename(null))
        assertEquals("image", displayFilename("   "))
    }

    @Test
    fun `only the last extension is stripped from an import name`() {
        assertEquals("photo", withoutExtension("photo.jpg"))
        assertEquals("my.photo", withoutExtension("my.photo.png"))
        assertEquals("photo", withoutExtension("photo"))
        assertEquals("image", withoutExtension(null))
    }
}
