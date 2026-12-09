package com.nothing.vpn.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

object NothingRadius {
    val Bar = 0.dp
    val Xs = 6.dp
    val Sm = 6.dp
    val Md = 6.dp
    val Lg = 8.dp
    val Xl = 8.dp
    val Pill = 999.dp
}

object NothingShapes {
    val Dialog: Shape = RoundedCornerShape(NothingRadius.Xl)
    val Sheet: Shape = RoundedCornerShape(topStart = NothingRadius.Xl, topEnd = NothingRadius.Xl)
    val Pill: Shape = RoundedCornerShape(NothingRadius.Pill)
}

object NothingStroke {
    val Hairline = 1.dp
}

object NothingType {
    val Micro = 11.sp
    val Caption = 11.sp
    val Small = 14.sp
    val Body = 16.sp
    val BodyStrong = 16.sp
    val Title = 20.sp
    val Heading = 24.sp
    val Headline = 32.sp
}

object NothingLineHeight {
    val Micro = 16.sp
    val Caption = 16.sp
    val Small = 20.sp
    val Body = 24.sp
    val BodyStrong = 24.sp
    val Title = 24.sp
    val Heading = 28.sp
    val Headline = 38.sp
}

object NothingTracking {
    val Micro = 0.02.em
    val Caption = 0.02.em
    val Small = 0.sp
    val Body = 0.sp
    val BodyStrong = 0.sp
    val Heading = 0.sp
    val Headline = 0.sp
}

object NothingDesignMotion {
    const val Quick = 150
    const val Fast = 200
    const val Standard = 200
    const val Emphasized = 400

    const val PressControl = 1f
    const val PressCard = 1f
}

object NothingTransitions {
    private val ease = NothingMotion.FluidEase

    val Push: ContentTransform
        get() = (slideInHorizontally(tween(NothingDesignMotion.Emphasized, easing = ease)) { (it * 0.06f).toInt() } +
            fadeIn(tween(NothingDesignMotion.Emphasized, easing = ease)))
            .togetherWith(fadeOut(tween(NothingDesignMotion.Fast, easing = ease)))

    val Pop: ContentTransform
        get() = (slideInHorizontally(tween(NothingDesignMotion.Emphasized, easing = ease)) { -(it * 0.06f).toInt() } +
            fadeIn(tween(NothingDesignMotion.Emphasized, easing = ease)))
            .togetherWith(fadeOut(tween(NothingDesignMotion.Fast, easing = ease)))

    val Modal: ContentTransform
        get() = fadeIn(tween(NothingDesignMotion.Emphasized, easing = ease))
            .togetherWith(fadeOut(tween(NothingDesignMotion.Fast, easing = ease)))

    val Fade: ContentTransform
        get() = fadeIn(tween(NothingDesignMotion.Standard, easing = ease))
            .togetherWith(fadeOut(tween(NothingDesignMotion.Fast, easing = ease)))
}

@Immutable
data class NothingPhaseColors(
    val canvas: Color,
    val surface: Color,
    val border: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color
)

@Composable
@ReadOnlyComposable
fun nothingPhaseColors(phase: Int): NothingPhaseColors {
    val p = LocalNothingPalette.current
    return NothingPhaseColors(
        canvas = p.canvas, surface = p.surface, border = p.border, ink = p.ink, muted = p.inkSecondary,
        accent = when (phase) { 2 -> p.matrixGreen; 1 -> p.warning; else -> p.inkSecondary },
        onAccent = p.onInvertedSurface
    )
}

object NothingBar {
    const val FillAlpha = 1f
    val CardShape: Shape = RoundedCornerShape(36.dp)
    val Fill: Color
        @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.pillNavFill.copy(alpha = FillAlpha)
    val Border: Color
        @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.pillNavBorder
    val Height = 60.dp
    val Shape: Shape = RoundedCornerShape(NothingRadius.Pill)
}

val NothingUploadAccent: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.inkSecondary

object NothingDialog {
    val Shape: Shape = NothingShapes.Dialog
    val containerColor: Color
        @Composable @ReadOnlyComposable get() = NothingSurface
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NothingModalSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = NothingSurface,
        shape = NothingShapes.Sheet,
        dragHandle = { BottomSheetDefaults.DragHandle(color = NothingLine2) },
        content = content
    )
}
