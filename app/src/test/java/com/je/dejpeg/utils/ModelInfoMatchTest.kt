package com.je.dejpeg.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModelInfoMatchTest {

    private val keys = listOf("1x-DeFart-v4", "1x-DeFart-v3", "rmrf")

    @Test
    fun `the matching key is picked out of the set`() {
        assertEquals("1x-DeFart-v3", longestModelInfoKey(keys, "1x-DeFart-v3-fp69.tflite"))
    }

    @Test
    fun `the most specific key wins over a shorter one`() {
        assertEquals(
            "scunet_color_5", longestModelInfoKey(
                listOf("scunet_color_5", "scunet_color_50"), "scunet_color_55_fewgssdfs.tflite"
            )
        )
    }

    @Test
    fun `unknown model names resolve to null`() {
        assertNull(longestModelInfoKey(keys, "creepy_model.tflite"))
    }

    @Test
    fun `empty key set resolves to null`() {
        assertNull(longestModelInfoKey(emptyList(), "literally.tflite"))
    }

    @Test
    fun `matching ignores case`() {
        assertEquals(
            "rmbg", longestModelInfoKey(
                listOf("rmbg", "u2net"), "BriaAI_RMBG_1.4_int8hybrid_t1024.tflite"
            )
        )
    }

    @Test
    fun `a longer key wins when one key is a prefix of another`() {
        assertEquals(
            "1x-Archivist_RGB", longestModelInfoKey(
                listOf("1x-Archivist", "1x-Archivist_RGB"),
                "1x-Archivist_RGB_fp16_t512.tflite"
            )
        )
    }

    @Test
    fun `similarly named models resolve to their own key`() {
        val keys = listOf("1x-UltraCompact-Pretrain", "1x-SuperUltraCompact-Pretrain")
        assertEquals(
            "1x-SuperUltraCompact-Pretrain",
            longestModelInfoKey(keys, "1x-SuperUltraCompact-Pretrain_fp16_t512.tflite")
        )
        assertEquals(
            "1x-UltraCompact-Pretrain",
            longestModelInfoKey(keys, "1x-UltraCompact-Pretrain_fp16_t512.tflite")
        )
    }
}
