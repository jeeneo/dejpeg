package com.je.dejpeg.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelTypeTest {

    @Test
    fun `extension selects the model type`() {
        assertEquals(ModelType.LITERT, ModelType.fromFilename("photo.tflite"))
    }

    @Test
    fun `extension matching ignores case`() {
        assertTrue(ModelType.LITERT.matches("PHOTO.TFLITE"))
        assertTrue(ModelType.LITERT.matches("photo.TfLite"))
    }

    @Test
    fun `unrelated extension matches nothing`() {
        assertNull(ModelType.fromFilename("photo.png"))
        assertNull(ModelType.fromFilename("photo"))
    }

    @Test
    fun `fromString is exact and falls back to litert`() {
        assertEquals(ModelType.LITERT, ModelType.fromString("LITERT"))
        assertEquals(ModelType.LITERT, ModelType.fromString("litert"))
        assertEquals(ModelType.LITERT, ModelType.fromString("nonsense"))
        assertEquals(ModelType.LITERT, ModelType.fromString(null))
    }

    @Test
    fun `oidn resolves when the build enables it`() {
        if (!ModelType.OIDN.enabled) return
        assertEquals(ModelType.OIDN, ModelType.fromFilename("model.tza"))
        assertEquals(ModelType.OIDN, ModelType.fromString("OIDN"))
    }
}
