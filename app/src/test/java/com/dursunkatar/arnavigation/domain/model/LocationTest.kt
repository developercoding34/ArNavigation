package com.dursunkatar.arnavigation.domain.model

import org.junit.Assert.*
import org.junit.Test

class LocationTest {

    @Test
    fun `valid location at origin is valid`() {
        val location = Location(0.0, 0.0)
        assertTrue(location.isValid())
    }

    @Test
    fun `valid location with extreme coordinates is valid`() {
        val north = Location(90.0, 180.0)
        assertTrue(north.isValid())
        val south = Location(-90.0, -180.0)
        assertTrue(south.isValid())
    }

    @Test
    fun `latitude above 90 is invalid`() {
        val location = Location(91.0, 0.0)
        assertFalse(location.isValid())
    }

    @Test
    fun `latitude below -90 is invalid`() {
        val location = Location(-91.0, 0.0)
        assertFalse(location.isValid())
    }

    @Test
    fun `longitude above 180 is invalid`() {
        val location = Location(0.0, 181.0)
        assertFalse(location.isValid())
    }

    @Test
    fun `longitude below -180 is invalid`() {
        val location = Location(0.0, -181.0)
        assertFalse(location.isValid())
    }
}
