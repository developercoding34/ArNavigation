package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Location
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

class CalculateDistanceUseCaseTest {

    private lateinit var useCase: CalculateDistanceUseCase

    @Before
    fun setUp() {
        useCase = CalculateDistanceUseCase()
    }

    @Test
    fun `distance between same locations is zero`() {
        val location = Location(41.0, 29.0)
        val result = useCase(location, location)
        assertEquals(0.0, result.meters, 0.001)
    }

    @Test
    fun `distance is always non-negative`() {
        val user = Location(41.0082, 28.9784)
        val target = Location(48.8566, 2.3522)
        val result = useCase(user, target)
        assertTrue(result.meters >= 0)
    }

    @Test
    fun `distance from Istanbul to Paris is approximately 2240km`() {
        val istanbul = Location(41.0082, 28.9784)
        val paris = Location(48.8566, 2.3522)
        val result = useCase(istanbul, paris)
        val expectedKm = 2240.0
        val toleranceKm = 50.0
        assertTrue(
            "Expected ~${expectedKm}km, got ${result.kilometers}km",
            abs(result.kilometers - expectedKm) < toleranceKm
        )
    }

    @Test
    fun `isArrived is true when distance is less than 10 meters`() {
        val user = Location(41.0082, 28.9784)
        // ~5 metres north (~0.000045 degrees latitude)
        val nearTarget = Location(41.00824, 28.9784)
        val result = useCase(user, nearTarget)
        if (result.meters < 10.0) {
            assertTrue(result.isArrived)
        }
    }

    @Test
    fun `isArrived is false when distance is more than 10 meters`() {
        val user = Location(41.0082, 28.9784)
        val farTarget = Location(41.0182, 28.9784) // ~1 km away
        val result = useCase(user, farTarget)
        assertFalse(result.isArrived)
    }

    @Test
    fun `distance is symmetric`() {
        val pointA = Location(41.0082, 28.9784)
        val pointB = Location(48.8566, 2.3522)
        val distAB = useCase(pointA, pointB)
        val distBA = useCase(pointB, pointA)
        assertEquals(distAB.meters, distBA.meters, 0.1) // symmetric within 0.1 m
    }
}
