package com.je.dejpeg.data

import com.je.dejpeg.utils.ModelType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActiveModelResolutionTest {

    @Test
    fun `a matching pair resolves to a selection`() {
        assertEquals(
            ActiveModelSelection(ModelType.LITERT, "1x_FartSample.tflite"),
            resolveActiveModel(ModelType.LITERT, "1x_FartSample.tflite")
        )
    }

    @Test
    fun `an OIDN name is refused for LiteRT`() {
        assertNull(resolveActiveModel(ModelType.LITERT, "weighty.tza"))
    }

    @Test
    fun `a LiteRT name is refused for OIDN`() {
        assertNull(resolveActiveModel(ModelType.OIDN, "ahh.tflite"))
    }

    @Test
    fun `a missing name resolves to nothing`() {
        assertNull(resolveActiveModel(ModelType.OIDN, null))
    }

    @Test
    fun `a missing type resolves to nothing`() {
        assertNull(resolveActiveModel(null, "ahh.tflite"))
    }
}
