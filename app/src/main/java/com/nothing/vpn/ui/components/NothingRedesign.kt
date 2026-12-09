package com.nothing.vpn.ui.components

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import com.nothing.vpn.ui.theme.NothingSizes
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingDesignMotion
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingSpace
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.nothing.vpn.ui.theme.NothingText
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingBackdropDot
import com.nothing.vpn.ui.theme.NothingMotion
import com.nothing.vpn.ui.theme.NothingPillActiveBg
import com.nothing.vpn.ui.theme.NothingPillActiveIcon
import com.nothing.vpn.ui.theme.NothingTopBtnBorder
import com.nothing.vpn.ui.theme.nothingPressScale

@Composable
fun NothingDotMatrixBackdrop(
    modifier: Modifier = Modifier,
    dotColor: Color = NothingBackdropDot,
    spacing: Dp = 64.dp,
    dotRadius: Dp = 0.65.dp
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val stepPx = spacing.toPx().coerceAtLeast(8f)
        val rPx = dotRadius.toPx().coerceAtLeast(0.65f)
        var y = stepPx * 0.5f
        while (y < size.height) {
            var x = stepPx * 0.5f
            while (x < size.width) {
                drawCircle(
                    color = dotColor,
                    radius = rPx,
                    center = Offset(x, y)
                )
                x += stepPx
            }
            y += stepPx
        }
    }
}

@Composable
fun NothingDottedDivider(
    modifier: Modifier = Modifier,
    color: Color = com.nothing.vpn.ui.theme.NothingBorder
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        val dot = 1.5.dp.toPx()
        val step = 5.dp.toPx()
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(dot / 2f, size.height / 2f),
            end = androidx.compose.ui.geometry.Offset(size.width - dot / 2f, size.height / 2f),
            strokeWidth = dot,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(0.01f, step), 0f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NothingPillTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tabTestTags: List<String> = emptyList(),
    onLongPressTab: (Int) -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(NothingSpace.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = index == selectedIndex
            val tag = tabTestTags.getOrNull(index)
            val interactionSource = remember { MutableInteractionSource() }
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) NothingPillActiveBg else Color.Transparent,
                animationSpec = tween(durationMillis = NothingDesignMotion.Fast, easing = NothingMotion.FluidEase),
                label = "pill_tab_bg_$index"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) NothingPillActiveBg else NothingTopBtnBorder,
                animationSpec = tween(durationMillis = NothingDesignMotion.Fast, easing = NothingMotion.FluidEase),
                label = "pill_tab_border_$index"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) NothingPillActiveIcon else NothingInk,
                animationSpec = tween(durationMillis = NothingDesignMotion.Fast, easing = NothingMotion.FluidEase),
                label = "pill_tab_text_$index"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                    .nothingPressScale(interactionSource, pressedScale = NothingDesignMotion.PressControl)
                    .clip(CircleShape)
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        role = Role.Tab,
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongPressTab(index)
                        },
                        onClick = { onSelectTab(index) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = containerColor,
                    border = BorderStroke(NothingStroke.Hairline, borderColor)
                ) {
                    Text(
                        text = title,
                        style = NothingText.Caption,
                        color = contentColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = NothingSpace.Lg, vertical = NothingSpace.Sm)
                    )
                }
            }
        }
    }
}

@Composable
fun NothingPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(NothingRadius.Md),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = com.nothing.vpn.ui.theme.NothingInvertedSurface,
            contentColor = com.nothing.vpn.ui.theme.NothingOnInvertedSurface,
            disabledContainerColor = com.nothing.vpn.ui.theme.NothingInvertedSurface.copy(alpha = 0.3f),
            disabledContentColor = com.nothing.vpn.ui.theme.NothingOnInvertedSurface
        ),
        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = NothingSpace.Lg, vertical = NothingSpace.Sm),
        content = content
    )
}

