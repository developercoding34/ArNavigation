package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Distance
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FormatDistanceUseCaseTest {

    private lateinit var useCase: FormatDistanceUseCase

    @Before
    fun setUp() {
        useCase = FormatDistanceUseCase()
    }

    @Test
    fun `formats meters under 1000 as whole number with m suffix`() {
        val result = useCase(Distance(500.0))
        assertEquals("500 m", result)
    }

    @Test
    fun `formats 999 meters correctly`() {
        val result = useCase(Distance(999.0))
        assertEquals("999 m", result)
    }

    @Test
    fun `formats 1000 meters as 1_0 km`() {
        val result = useCase(Distance(1000.0))
        assertEquals("1.0 km", result)
    }

    @Test
    fun `formats 1500 meters as 1_5 km`() {
        val result = useCase(Distance(1500.0))
        assertEquals("1.5 km", result)
    }

    @Test
    fun `formats large distance in km with km suffix`() {
        val result = useCase(Distance(2240000.0))
        assertTrue("Expected km suffix, got $result", result.endsWith("km"))
    }

    @Test
    fun `formats 0 meters as 0 m`() {
        val result = useCase(Distance(0.0))
        assertEquals("0 m", result)
    }

    @Test
    fun `formats decimal meters by truncating to long`() {
        // Implementation uses toLong() which truncates (not rounds)
        val result = useCase(Distance(150.7))
        assertEquals("150 m", result)
    }
}
