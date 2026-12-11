package com.laura.launcher.feature.home

import kotlin.math.exp

/**
 * Pure Gaussian wave falloff helpers for the A–Z drawer index rail and app rows.
 */
internal fun gaussianFalloff(distance: Float, spread: Float): Float {
    if (spread <= 0f) return 0f
    return exp(-(distance * distance) / spread)
}

internal fun gaussianRailFalloff(dy: Float, sigmaPx: Float): Float {
    if (sigmaPx <= 0f) return 0f
    return gaussianFalloff(distance = dy, spread = 2f * sigmaPx * sigmaPx)
}

internal fun computeWaveShiftX(
    maxShiftPx: Float,
    waveIntensity: Float,
    falloff: Float,
    waveActive: Float,
    leftHanded: Boolean,
): Float {
    val sign = if (leftHanded) 1f else -1f
    return sign * maxShiftPx * waveIntensity * falloff * waveActive
}

internal fun computeRailWaveScale(
    waveIntensity: Float,
    falloff: Float,
    waveActive: Float,
): Float = 1f + 0.95f * waveIntensity * falloff * waveActive

internal fun computeRowWaveScale(
    dist: Float,
    waveActive: Float,
): Float = 1f + 0.16f * gaussianFalloff(distance = dist, spread = 3.5f) * waveActive

internal fun computeRowWaveAlpha(
    dist: Float,
): Float = 0.50f + 0.50f * gaussianFalloff(distance = dist, spread = 6.0f)
