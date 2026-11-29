package com.je.dejpeg.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreadUtilsTest {

    private val cores: Int get() = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

    @Test
    fun `unset or non positive configured count uses the auto heuristic`() {
        listOf(null, 0, -4).forEach { configured ->
            val resolved = ThreadUtils.resolveThreadCount(configured)
            assertTrue(
                "resolved $resolved for configured=$configured",
                resolved == 1 || resolved == 2 || resolved == 4
            )
        }
    }

    @Test
    fun `explicit count is clamped to the available processors`() {
        assertEquals(1, ThreadUtils.resolveThreadCount(1))
        assertEquals(cores, ThreadUtils.resolveThreadCount(cores + 10))
    }
}
