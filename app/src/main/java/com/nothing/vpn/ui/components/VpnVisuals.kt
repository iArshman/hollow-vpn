package com.nothing.vpn.ui.components

import androidx.compose.foundation.layout.Spacer
import com.nothing.vpn.ui.components.NothingStateDotView
import com.nothing.vpn.ui.components.NothingStateDot
import com.nothing.vpn.ui.theme.NothingType
import com.nothing.vpn.ui.theme.NothingSizes
import com.nothing.vpn.ui.theme.NothingTracking
import com.nothing.vpn.ui.theme.NothingLineHeight
import com.nothing.vpn.ui.theme.NothingDesignMotion
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingSpace
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.onClick
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import com.nothing.vpn.ui.theme.DotoDisplayFamily
import com.nothing.vpn.ui.theme.NothingSansFamily
import com.nothing.vpn.ui.theme.NothingCreamDivider
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingRed
import com.nothing.vpn.ui.theme.NothingPillNavFill
import com.nothing.vpn.ui.theme.NothingSwitchOffBorder
import com.nothing.vpn.ui.theme.NothingSwitchOffThumb
import com.nothing.vpn.ui.theme.NothingSwitchOffTrack
import com.nothing.vpn.ui.theme.NothingTopBtnBorder
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class NothingBottomTab {
    CONNECT,
    SERVERS,
    SETTINGS
}

@Composable
fun NothingBrandShieldLogo(
    size: Dp = 120.dp,
    cornerRadius: Dp = 8.dp,
    backgroundColor: Color = com.nothing.vpn.ui.theme.NothingInvertedSurface,
    strokeColor: Color = com.nothing.vpn.ui.theme.NothingOnInvertedSurface,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = this.size.minDimension / 108f
            val shieldPath = Path().apply {
                moveTo(54f * scale, 28f * scale)
                lineTo(75f * scale, 37f * scale)
                lineTo(75f * scale, 54f * scale)
                cubicTo(
                    75f * scale, 68f * scale,
                    66f * scale, 77f * scale,
                    54f * scale, 81f * scale
                )
                cubicTo(
                    42f * scale, 77f * scale,
                    33f * scale, 68f * scale,
                    33f * scale, 54f * scale
                )
                lineTo(33f * scale, 37f * scale)
                close()
            }
            drawPath(
                path = shieldPath,
                color = strokeColor,
                style = Stroke(
                    width = 7f * scale,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
            drawCircle(
                color = strokeColor,
                radius = 7f * scale,
                center = Offset(54f * scale, 56f * scale)
            )
        }
    }
}

@Composable
fun NothingStatusBrandRow(
    dotState: NothingStateDot,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    NothingStateDotView(dotState, size = NothingSizes.Dot)
    Spacer(Modifier.width(NothingSpace.Md))
    Text(
        text = androidx.compose.ui.text.buildAnnotatedString {
            append("NOTHING ")
            withStyle(androidx.compose.ui.text.SpanStyle(color = com.nothing.vpn.ui.theme.NothingRed)) { append("VPN") }
        },
        fontFamily = DotoDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = NothingType.Heading,
        lineHeight = NothingLineHeight.Heading,
        letterSpacing = NothingTracking.Heading,
        maxLines = 1,
        color = textColor
    )
    }
}