@Composable
fun nothingFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NothingInk,
    unfocusedBorderColor = com.nothing.vpn.ui.theme.NothingLine2,
    errorBorderColor = com.nothing.vpn.ui.theme.NothingError,
    cursorColor = com.nothing.vpn.ui.theme.NothingDisplayInk,
    errorCursorColor = com.nothing.vpn.ui.theme.NothingError,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    errorContainerColor = Color.Transparent,
    focusedTextColor = NothingInk,
    unfocusedTextColor = NothingInk,
    errorTextColor = NothingInk,
    focusedPlaceholderColor = com.nothing.vpn.ui.theme.NothingInkMuted,
    unfocusedPlaceholderColor = com.nothing.vpn.ui.theme.NothingInkMuted,
    focusedLabelColor = com.nothing.vpn.ui.theme.NothingInkSecondary,
    unfocusedLabelColor = com.nothing.vpn.ui.theme.NothingInkSecondary,
    errorLabelColor = com.nothing.vpn.ui.theme.NothingError,
    errorSupportingTextColor = com.nothing.vpn.ui.theme.NothingError
)

@Composable
fun NothingSegmentedBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    segments: Int = 20,
    overLimit: Boolean = false,
    cellHeight: Dp = 11.dp
) {
    val lit = if (overLimit) com.nothing.vpn.ui.theme.NothingRed else com.nothing.vpn.ui.theme.NothingDisplayInk
    val empty = com.nothing.vpn.ui.theme.NothingBorder
    val filled = (fraction.coerceIn(0f, 1f) * segments).let { kotlin.math.ceil(it.toDouble()).toInt() }
    Canvas(modifier = modifier.fillMaxWidth().height(cellHeight)) {
        val gap = 2.dp.toPx()
        val cellW = (size.width - gap * (segments - 1)) / segments
        for (i in 0 until segments) {
            drawRect(
                color = if (i < filled) lit else empty,
                topLeft = Offset(i * (cellW + gap), 0f),
                size = androidx.compose.ui.geometry.Size(cellW, size.height)
            )
        }
    }
}

fun Modifier.nothingDashedBorder(color: Color, radius: Dp = NothingRadius.Lg): Modifier = this.then(
    Modifier.drawBehind {
        drawRoundRect(
            color = color,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)
            )
        )
    }
)

enum class NothingAlertKind { Info, Success, Warning, Error }

@Composable
fun NothingAlert(
    kind: NothingAlertKind,
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val tone = when (kind) {
        NothingAlertKind.Info -> com.nothing.vpn.ui.theme.NothingDisplayInk
        NothingAlertKind.Success -> com.nothing.vpn.ui.theme.NothingSuccess
        NothingAlertKind.Warning -> com.nothing.vpn.ui.theme.NothingWarning
        NothingAlertKind.Error -> com.nothing.vpn.ui.theme.NothingError
    }
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(NothingRadius.Sm)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tone.copy(alpha = 0.09f))
            .drawBehind { drawRect(tone, size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height)) }
            .padding(start = NothingSpace.Lg, end = NothingSpace.Md, top = NothingSpace.Md, bottom = NothingSpace.Md)
    ) {
        Box(Modifier.padding(top = 5.dp).size(NothingSizes.Dot).clip(CircleShape).background(tone))
        Spacer(Modifier.width(NothingSpace.Md))
        Column(Modifier.weight(1f)) {
            if (title != null) {
                Text(title, style = NothingText.BodyBold, color = com.nothing.vpn.ui.theme.NothingDisplayInk)
            }
            Text(text, style = NothingText.Small, color = com.nothing.vpn.ui.theme.NothingInkSecondary)
        }
    }
}

enum class NothingStateDot { Idle, Running, NeedsInput, Live, Done }

