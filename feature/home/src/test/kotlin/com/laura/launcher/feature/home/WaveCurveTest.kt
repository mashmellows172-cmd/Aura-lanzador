package com.laura.launcher.feature.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class WaveCurveTest {

    @Test
    fun `gaussian falloff peaks at 1_0 at center`() {
        assertEquals(1.0f, gaussianFalloff(distance = 0f, spread = 5.0f), 1e-6f)
        assertEquals(1.0f, gaussianRailFalloff(dy = 0f, sigmaPx = 50f), 1e-6f)
        assertEquals(1.0f, computeRowWaveAlpha(dist = 0f), 1e-6f)
        assertEquals(1.16f, computeRowWaveScale(dist = 0f, waveActive = 1f), 1e-6f)
        assertEquals(1.95f, computeRailWaveScale(waveIntensity = 1f, falloff = 1f, waveActive = 1f), 1e-6f)
    }

    @Test
    fun `gaussian falloff decays monotonically with distance`() {
        val distances = listOf(0f, 0.5f, 1f, 2f, 4f, 8f, 16f)
        val rowValues = distances.map { gaussianFalloff(distance = it, spread = 5.0f) }
        for (i in 0 until rowValues.lastIndex) {
            assertTrue(
                "Expected strictly decreasing falloff at index $i: ${rowValues[i]} > ${rowValues[i + 1]}",
                rowValues[i] > rowValues[i + 1],
            )
        }

        val dyOffsets = listOf(0f, 10f, 25f, 50f, 100f, 200f)
        val railValues = dyOffsets.map { gaussianRailFalloff(dy = it, sigmaPx = 50f) }
        for (i in 0 until railValues.lastIndex) {
            assertTrue(
                "Expected strictly decreasing rail falloff at index $i: ${railValues[i]} > ${railValues[i + 1]}",
                railValues[i] > railValues[i + 1],
            )
        }
    }

    @Test
    fun `gaussian falloff is symmetric around center`() {
        for (d in listOf(0.5f, 1.5f, 3f, 7f)) {
            assertEquals(
                gaussianFalloff(distance = d, spread = 5.0f),
                gaussianFalloff(distance = -d, spread = 5.0f),
                1e-6f,
            )
            assertEquals(
                gaussianRailFalloff(dy = d * 10f, sigmaPx = 50f),
                gaussianRailFalloff(dy = -d * 10f, sigmaPx = 50f),
                1e-6f,
            )
        }
    }

    @Test
    fun `wave shift and scale delta are zero when waveIntensity is zero`() {
        val peakFalloff = gaussianRailFalloff(dy = 0f, sigmaPx = 50f)
        assertEquals(
            0f,
            computeWaveShiftX(
                maxShiftPx = 52f,
                waveIntensity = 0f,
                falloff = peakFalloff,
                waveActive = 1f,
                leftHanded = false,
            ),
            1e-6f,
        )
        assertEquals(
            0f,
            computeWaveShiftX(
                maxShiftPx = 52f,
                waveIntensity = 0f,
                falloff = peakFalloff,
                waveActive = 1f,
                leftHanded = true,
            ),
            1e-6f,
        )
        assertEquals(
            1.0f,
            computeRailWaveScale(
                waveIntensity = 0f,
                falloff = peakFalloff,
                waveActive = 1f,
            ),
            1e-6f,
        )
    }

    @Test
    fun `wave shift respects handedness sign and decays with distance`() {
        val nearFalloff = gaussianRailFalloff(dy = 10f, sigmaPx = 50f)
        val farFalloff = gaussianRailFalloff(dy = 80f, sigmaPx = 50f)

        val rightHandNear = computeWaveShiftX(44f, 1.0f, nearFalloff, 1.0f, leftHanded = false)
        val leftHandNear = computeWaveShiftX(44f, 1.0f, nearFalloff, 1.0f, leftHanded = true)
        val rightHandFar = computeWaveShiftX(44f, 1.0f, farFalloff, 1.0f, leftHanded = false)

        assertTrue(rightHandNear < 0f)
        assertTrue(leftHandNear > 0f)
        assertEquals(abs(rightHandNear), abs(leftHandNear), 1e-6f)
        assertTrue(abs(rightHandNear) > abs(rightHandFar))
    }

    @Test
    fun `non-positive spread or sigma returns zero safely`() {
        assertEquals(0f, gaussianFalloff(distance = 0f, spread = 0f), 1e-6f)
        assertEquals(0f, gaussianFalloff(distance = 1f, spread = -2f), 1e-6f)
        assertEquals(0f, gaussianRailFalloff(dy = 0f, sigmaPx = 0f), 1e-6f)
        assertEquals(0f, gaussianRailFalloff(dy = 5f, sigmaPx = -10f), 1e-6f)
    }
}