@Composable
fun NothingTopSquareButton(
    containerColor: Color,
    contentColor: Color,
    borderColor: Color? = NothingTopBtnBorder,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(Color) -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val animContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "top_btn_container"
    )
    val animBorder by animateColorAsState(
        targetValue = borderColor ?: NothingTopBtnBorder,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "top_btn_border"
    )
    val animContent by animateColorAsState(
        targetValue = contentColor,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "top_btn_content"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(with(com.nothing.vpn.ui.theme.NothingMotion) { Modifier })
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        val isPressed by interactionSource.collectIsPressedAsState()
        val btnAlpha by animateFloatAsState(
            targetValue = if (isPressed) 0.6f else 1f,
            animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
            label = "top_btn_alpha"
        )
        Surface(
            modifier = Modifier
                .size(NothingSizes.Chip)
                .graphicsLayer { alpha = btnAlpha },
            shape = CircleShape,
            color = animContainer,
            border = BorderStroke(NothingStroke.Hairline, animBorder)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                content(animContent)
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun NothingBottomNavigationBar(
    selectedTab: NothingBottomTab,
    backgroundColor: Color,
    borderColor: Color,
    activeIndicatorColor: Color,
    activeContentColor: Color,
    inactiveContentColor: Color,
    onSelectConnect: () -> Unit,
    onSelectServers: () -> Unit,
    onSelectSettings: () -> Unit,
    modifier: Modifier = Modifier,
    showBackdrop: Boolean = true
) {
    val animBg by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = tween(NothingDesignMotion.Standard, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "nav_bar_bg"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(if (showBackdrop) animBg else Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = NothingSpace.Gutter, vertical = NothingSpace.Sm),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(NavBarHeight),
            shape = com.nothing.vpn.ui.theme.NothingBar.Shape,
            color = com.nothing.vpn.ui.theme.NothingBar.Fill,
            border = BorderStroke(NothingStroke.Hairline, com.nothing.vpn.ui.theme.NothingBar.Border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(NavBarInset),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NothingBottomNavItem(
                    label = "Home",
                    selected = selectedTab == NothingBottomTab.CONNECT,
                    onClick = onSelectConnect,
                    modifier = Modifier.testTag("nav_tab_connect")
                ) { tint -> NothingLineIcon("home", color = tint) }
                NothingBottomNavItem(
                    label = "Servers",
                    selected = selectedTab == NothingBottomTab.SERVERS,
                    onClick = onSelectServers,
                    modifier = Modifier.testTag("nav_tab_servers")
                ) { tint -> NothingLineIcon("grid", color = tint) }
                NothingBottomNavItem(
                    label = "Settings",
                    selected = selectedTab == NothingBottomTab.SETTINGS,
                    onClick = onSelectSettings,
                    modifier = Modifier.testTag("nav_tab_settings")
                ) { tint -> NothingLineIcon("gear", color = tint) }
            }
        }
    }
}

private val NavBarHeight = 72.dp
private val NavBarInset = 4.dp

@Composable
private fun RowScope.NothingBottomNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase
    val tint by animateColorAsState(
        targetValue = if (selected) com.nothing.vpn.ui.theme.NothingDisplayInk else com.nothing.vpn.ui.theme.NothingInk,
        animationSpec = tween(NothingDesignMotion.Fast, easing = easing),
        label = "nav_item_tint"
    )
    val pillBg by animateColorAsState(
        targetValue = if (selected) com.nothing.vpn.ui.theme.LocalNothingPalette.current.surfaceElevated else Color.Transparent,
        animationSpec = tween(NothingDesignMotion.Fast, easing = easing),
        label = "nav_item_pill"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.6f else 1f,
        animationSpec = tween(NothingDesignMotion.Fast, easing = easing),
        label = "nav_press_alpha"
    )
    Box(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .graphicsLayer { alpha = pressAlpha }
            .clip(com.nothing.vpn.ui.theme.NothingBar.Shape)
            .background(pillBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            icon(tint)
            Text(
                text = label,
                color = tint,
                fontFamily = com.nothing.vpn.ui.theme.NothingSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1
            )
        }
    }
}

private const val SlideHintCycleMs = 1500
private const val SlideHintDim = 0.22f
private const val SlideHintRange = 0.6f
private const val SlideCommitThreshold = 0.85f

