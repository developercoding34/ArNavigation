package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Location
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

class CalculateBearingUseCaseTest {

    private lateinit var useCase: CalculateBearingUseCase

    @Before
    fun setUp() {
        useCase = CalculateBearingUseCase()
    }

    @Test
    fun `bearing due north returns 0 degrees`() {
        val user = Location(0.0, 0.0)
        val target = Location(1.0, 0.0) // north
        val result = useCase(user, target)
        assertTrue(
            "Expected ~0°, got ${result.degrees}",
            abs(result.degrees) < 1.0 || abs(result.degrees - 360) < 1.0
        )
    }

    @Test
    fun `bearing due east returns 90 degrees`() {
        val user = Location(0.0, 0.0)
        val target = Location(0.0, 1.0) // east
        val result = useCase(user, target)
        assertTrue("Expected ~90°, got ${result.degrees}", abs(result.degrees - 90.0) < 1.0)
    }

    @Test
    fun `bearing due south returns 180 degrees`() {
        val user = Location(1.0, 0.0)
        val target = Location(0.0, 0.0) // south
        val result = useCase(user, target)
        assertTrue("Expected ~180°, got ${result.degrees}", abs(result.degrees - 180.0) < 1.0)
    }

    @Test
    fun `bearing due west returns 270 degrees`() {
        val user = Location(0.0, 1.0)
        val target = Location(0.0, 0.0) // west
        val result = useCase(user, target)
        assertTrue("Expected ~270°, got ${result.degrees}", abs(result.degrees - 270.0) < 1.0)
    }

    @Test
    fun `bearing to same location returns 0 degrees`() {
        val location = Location(41.0, 29.0)
        val result = useCase(location, location)
        assertEquals(0.0, result.degrees, 0.001)
    }

    @Test
    fun `bearing is always in 0 to 360 range`() {
        val testCases = listOf(
            Pair(Location(41.0, 29.0), Location(48.8566, 2.3522)),        // Istanbul to Paris
            Pair(Location(40.7128, -74.0060), Location(51.5074, -0.1278)), // NYC to London
            Pair(Location(-33.8688, 151.2093), Location(35.6762, 139.6503)) // Sydney to Tokyo
        )
        testCases.forEach { (user, target) ->
            val result = useCase(user, target)
            assertTrue(
                "Bearing ${result.degrees} not in 0-360",
                result.degrees in 0.0..360.0
            )
        }
    }

    @Test
    fun `bearing from Istanbul to London is approximately northwest`() {
        val istanbul = Location(41.0082, 28.9784)
        val london = Location(51.5074, -0.1278)
        val result = useCase(istanbul, london)
        // Northwest bearing should be between 270 and 360 degrees
        assertTrue(
            "Expected NW bearing, got ${result.degrees}",
            result.degrees > 270.0 || result.degrees < 10.0
        )
    }
}
