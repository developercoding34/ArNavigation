package com.dursunkatar.arnavigation.data.filter

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class LowPassFilterTest {

    private lateinit var filter: LowPassFilter

    @Before
    fun setUp() {
        filter = LowPassFilter(alpha = 0.5f)
    }

    @Test
    fun `first filter call returns input unchanged`() {
        val result = filter.filter(floatArrayOf(10f, 20f, 30f))
        assertArrayEquals(floatArrayOf(10f, 20f, 30f), result, 0.001f)
    }

    @Test
    fun `second filter call applies smoothing`() {
        filter.filter(floatArrayOf(0f, 0f, 0f)) // initialize previous to [0,0,0]
        val result = filter.filter(floatArrayOf(10f, 10f, 10f)) // alpha=0.5 → 0+0.5*(10-0)=5
        assertArrayEquals(floatArrayOf(5f, 5f, 5f), result, 0.001f)
    }

    @Test
    fun `reset clears previous state`() {
        filter.filter(floatArrayOf(100f))
        filter.reset()
        val result = filter.filter(floatArrayOf(10f)) // after reset, first call returns input as-is
        assertArrayEquals(floatArrayOf(10f), result, 0.001f)
    }

    @Test
    fun `scalar filter initializes on first call then smooths on second`() {
        val filter1 = LowPassFilter(alpha = 0.5f)
        filter1.filter(0f) // initialize previous to 0
        val result = filter1.filter(10f) // 0 + 0.5*(10-0) = 5
        assertEquals(5f, result, 0.001f)
    }

    @Test
    fun `filter with alpha 0_1 heavily smooths signal`() {
        val heavyFilter = LowPassFilter(alpha = 0.1f)
        heavyFilter.filter(floatArrayOf(0f)) // initialize previous to 0
        val result = heavyFilter.filter(floatArrayOf(100f)) // 0 + 0.1*(100-0) = 10
        assertArrayEquals(floatArrayOf(10f), result, 0.001f)
    }
}