@Composable
fun NothingSlideActionPill(
    label: String,
    trackColor: Color,
    thumbColor: Color,
    arrowColor: Color,
    labelColor: Color,
    onSlideComplete: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = NothingCreamDivider,
    reverse: Boolean = false,
    chevronColor: Color = Color.White,
    contentLabel: String = label,
    enabled: Boolean = true
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentOnComplete by rememberUpdatedState(onSlideComplete)

    val trackPadding = NothingSpace.Xs
    val trackHeight = com.nothing.vpn.ui.theme.NothingBar.Height
    val thumbHeight = trackHeight - trackPadding * 2
    val thumbWidth = thumbHeight * 1.36f
    val dir = if (reverse) -1f else 1f
    val shape = com.nothing.vpn.ui.theme.NothingBar.Shape
    val ease = com.nothing.vpn.ui.theme.NothingMotion.FluidEase

    val dim by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.4f,
        animationSpec = tween(NothingDesignMotion.Fast, easing = ease),
        label = "slide_dim"
    )

    val hintMotion = rememberInfiniteTransition(label = "slide_hint")
    val phase by hintMotion.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SlideHintCycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slide_hint_phase"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .alpha(dim)
            .clip(shape)
            .background(trackColor)
            .border(NothingStroke.Hairline, borderColor, shape)
            .semantics(mergeDescendants = true) {
                contentDescription = contentLabel
                role = Role.Button
                if (enabled) {
                    onClick(label = contentLabel) { currentOnComplete(); true }
                }
            }
    ) {
        val maxOffsetPx = with(density) {
            (maxWidth - thumbWidth - trackPadding * 2).toPx().coerceAtLeast(1f)
        }
        val offsetX = remember(label, reverse) { Animatable(0f) }
        val progress = (offsetX.value / maxOffsetPx).coerceIn(0f, 1f)
        val startAlign = if (reverse) Alignment.CenterEnd else Alignment.CenterStart
        val endAlign = if (reverse) Alignment.CenterStart else Alignment.CenterEnd

        Canvas(
            modifier = Modifier
                .align(endAlign)
                .padding(horizontal = NothingSpace.Xl)
                .size(width = 30.dp, height = 14.dp)
                .alpha((1f - progress * 1.6f).coerceIn(0f, 1f))
        ) {
            val chevW = 7.dp.toPx()
            val gap = (size.width - chevW * 3f) / 2f
            val stroke = 1.6.dp.toPx()
            for (i in 0..2) {
                val order = if (reverse) 2 - i else i
                val a = ((phase - order) % 3f + 3f) % 3f
                val alpha = SlideHintDim + SlideHintRange * (1f - a / 3f)
                val x = i * (chevW + gap)
                val path = Path().apply {
                    if (!reverse) {
                        moveTo(x, 0f)
                        lineTo(x + chevW, size.height / 2f)
                        lineTo(x, size.height)
                    } else {
                        moveTo(x + chevW, 0f)
                        lineTo(x, size.height / 2f)
                        lineTo(x + chevW, size.height)
                    }
                }
                drawPath(
                    path = path,
                    color = chevronColor.copy(alpha = alpha),
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        Text(
            text = label.uppercase(),
            fontFamily = com.nothing.vpn.ui.theme.NothingMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = NothingType.Small,
            lineHeight = NothingLineHeight.Small,
            letterSpacing = 0.05.em,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = thumbWidth + trackPadding * 2)
                .alpha((1f - progress * 1.4f).coerceIn(0f, 1f))
        )

        Box(
            modifier = Modifier
                .align(startAlign)
                .padding(horizontal = trackPadding)
                .offset { IntOffset((dir * offsetX.value).roundToInt(), 0) }
                .size(width = thumbWidth, height = thumbHeight)
                .clip(shape)
                .background(thumbColor)
                .pointerInput(maxOffsetPx, label, reverse, enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value >= maxOffsetPx * SlideCommitThreshold) {
                                    offsetX.animateTo(maxOffsetPx, tween(NothingDesignMotion.Quick, easing = ease))
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    currentOnComplete()
                                    delay(400)
                                    offsetX.snapTo(0f)
                                } else {
                                    offsetX.animateTo(0f, tween(NothingDesignMotion.Fast, easing = ease))
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, tween(NothingDesignMotion.Fast, easing = ease)) }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount * dir).coerceIn(0f, maxOffsetPx))
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {

            Canvas(modifier = Modifier.size(width = 22.dp, height = 16.dp)) {
                val r = 1.4.dp.toPx()
                for (row in 0..1) for (col in 0..2) {
                    drawCircle(
                        color = arrowColor,
                        radius = r,
                        center = Offset(
                            x = size.width * (0.17f + col * 0.33f),
                            y = size.height * (0.3f + row * 0.4f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun NothingSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val trackColor by animateColorAsState(
        targetValue = if (checked) com.nothing.vpn.ui.theme.NothingRed else NothingSwitchOffTrack,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "nothing_switch_track"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) com.nothing.vpn.ui.theme.NothingRed else NothingSwitchOffBorder,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "nothing_switch_border"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) com.nothing.vpn.ui.theme.NothingAccentInk else NothingSwitchOffThumb,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "nothing_switch_thumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) (NothingSizes.SwitchWidth - 6.dp - NothingSizes.SwitchThumb) else 0.dp,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "nothing_switch_offset"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.6f else 1f,
        animationSpec = tween(NothingDesignMotion.Fast, easing = com.nothing.vpn.ui.theme.NothingMotion.FluidEase),
        label = "nothing_switch_alpha"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer { alpha = pressAlpha }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(NothingSizes.SwitchWidth)
                .height(NothingSizes.SwitchHeight)
                .clip(CircleShape)
                .background(trackColor)
                .border(NothingStroke.Hairline, borderColor, CircleShape)
                .padding(horizontal = 3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(NothingSizes.SwitchThumb)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

private fun DrawScope.hStripes(vararg colors: Long) {
    val sh = size.height / colors.size
    colors.forEachIndexed { i, c -> drawRect(Color(c), Offset(0f, i * sh), Size(size.width, sh + 0.5f)) }
}

private fun DrawScope.vStripes(vararg colors: Long) {
    val sw = size.width / colors.size
    colors.forEachIndexed { i, c -> drawRect(Color(c), Offset(i * sw, 0f), Size(sw + 0.5f, size.height)) }
}

private fun DrawScope.nordicCross(bg: Long, cross: Long, inner: Long? = null) {
    val w = size.width
    val h = size.height
    drawRect(Color(bg), size = size)
    if (inner != null) {
        drawRect(Color(cross), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
        drawRect(Color(cross), Offset(w * 0.28f, 0f), Size(w * 0.24f, h))
        drawRect(Color(inner), Offset(0f, h * 0.44f), Size(w, h * 0.12f))
        drawRect(Color(inner), Offset(w * 0.34f, 0f), Size(w * 0.12f, h))
    } else {
        drawRect(Color(cross), Offset(0f, h * 0.40f), Size(w, h * 0.20f))
        drawRect(Color(cross), Offset(w * 0.30f, 0f), Size(w * 0.20f, h))
    }
}

val NothingFlagShape = RoundedCornerShape(5.dp)

@Composable
fun CountryFlag(
    countryCode: String?,
    modifier: Modifier = Modifier,
    width: Dp = 38.dp,
    height: Dp = 26.dp
) {
    val res = countryCode?.trim()?.uppercase()?.let { FLAG_RES[it] }
    if (res != null) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(res),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = modifier
                .size(width, height)
                .clip(NothingFlagShape)
        )
    } else {
        CanvasCountryFlag(countryCode = countryCode, modifier = modifier, width = width, height = height)
    }
}

@Composable
fun FastestFlag(
    modifier: Modifier = Modifier,
    width: Dp = 38.dp,
    height: Dp = 26.dp
) {
    val res = if (com.nothing.vpn.ui.theme.LocalNothingIsDark.current) {
        com.nothing.vpn.R.drawable.flag_fastest_dark
    } else {
        com.nothing.vpn.R.drawable.flag_fastest
    }
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(res),
        contentDescription = null,
        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
        modifier = modifier
            .size(width, height)
            .clip(NothingFlagShape)
    )
}

@Composable
private fun CanvasCountryFlag(
    countryCode: String?,
    modifier: Modifier = Modifier,
    width: Dp = 24.dp,
    height: Dp = 16.dp
) {
    val scheme = MaterialTheme.colorScheme
    val code = countryCode?.trim()?.uppercase().orEmpty()
    Canvas(
        modifier = modifier
            .size(width, height)
            .clip(NothingFlagShape)
    ) {
        val w = size.width
        val h = size.height
        when (code) {
            "DE" -> hStripes(0xFF1A1A1A, 0xFFD92B2B, 0xFFF4C430)
            "NL" -> hStripes(0xFFAE1C28, 0xFFFFFFFF, 0xFF21468B)
            "RU" -> hStripes(0xFFFFFFFF, 0xFF0039A6, 0xFFD52B1E)
            "AT" -> hStripes(0xFFED2939, 0xFFFFFFFF, 0xFFED2939)
            "HU" -> hStripes(0xFFCE2939, 0xFFFFFFFF, 0xFF477050)
            "BG" -> hStripes(0xFFFFFFFF, 0xFF00966E, 0xFFD62612)
            "LT" -> hStripes(0xFFFDB913, 0xFF006A44, 0xFFC1272D)
            "EE" -> hStripes(0xFF0072CE, 0xFF000000, 0xFFFFFFFF)
            "LV" -> hStripes(0xFF9E3039, 0xFFFFFFFF, 0xFF9E3039)
            "LU" -> hStripes(0xFFED2939, 0xFFFFFFFF, 0xFF00A1DE)
            "YE" -> hStripes(0xFFCE1126, 0xFFFFFFFF, 0xFF000000)
            "IQ", "EG", "SY" -> hStripes(0xFFCE1126, 0xFFFFFFFF, 0xFF000000)
            "SL" -> hStripes(0xFF1EB53A, 0xFFFFFFFF, 0xFF0072C6)
            "PL", "ID", "MC" -> hStripes(if (code == "PL") 0xFFFFFFFF else 0xFFCE1126, if (code == "PL") 0xFFDC143C else 0xFFFFFFFF)
            "UA" -> hStripes(0xFF0057B7, 0xFFFFD700)
            "FR" -> vStripes(0xFF0055A4, 0xFFFFFFFF, 0xFFEF4135)
            "IT" -> vStripes(0xFF009246, 0xFFFFFFFF, 0xFFCE2B37)
            "IE" -> vStripes(0xFF169B62, 0xFFFFFFFF, 0xFFFF883E)
            "BE" -> vStripes(0xFF000000, 0xFFFAE042, 0xFFED2939)
            "RO" -> vStripes(0xFF002B7F, 0xFFFCD116, 0xFFCE1126)
            "MD" -> vStripes(0xFF0046AE, 0xFFFFD200, 0xFFCC092F)
            "NG" -> vStripes(0xFF008751, 0xFFFFFFFF, 0xFF008751)
            "ES" -> {
                drawRect(Color(0xFFAA151B), size = size)
                drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(w, h * 0.5f))
            }
            "SG" -> {
                hStripes(0xFFED2939, 0xFFFFFFFF)
                drawCircle(Color.White, w * 0.17f, Offset(w * 0.24f, h * 0.26f))
                drawCircle(Color(0xFFED2939), w * 0.14f, Offset(w * 0.28f, h * 0.26f))
            }
            "US" -> {
                val n = 13
                val sh = h / n
                for (i in 0 until n) {
                    drawRect(
                        if (i % 2 == 0) Color(0xFFB22234) else Color.White,
                        Offset(0f, i * sh), Size(w, sh + 0.5f)
                    )
                }
                drawRect(Color(0xFF3C3B6E), size = Size(w * 0.42f, sh * 7))
            }
            "GB", "UK" -> {
                drawRect(Color(0xFF012169), size = size)
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.24f)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.24f)
                drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.10f)
                drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.10f)
                drawRect(Color.White, Offset(0f, h * 0.33f), Size(w, h * 0.34f))
                drawRect(Color.White, Offset(w * 0.4f, 0f), Size(w * 0.2f, h))
                drawRect(Color(0xFFC8102E), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                drawRect(Color(0xFFC8102E), Offset(w * 0.44f, 0f), Size(w * 0.12f, h))
            }
            "CA" -> {
                drawRect(Color(0xFFD52B1E), size = size)
                drawRect(Color.White, Offset(w * 0.25f, 0f), Size(w * 0.5f, h))
                drawCircle(Color(0xFFD52B1E), w * 0.11f, Offset(w * 0.5f, h * 0.5f))
            }
            "JP" -> {
                drawRect(Color.White, size = size)
                drawCircle(Color(0xFFBC002D), h * 0.3f, Offset(w / 2f, h / 2f))
            }
            "KR" -> {
                drawRect(Color.White, size = size)
                drawArc(Color(0xFFCD2E3A), 180f, 180f, true, Offset(w * 0.34f, h * 0.24f), Size(w * 0.32f, h * 0.52f))
                drawArc(Color(0xFF0047A0), 0f, 180f, true, Offset(w * 0.34f, h * 0.24f), Size(w * 0.32f, h * 0.52f))
            }
            "IN" -> {
                hStripes(0xFFFF9933, 0xFFFFFFFF, 0xFF138808)
                drawCircle(Color(0xFF000080), h * 0.12f, Offset(w / 2f, h / 2f), style = Stroke(width = 1.2f))
            }
            "CN" -> {
                drawRect(Color(0xFFDE2910), size = size)
                drawCircle(Color(0xFFFFDE00), h * 0.17f, Offset(w * 0.22f, h * 0.30f))
                drawCircle(Color(0xFFFFDE00), h * 0.045f, Offset(w * 0.42f, h * 0.14f))
                drawCircle(Color(0xFFFFDE00), h * 0.045f, Offset(w * 0.48f, h * 0.30f))
                drawCircle(Color(0xFFFFDE00), h * 0.045f, Offset(w * 0.42f, h * 0.46f))
            }
            "TR" -> {
                drawRect(Color(0xFFE30A17), size = size)
                drawCircle(Color.White, h * 0.26f, Offset(w * 0.40f, h * 0.5f))
                drawCircle(Color(0xFFE30A17), h * 0.21f, Offset(w * 0.45f, h * 0.5f))
                drawCircle(Color.White, h * 0.08f, Offset(w * 0.58f, h * 0.5f))
            }
            "HK" -> {
                drawRect(Color(0xFFDE2910), size = size)
                drawCircle(Color.White, h * 0.22f, Offset(w / 2f, h / 2f))
            }
            "TW" -> {
                drawRect(Color(0xFFFE0000), size = size)
                drawRect(Color(0xFF000095), size = Size(w * 0.5f, h * 0.5f))
                drawCircle(Color.White, h * 0.14f, Offset(w * 0.25f, h * 0.25f))
            }
            "BR" -> {
                drawRect(Color(0xFF009C3B), size = size)
                val d = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f); lineTo(w * 0.92f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.9f); lineTo(w * 0.08f, h * 0.5f); close()
                }
                drawPath(d, Color(0xFFFFDF00))
                drawCircle(Color(0xFF002776), h * 0.22f, Offset(w / 2f, h / 2f))
            }
            "CH" -> {
                drawRect(Color(0xFFDA291C), size = size)
                drawRect(Color.White, Offset(w * 0.44f, h * 0.2f), Size(w * 0.12f, h * 0.6f))
                drawRect(Color.White, Offset(w * 0.3f, h * 0.44f), Size(w * 0.4f, h * 0.12f))
            }
            "SE" -> nordicCross(0xFF006AA7, 0xFFFECC02)
            "FI" -> nordicCross(0xFFFFFFFF, 0xFF003580)
            "DK" -> nordicCross(0xFFC8102E, 0xFFFFFFFF)
            "NO" -> nordicCross(0xFFBA0C2F, 0xFFFFFFFF, 0xFF00205B)
            "IS" -> nordicCross(0xFF02529C, 0xFFFFFFFF, 0xFFDC1E35)
            "CZ" -> {
                hStripes(0xFFFFFFFF, 0xFFD7141A)
                val t = Path().apply { moveTo(0f, 0f); lineTo(w * 0.5f, h / 2f); lineTo(0f, h); close() }
                drawPath(t, Color(0xFF11457E))
            }
            "SK" -> {
                hStripes(0xFFFFFFFF, 0xFF0B4EA2, 0xFFEE1C25)
            }
            "RS" -> hStripes(0xFFC6363C, 0xFF0C4076, 0xFFFFFFFF)
            "HR" -> hStripes(0xFFFF0000, 0xFFFFFFFF, 0xFF171796)
            "SI" -> hStripes(0xFFFFFFFF, 0xFF005DA4, 0xFFED1C24)
            "GR" -> {
                for (i in 0 until 9) {
                    drawRect(
                        if (i % 2 == 0) Color(0xFF0D5EAF) else Color.White,
                        Offset(0f, i * h / 9f), Size(w, h / 9f + 0.5f)
                    )
                }
                drawRect(Color(0xFF0D5EAF), size = Size(w * 0.38f, h * 5f / 9f))
                drawRect(Color.White, Offset(w * 0.16f, 0f), Size(w * 0.06f, h * 5f / 9f))
                drawRect(Color.White, Offset(0f, h * 0.22f), Size(w * 0.38f, h * 0.11f))
            }
            "AU", "NZ" -> {
                drawRect(Color(0xFF00247D), size = size)
                drawRect(Color.White, Offset(0f, h * 0.14f), Size(w * 0.5f, h * 0.12f))
                drawRect(Color.White, Offset(w * 0.19f, 0f), Size(w * 0.12f, h * 0.4f))
                drawRect(Color(0xFFCC142B), Offset(0f, h * 0.17f), Size(w * 0.5f, h * 0.06f))
                drawRect(Color(0xFFCC142B), Offset(w * 0.22f, 0f), Size(w * 0.06f, h * 0.4f))
                drawCircle(Color.White, h * 0.05f, Offset(w * 0.75f, h * 0.30f))
                drawCircle(Color.White, h * 0.05f, Offset(w * 0.68f, h * 0.55f))
                drawCircle(Color.White, h * 0.05f, Offset(w * 0.82f, h * 0.60f))
                drawCircle(Color.White, h * 0.05f, Offset(w * 0.75f, h * 0.82f))
            }
            "MX" -> {
                vStripes(0xFF006847, 0xFFFFFFFF, 0xFFCE1126)
                drawCircle(Color(0xFF8C6B3F), h * 0.12f, Offset(w / 2f, h / 2f))
            }
            "AR" -> {
                hStripes(0xFF74ACDF, 0xFFFFFFFF, 0xFF74ACDF)
                drawCircle(Color(0xFFF6B40E), h * 0.09f, Offset(w / 2f, h / 2f))
            }
            "CL" -> {
                hStripes(0xFFFFFFFF, 0xFFD52B1E)
                drawRect(Color(0xFF0039A6), size = Size(w * 0.33f, h * 0.5f))
            }
            "CO" -> {
                drawRect(Color(0xFFFCD116), Offset(0f, 0f), Size(w, h * 0.5f))
                drawRect(Color(0xFF003893), Offset(0f, h * 0.5f), Size(w, h * 0.25f))
                drawRect(Color(0xFFCE1126), Offset(0f, h * 0.75f), Size(w, h * 0.25f))
            }
            "PT" -> {
                drawRect(Color(0xFF006600), Offset(0f, 0f), Size(w * 0.4f, h))
                drawRect(Color(0xFFFF0000), Offset(w * 0.4f, 0f), Size(w * 0.6f, h))
                drawCircle(Color(0xFFFFE000), h * 0.2f, Offset(w * 0.4f, h / 2f))
            }
            "IL" -> {
                drawRect(Color.White, size = size)
                drawRect(Color(0xFF0038B8), Offset(0f, h * 0.1f), Size(w, h * 0.12f))
                drawRect(Color(0xFF0038B8), Offset(0f, h * 0.78f), Size(w, h * 0.12f))
                drawCircle(Color(0xFF0038B8), h * 0.18f, Offset(w / 2f, h / 2f), style = Stroke(width = 1.4f))
            }
            "AE" -> {
                drawRect(Color(0xFF00732F), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF000000), Offset(0f, 2f * h / 3f), Size(w, h / 3f + 0.5f))
                drawRect(Color(0xFFFF0000), size = Size(w * 0.25f, h))
            }
            "SA" -> {
                drawRect(Color(0xFF006C35), size = size)
                drawRect(Color.White, Offset(w * 0.2f, h * 0.62f), Size(w * 0.6f, h * 0.06f))
            }
            "ZA" -> {
                drawRect(Color(0xFFDE3831), Offset(0f, 0f), Size(w, h / 2f))
                drawRect(Color(0xFF002395), Offset(0f, h / 2f), Size(w, h / 2f))
                val t = Path().apply { moveTo(0f, 0f); lineTo(w * 0.45f, h / 2f); lineTo(0f, h); close() }
                drawPath(t, Color(0xFF007A4D))
            }
            "TH" -> {
                hStripes(0xFFA51931, 0xFFF4F5F8, 0xFF2D2A4A, 0xFFF4F5F8, 0xFFA51931)
            }
            "VN" -> {
                drawRect(Color(0xFFDA251D), size = size)
                drawCircle(Color(0xFFFFFF00), h * 0.2f, Offset(w / 2f, h / 2f))
            }
            "MY" -> {
                for (i in 0 until 7) {
                    drawRect(
                        if (i % 2 == 0) Color(0xFFCC0001) else Color.White,
                        Offset(0f, i * h / 7f), Size(w, h / 7f + 0.5f)
                    )
                }
                drawRect(Color(0xFF010066), size = Size(w * 0.5f, h * 4f / 7f))
            }
            "PH" -> {
                drawRect(Color(0xFF0038A8), Offset(0f, 0f), Size(w, h / 2f))
                drawRect(Color(0xFFCE1126), Offset(0f, h / 2f), Size(w, h / 2f))
                val t = Path().apply { moveTo(0f, 0f); lineTo(w * 0.5f, h / 2f); lineTo(0f, h); close() }
                drawPath(t, Color.White)
            }
            "PK" -> {
                drawRect(Color(0xFF01411C), size = size)
                drawRect(Color.White, size = Size(w * 0.25f, h))
            }
            "KZ" -> {
                drawRect(Color(0xFF00AFCA), size = size)
                drawCircle(Color(0xFFFEC50C), h * 0.2f, Offset(w / 2f, h / 2f))
            }
            "IR" -> hStripes(0xFF239F40, 0xFFFFFFFF, 0xFFDA0000)
            else -> {
                drawRect(scheme.surfaceContainerHigh, size = size)
                val c = scheme.onSurfaceVariant.copy(alpha = 0.55f)
                val st = Stroke(width = 1.2f)
                drawCircle(c, h * 0.32f, Offset(w / 2f, h / 2f), style = st)
                drawLine(c, Offset(w / 2f - h * 0.32f, h / 2f), Offset(w / 2f + h * 0.32f, h / 2f), 1.2f)
                drawOval(c, Offset(w / 2f - h * 0.14f, h / 2f - h * 0.32f), Size(h * 0.28f, h * 0.64f), style = st)
            }
        }
        drawRect(
            color = Color.Black.copy(alpha = 0.18f),
            style = Stroke(width = 1f)
        )
    }
}