@Composable
fun NothingStateDotView(state: NothingStateDot, modifier: Modifier = Modifier, size: Dp = 12.dp) {
    var on by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    val blinking = state == NothingStateDot.Running || state == NothingStateDot.Live
    androidx.compose.runtime.LaunchedEffect(blinking) {
        on = true
        while (blinking) {
            kotlinx.coroutines.delay(750)
            on = !on
        }
    }
    val color = when (state) {
        NothingStateDot.Idle, NothingStateDot.Done -> com.nothing.vpn.ui.theme.NothingInkMuted
        NothingStateDot.Running -> com.nothing.vpn.ui.theme.NothingDisplayInk
        NothingStateDot.NeedsInput, NothingStateDot.Live -> com.nothing.vpn.ui.theme.NothingRed
    }
    Box(
        modifier = modifier
            .size(size)
            .alpha(if (blinking && !on) 0.3f else 1f)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun NothingPill(text: String, modifier: Modifier = Modifier, signal: Boolean = false, active: Boolean = false) {
    val bg = when {
        signal -> com.nothing.vpn.ui.theme.NothingRed
        active -> com.nothing.vpn.ui.theme.NothingInvertedSurface
        else -> Color.Transparent
    }
    val fg = when {
        signal -> com.nothing.vpn.ui.theme.NothingAccentInk
        active -> com.nothing.vpn.ui.theme.NothingOnInvertedSurface
        else -> com.nothing.vpn.ui.theme.NothingInkMuted
    }
    Text(
        text = text.uppercase(),
        style = NothingText.Label,
        color = fg,
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .then(if (bg == Color.Transparent) Modifier.border(NothingStroke.Hairline, com.nothing.vpn.ui.theme.NothingLine2, CircleShape) else Modifier)
            .padding(horizontal = NothingSpace.Sm, vertical = 2.dp)
    )
}

@Composable
fun NothingDotColon(color: Color, modifier: Modifier = Modifier, dot: Dp = 3.dp) {
    Column(
        modifier = modifier.padding(horizontal = NothingSpace.Xs),
        verticalArrangement = Arrangement.spacedBy(dot * 1.6f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(dot).clip(CircleShape).background(color))
        Box(Modifier.size(dot).clip(CircleShape).background(color))
    }
}

@Composable
fun NothingClock(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = NothingText.NumeralSm,
    color: Color = com.nothing.vpn.ui.theme.NothingDisplayInk
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        text.split(":").forEachIndexed { i, part ->
            if (i > 0) NothingDotColon(color = com.nothing.vpn.ui.theme.NothingInkSecondary)
            Text(part, style = style, color = color, maxLines = 1)
        }
    }
}

@Composable
fun NothingStatusBanner(message: String, modifier: Modifier = Modifier) {
    val lower = message.lowercase()
    val isError = listOf(
        "fail", "denied", "error", "couldn", "invalid", "unable", "cannot", "can't",
        "reachable", "no internet", "revoked", "lost"
    ).any { it in lower }
    val dot = if (isError) com.nothing.vpn.ui.theme.NothingError else com.nothing.vpn.ui.theme.NothingOnInvertedSurface
    Row(
        modifier = modifier
            .padding(horizontal = NothingSpace.Lg)
            .clip(CircleShape)
            .background(com.nothing.vpn.ui.theme.NothingInvertedSurface)
            .padding(horizontal = NothingSpace.Md, vertical = NothingSpace.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(NothingSpace.Sm))
        Text(
            message,
            style = NothingText.Small,
            color = com.nothing.vpn.ui.theme.NothingOnInvertedSurface,
            maxLines = 2
        )
    }
}

@Composable
fun NothingSegmentedSpinner(
    modifier: Modifier = Modifier,
    size: Dp = NothingSizes.IconLg,
    color: Color = com.nothing.vpn.ui.theme.NothingDisplayInk,
    track: Color = com.nothing.vpn.ui.theme.NothingBorder
) {
    val t = rememberInfiniteTransition(label = "spinner")
    val phase by t.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            androidx.compose.animation.core.tween(1200, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "spinner_phase"
    )
    Canvas(modifier = modifier.size(size)) {
        val n = 12
        val head = phase.toInt() % n
        val ringR = this.size.minDimension / 2f
        val dotR = ringR * 0.14f
        val orbit = ringR - dotR
        for (i in 0 until n) {
            val behind = (head - i + n) % n
            val lit = behind < 4
            val ang = Math.toRadians(i * 360.0 / n - 90.0)
            drawCircle(
                color = if (lit) color.copy(alpha = 1f - behind * 0.22f) else track,
                radius = dotR,
                center = Offset(
                    center.x + (orbit * kotlin.math.cos(ang)).toFloat(),
                    center.y + (orbit * kotlin.math.sin(ang)).toFloat()
                )
            )
        }
    }
}
