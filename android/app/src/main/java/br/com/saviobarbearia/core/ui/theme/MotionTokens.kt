package br.com.saviobarbearia.core.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** Shared values from docs/design/MOTION.md. Durations and delays are in milliseconds. */
object MotionTokens {
    const val Instant = 100
    const val Short = 200
    const val Medium = 300
    const val Back = 250
    const val Stagger = 40
    const val MaxStaggeredItems = 6
    const val SoftDampingRatio = 0.75f
    const val SoftStiffness = 400f
    const val ButtonPressedScale = 0.96f
    const val CardPressedScale = 0.98f
    const val VoiceNoteScale = 1.15f
    // Cue offsets for the approved bundled Cedar preview.
    val CedarNotePositions = listOf(0, 300, 700)
    const val CedarSpeechPosition = 2850

    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Enter = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun <T> softSpring() = spring<T>(dampingRatio = SoftDampingRatio, stiffness = SoftStiffness)

    fun <T> fade(durationMillis: Int) = tween<T>(durationMillis, easing = Standard)
}

/** Pass the active mode to components. Reduced motion uses fades instead of spatial animation. */
enum class MotionMode { Normal, Reduced }
