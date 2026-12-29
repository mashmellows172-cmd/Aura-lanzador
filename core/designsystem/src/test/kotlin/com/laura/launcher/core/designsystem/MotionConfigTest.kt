package com.laura.launcher.core.designsystem

import androidx.compose.animation.core.Spring
import com.laura.launcher.core.designsystem.motion.AppOpenStyle
import com.laura.launcher.core.designsystem.motion.MotionConfig
import com.laura.launcher.core.designsystem.motion.MotionPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionConfigTest {

    @Test
    fun `all five MotionPreset values are present`() {
        assertEquals(
            listOf(
                MotionPreset.CALM,
                MotionPreset.NOTHING,
                MotionPreset.SNAPPY,
                MotionPreset.MINIMAL,
                MotionPreset.OFF,
            ),
            MotionPreset.entries,
        )
    }

    @Test
    fun `fromPreset CALM configures gentle motion`() {
        val config = MotionConfig.fromPreset(MotionPreset.CALM)

        assertEquals(MotionPreset.CALM, config.preset)
        assertEquals(0.8f, config.speedScale, 0.0001f)
        assertEquals(260f, config.stiffness, 0.0001f)
        assertEquals(0.88f, config.dampingRatio, 0.0001f)
        assertEquals(0.75f, config.waveIntensity, 0.0001f)
        assertEquals(34, config.staggerMs)
        assertEquals(AppOpenStyle.FADE, config.appOpenStyle)
        assertTrue(config.hapticsEnabled)
        assertFalse(config.lock144Hz)
        assertFalse(config.isOff)
    }

    @Test
    fun `fromPreset NOTHING configures default signature motion`() {
        val config = MotionConfig.fromPreset(MotionPreset.NOTHING)

        assertEquals(MotionPreset.NOTHING, config.preset)
        assertEquals(1.0f, config.speedScale, 0.0001f)
        assertEquals(420f, config.stiffness, 0.0001f)
        assertEquals(0.78f, config.dampingRatio, 0.0001f)
        assertEquals(1.0f, config.waveIntensity, 0.0001f)
        assertEquals(22, config.staggerMs)
        assertEquals(AppOpenStyle.SCALE_FROM_ITEM, config.appOpenStyle)
        assertTrue(config.hapticsEnabled)
        assertTrue(config.lock144Hz)
        assertFalse(config.isOff)
    }

    @Test
    fun `fromPreset SNAPPY configures fast responsive motion`() {
        val config = MotionConfig.fromPreset(MotionPreset.SNAPPY)

        assertEquals(MotionPreset.SNAPPY, config.preset)
        assertEquals(1.4f, config.speedScale, 0.0001f)
        assertEquals(780f, config.stiffness, 0.0001f)
        assertEquals(0.72f, config.dampingRatio, 0.0001f)
        assertEquals(1.25f, config.waveIntensity, 0.0001f)
        assertEquals(12, config.staggerMs)
        assertEquals(AppOpenStyle.SCALE_FROM_ITEM, config.appOpenStyle)
        assertTrue(config.hapticsEnabled)
        assertTrue(config.lock144Hz)
        assertFalse(config.isOff)
    }

    @Test
    fun `fromPreset MINIMAL configures reduced non-bouncy motion`() {
        val config = MotionConfig.fromPreset(MotionPreset.MINIMAL)

        assertEquals(MotionPreset.MINIMAL, config.preset)
        assertEquals(1.2f, config.speedScale, 0.0001f)
        assertEquals(Spring.StiffnessMedium, config.stiffness, 0.0001f)
        assertEquals(Spring.DampingRatioNoBouncy, config.dampingRatio, 0.0001f)
        assertEquals(0.35f, config.waveIntensity, 0.0001f)
        assertEquals(0, config.staggerMs)
        assertEquals(AppOpenStyle.FADE, config.appOpenStyle)
        assertFalse(config.hapticsEnabled)
        assertFalse(config.lock144Hz)
        assertFalse(config.isOff)
    }

    @Test
    fun `fromPreset OFF disables animations and haptics`() {
        val config = MotionConfig.fromPreset(MotionPreset.OFF)

        assertEquals(MotionPreset.OFF, config.preset)
        assertEquals(2.0f, config.speedScale, 0.0001f)
        assertEquals(Spring.StiffnessHigh, config.stiffness, 0.0001f)
        assertEquals(1.0f, config.dampingRatio, 0.0001f)
        assertEquals(0f, config.waveIntensity, 0.0001f)
        assertEquals(0, config.staggerMs)
        assertEquals(AppOpenStyle.NONE, config.appOpenStyle)
        assertFalse(config.hapticsEnabled)
        assertFalse(config.lock144Hz)
        assertTrue(config.isOff)
    }

    @Test
    fun `scaledMs scales duration according to preset speedScale`() {
        assertEquals(250, MotionConfig.fromPreset(MotionPreset.CALM).scaledMs(200))
        assertEquals(220, MotionConfig.fromPreset(MotionPreset.NOTHING).scaledMs(220))
        assertEquals(100, MotionConfig.fromPreset(MotionPreset.SNAPPY).scaledMs(140))
        assertEquals(100, MotionConfig.fromPreset(MotionPreset.MINIMAL).scaledMs(120))
        assertEquals(0, MotionConfig.fromPreset(MotionPreset.OFF).scaledMs(220))
    }

    @Test
    fun `scaledMs clamps speedScale and enforces minimum 1ms when active`() {
        val tooSlow = MotionConfig(preset = MotionPreset.NOTHING, speedScale = 0.1f)
        val tooFast = MotionConfig(preset = MotionPreset.NOTHING, speedScale = 5.0f)

        assertEquals(200, tooSlow.scaledMs(100))
        assertEquals(50, tooFast.scaledMs(100))
        assertEquals(1, MotionConfig.fromPreset(MotionPreset.NOTHING).scaledMs(0))
        assertEquals(0, MotionConfig.fromPreset(MotionPreset.OFF).scaledMs(0))
    }

    @Test
    fun `dohertyMs enforces sub-400ms threshold even on slow presets`() {
        assertEquals(360, MotionConfig.fromPreset(MotionPreset.CALM).dohertyMs(360))
        assertEquals(240, MotionConfig.fromPreset(MotionPreset.NOTHING).dohertyMs(240))
        assertEquals(0, MotionConfig.fromPreset(MotionPreset.OFF).dohertyMs(240))
    }
}
