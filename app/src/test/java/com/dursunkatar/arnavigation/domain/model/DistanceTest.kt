package com.dursunkatar.arnavigation.domain.model

import org.junit.Assert.*
import org.junit.Test

class DistanceTest {

    @Test
    fun `distance of 0 meters is valid`() {
        val distance = Distance(0.0)
        assertEquals(0.0, distance.meters, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative distance throws IllegalArgumentException`() {
        Distance(-1.0)
    }

    @Test
    fun `kilometers property converts correctly`() {
        val distance = Distance(1000.0)
        assertEquals(1.0, distance.kilometers, 0.001)
    }

    @Test
    fun `isArrived is true when distance is less than 10 meters`() {
        val distance = Distance(5.0)
        assertTrue(distance.isArrived)
    }

    @Test
    fun `isArrived is false when distance is exactly 10 meters`() {
        val distance = Distance(10.0)
        assertFalse(distance.isArrived)
    }

    @Test
    fun `isArrived is false when distance is more than 10 meters`() {
        val distance = Distance(100.0)
        assertFalse(distance.isArrived)
    }
}
