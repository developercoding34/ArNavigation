package com.dursunkatar.arnavigation.util

import org.junit.Assert.*
import org.junit.Test

class MathUtilsTest {

    @Test
    fun `normalizeAngle 0 remains 0`() {
        assertEquals(0.0, MathUtils.normalizeAngle(0.0), 0.001)
    }

    @Test
    fun `normalizeAngle 180 remains 180`() {
        assertEquals(180.0, MathUtils.normalizeAngle(180.0), 0.001)
    }

    @Test
    fun `normalizeAngle 270 becomes negative 90`() {
        assertEquals(-90.0, MathUtils.normalizeAngle(270.0), 0.001)
    }

    @Test
    fun `normalizeAngle 360 becomes 0`() {
        assertEquals(0.0, MathUtils.normalizeAngle(360.0), 0.001)
    }

    @Test
    fun `normalizeAngle negative 90 remains negative 90`() {
        assertEquals(-90.0, MathUtils.normalizeAngle(-90.0), 0.001)
    }

    @Test
    fun `normalizeAngle 181 becomes negative 179`() {
        assertEquals(-179.0, MathUtils.normalizeAngle(181.0), 0.001)
    }

    @Test
    fun `lowPassFilter returns input when alpha is 1 and previous is 0`() {
        val result = MathUtils.lowPassFilter(10f, 0f, 1.0f)
        assertEquals(10f, result, 0.001f)
    }

    @Test
    fun `lowPassFilter with alpha 0 returns previous value`() {
        val result = MathUtils.lowPassFilter(10f, 5f, 0.0f)
        assertEquals(5f, result, 0.001f)
    }

    @Test
    fun `lowPassFilter with alpha 1 returns current value`() {
        val result = MathUtils.lowPassFilter(10f, 5f, 1.0f)
        assertEquals(10f, result, 0.001f)
    }

    @Test
    fun `lowPassFilter with alpha 0_5 returns midpoint`() {
        val result = MathUtils.lowPassFilter(10f, 0f, 0.5f)
        assertEquals(5f, result, 0.001f)
    }

    @Test
    fun `degreesToRadians converts 180 to PI`() {
        assertEquals(Math.PI, MathUtils.degreesToRadians(180.0), 0.001)
    }

    @Test
    fun `radiansToDegrees converts PI to 180`() {
        assertEquals(180.0, MathUtils.radiansToDegrees(Math.PI), 0.001)
    }
}
