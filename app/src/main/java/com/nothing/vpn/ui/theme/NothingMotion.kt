package com.nothing.vpn.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

object NothingMotion {
    val FluidEase = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

    const val ControlMs = 200

    fun <T> control(): AnimationSpec<T> = tween(ControlMs, easing = FluidEase)

    fun <T> snappySpring(): AnimationSpec<T> = control()
}

fun Modifier.nothingPressScale(
    interactionSource: InteractionSource,
    @Suppress("UNUSED_PARAMETER") pressedScale: Float = 1f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val a by animateFloatAsState(
        targetValue = if (isPressed) 0.6f else 1f,
        animationSpec = NothingMotion.control(),
        label = "nothing_press_opacity"
    )
    this.graphicsLayer { alpha = a }
}
