package com.dursunkatar.arnavigation.domain.model

import org.junit.Assert.*
import org.junit.Test

class BearingTest {

    @Test
    fun `valid bearing 0 degrees is created successfully`() {
        val bearing = Bearing(0.0)
        assertEquals(0.0, bearing.degrees, 0.001)
    }

    @Test
    fun `valid bearing 360 degrees is created successfully`() {
        val bearing = Bearing(360.0)
        assertEquals(360.0, bearing.degrees, 0.001)
    }

    @Test
    fun `valid bearing 180 degrees is created successfully`() {
        val bearing = Bearing(180.0)
        assertEquals(180.0, bearing.degrees, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `bearing below 0 throws IllegalArgumentException`() {
        Bearing(-1.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `bearing above 360 throws IllegalArgumentException`() {
        Bearing(361.0)
    }

    @Test
    fun `fromRadians converts 0 radians to 0 degrees`() {
        val bearing = Bearing.fromRadians(0.0)
        assertEquals(0.0, bearing.degrees, 0.001)
    }

    @Test
    fun `fromRadians converts PI radians to 180 degrees`() {
        val bearing = Bearing.fromRadians(Math.PI)
        assertEquals(180.0, bearing.degrees, 0.1)
    }

    @Test
    fun `fromRadians normalizes negative radians to positive bearing`() {
        // -PI/2 radians = -90 degrees → normalized to 270 degrees
        val bearing = Bearing.fromRadians(-Math.PI / 2)
        assertEquals(270.0, bearing.degrees, 0.1)
    }
}
