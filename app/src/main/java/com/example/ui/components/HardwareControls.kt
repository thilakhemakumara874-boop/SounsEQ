package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ControlBorder
import com.example.ui.theme.ControlBorderSubtle
import com.example.ui.theme.ControlCap
import com.example.ui.theme.ControlCapHighlight
import com.example.ui.theme.ControlCapShadow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeBright
import com.example.ui.theme.NeonLimeGlow
import com.example.ui.theme.NeonLimeHalo
import com.example.ui.theme.PanelDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TickMarkColor
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Precision vertical hardware fader inspired by Poweramp's iconic console slider:
 * calibration ticks, bottom-up glowing phosphor neon-lime rail, and brushed charcoal pill thumb.
 */
@Composable
fun EqVerticalFader(
    label: String,
    value: Float,
    minValue: Float,
    maxValue: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPreamp: Boolean = false,
    testTag: String = "fader_$label",
    formattedValue: String = formatDb(value)
) {
    val haptic = LocalHapticFeedback.current
    val currentVal by rememberUpdatedState(value)
    val onChange by rememberUpdatedState(onValueChange)
    var wasAtZero by remember { mutableStateOf(abs(value) < 0.2f) }
    val normalized = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)

    val containerModifier = if (isPreamp) {
        modifier
            .clip(RoundedCornerShape(26.dp))
            .background(PanelDark.copy(alpha = 0.85f))
            .padding(horizontal = 4.dp, vertical = 6.dp)
    } else {
        modifier.padding(vertical = 6.dp)
    }

    Column(
        modifier = containerModifier
            .widthIn(min = 30.dp)
            .semantics { contentDescription = "$label equalizer fader, $formattedValue dB" }
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(minValue, maxValue) {
                    detectTapGestures(
                        onDoubleTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onChange(0f)
                        },
                        onTap = { offset ->
                            val usableTop = size.height * 0.08f
                            val usableBottom = size.height * 0.92f
                            val frac = (1f - ((offset.y - usableTop) / (usableBottom - usableTop)))
                                .coerceIn(0f, 1f)
                            val target = minValue + frac * (maxValue - minValue)
                            val snapped = if (abs(target) < 0.45f) 0f else target
                            onChange(snapped)
                        }
                    )
                }
                .pointerInput(minValue, maxValue) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val trackPx = (size.height * 0.84f).coerceAtLeast(1f)
                            val delta = (-dragAmount / trackPx) * (maxValue - minValue)
                            val raw = (currentVal + delta).coerceIn(minValue, maxValue)
                            val snapped = if (abs(raw) < 0.25f) 0f else raw
                            val atZero = snapped == 0f
                            if (atZero && !wasAtZero) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            wasAtZero = atZero
                            onChange(snapped)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val topY = size.height * 0.07f
                val bottomY = size.height * 0.93f
                val trackHeight = bottomY - topY
                val thumbWidth = (size.width * 0.82f).coerceIn(22.dp.toPx(), 34.dp.toPx())
                val thumbHeight = (size.height * 0.26f).coerceIn(30.dp.toPx(), 50.dp.toPx())
                val travelTop = topY + thumbHeight / 2f
                val travelBottom = bottomY - thumbHeight / 2f
                val thumbCenterY = travelBottom - normalized * (travelBottom - travelTop)

                // Recessed inactive vertical guide line
                drawLine(
                    color = ControlBorder.copy(alpha = 0.7f),
                    start = Offset(centerX, topY),
                    end = Offset(centerX, bottomY),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Top and bottom flank calibration tick marks (just like Poweramp reference)
                val tickOffsetX = (thumbWidth * 0.54f).coerceAtMost(size.width * 0.44f)
                val tickLen = 3.2.dp.toPx()
                val tickFractions = listOf(0.06f, 0.20f, 0.80f, 0.94f)
                for (f in tickFractions) {
                    val y = topY + trackHeight * f
                    drawLine(
                        color = TickMarkColor.copy(alpha = 0.65f),
                        start = Offset(centerX - tickOffsetX - tickLen / 2f, y),
                        end = Offset(centerX - tickOffsetX + tickLen / 2f, y),
                        strokeWidth = 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = TickMarkColor.copy(alpha = 0.65f),
                        start = Offset(centerX + tickOffsetX - tickLen / 2f, y),
                        end = Offset(centerX + tickOffsetX + tickLen / 2f, y),
                        strokeWidth = 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Glowing phosphor neon-lime bar from bottom rail up to thumb center
                val railStart = Offset(centerX, thumbCenterY)
                val railEnd = Offset(centerX, bottomY)
                if (enabled) {
                    drawLine(
                        color = NeonLimeHalo,
                        start = railStart,
                        end = railEnd,
                        strokeWidth = 10.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = NeonLimeGlow,
                        start = railStart,
                        end = railEnd,
                        strokeWidth = 5.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = NeonLime,
                        start = railStart,
                        end = railEnd,
                        strokeWidth = 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                } else {
                    drawLine(
                        color = TextMuted.copy(alpha = 0.55f),
                        start = railStart,
                        end = railEnd,
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Brushed matte-charcoal stadium/pill thumb cap
                val thumbTopLeft = Offset(centerX - thumbWidth / 2f, thumbCenterY - thumbHeight / 2f)
                val corner = CornerRadius(thumbWidth / 2f, thumbWidth / 2f)
                drawRoundRect(
                    color = VoidBlack.copy(alpha = 0.8f),
                    topLeft = thumbTopLeft.copy(y = thumbTopLeft.y + 2.dp.toPx()),
                    size = Size(thumbWidth, thumbHeight),
                    cornerRadius = corner
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF393C39), Color(0xFF262826), Color(0xFF1F211F)),
                        startY = thumbTopLeft.y,
                        endY = thumbTopLeft.y + thumbHeight
                    ),
                    topLeft = thumbTopLeft,
                    size = Size(thumbWidth, thumbHeight),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = if (enabled && abs(value) > 0.1f) {
                        NeonLime.copy(alpha = 0.42f)
                    } else {
                        ControlBorder.copy(alpha = 0.85f)
                    },
                    topLeft = thumbTopLeft,
                    size = Size(thumbWidth, thumbHeight),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Crisp bright center horizontal dash inside thumb
                val dashHalf = thumbWidth * 0.24f
                drawLine(
                    color = if (enabled) TextPrimary else TextMuted,
                    start = Offset(centerX - dashHalf, thumbCenterY),
                    end = Offset(centerX + dashHalf, thumbCenterY),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = if (isPreamp) 11.sp else 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = if (enabled) TextPrimary else TextMuted,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
        Text(
            text = formattedValue,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp
            ),
            color = if (enabled && abs(value) > 0.05f) NeonLimeBright else TextSecondary,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Tactile circular hardware rotary knob matching Poweramp's matte-bevel dials.
 * Drag vertically to adjust, double-tap to reset to default value.
 */
@Composable
fun HardwareRotaryKnob(
    label: String,
    value: Float,
    minValue: Float = 0f,
    maxValue: Float = 1f,
    defaultValue: Float = 0f,
    onValueChange: (Float) -> Unit,
    valueFormatter: (Float) -> String,
    modifier: Modifier = Modifier,
    knobSize: Dp = 74.dp,
    enabled: Boolean = true,
    bipolar: Boolean = false,
    showOuterArc: Boolean = false,
    alwaysGlowArc: Boolean = false,
    testTag: String = "knob_$label"
) {
    val haptic = LocalHapticFeedback.current
    val currentVal by rememberUpdatedState(value)
    val onChange by rememberUpdatedState(onValueChange)
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val normalized = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
    // Standard audio rotary sweep: 135° (7:30 o'clock) clockwise 270° to 405° (4:30 o'clock)
    val startAngleDeg = 135f
    val totalSweepDeg = 270f
    val currentAngleDeg = startAngleDeg + normalized * totalSweepDeg

    Column(
        modifier = modifier
            .semantics { contentDescription = "$label knob, ${valueFormatter(value)}" }
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(knobSize)
                .pointerInput(minValue, maxValue, defaultValue) {
                    detectTapGestures(
                        onDoubleTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onChange(defaultValue)
                        }
                    )
                }
                .pointerInput(minValue, maxValue) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccumulator = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val range = maxValue - minValue
                            val sensitivity = (knobSize.toPx() * 2.6f).coerceAtLeast(180f)
                            val delta = (-dragAmount / sensitivity) * range
                            val next = (currentVal + delta).coerceIn(minValue, maxValue)
                            val snapped = if (bipolar && abs(next) < range * 0.018f) 0f else next
                            onChange(snapped)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val arcPadding = if (showOuterArc) 5.dp.toPx() else 2.dp.toPx()
                val arcDiameter = size.minDimension - arcPadding * 2f
                val arcTopLeft = Offset(
                    (size.width - arcDiameter) / 2f,
                    (size.height - arcDiameter) / 2f
                )

                // Optional glowing outer progress arc (hero Volume & Mix dials)
                if (showOuterArc) {
                    val arcStroke = (size.minDimension * 0.042f).coerceIn(2.6.dp.toPx(), 4.8.dp.toPx())
                    // Background track arc
                    drawArc(
                        color = ControlBorderSubtle,
                        startAngle = startAngleDeg,
                        sweepAngle = totalSweepDeg,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = Size(arcDiameter, arcDiameter),
                        style = Stroke(width = arcStroke, cap = StrokeCap.Round)
                    )

                    val arcSweepStart: Float
                    val arcSweep: Float
                    if (bipolar) {
                        arcSweepStart = 270f
                        arcSweep = (normalized - 0.5f) * totalSweepDeg
                    } else {
                        arcSweepStart = startAngleDeg
                        arcSweep = normalized * totalSweepDeg
                    }

                    val hasValue = abs(arcSweep) > 1.5f
                    if (hasValue && (enabled || alwaysGlowArc)) {
                        drawArc(
                            color = NeonLimeHalo,
                            startAngle = arcSweepStart,
                            sweepAngle = arcSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = arcStroke * 3.1f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = NeonLimeGlow,
                            startAngle = arcSweepStart,
                            sweepAngle = arcSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = arcStroke * 1.9f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = NeonLime,
                            startAngle = arcSweepStart,
                            sweepAngle = arcSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = arcStroke, cap = StrokeCap.Round)
                        )
                    }
                }

                // Dial body radius
                val capRadius = (size.minDimension * (if (showOuterArc) 0.415f else 0.46f))

                // Subtle bottom drop shadow
                drawCircle(
                    color = VoidBlack.copy(alpha = 0.85f),
                    radius = capRadius,
                    center = center.copy(y = center.y + 2.dp.toPx())
                )

                // Matte dark charcoal hardware cap with subtle top lighting
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF333633), Color(0xFF232523), Color(0xFF1A1C1A)),
                        center = Offset(center.x - capRadius * 0.18f, center.y - capRadius * 0.25f),
                        radius = capRadius * 1.35f
                    ),
                    radius = capRadius,
                    center = center
                )

                // Metallic rim bezel
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(ControlCapHighlight, ControlBorder, ControlCapShadow),
                        startY = center.y - capRadius,
                        endY = center.y + capRadius
                    ),
                    radius = capRadius,
                    center = center,
                    style = Stroke(width = 1.25.dp.toPx())
                )

                // Crisp indicator notch pill inside dial face
                val notchDist = capRadius * 0.66f
                val rad = currentAngleDeg * (PI / 180.0)
                val nx = center.x + (notchDist * cos(rad)).toFloat()
                val ny = center.y + (notchDist * sin(rad)).toFloat()
                val notchColor = when {
                    !enabled -> TextMuted
                    showOuterArc && (normalized > 0.02f || (bipolar && abs(normalized - 0.5f) > 0.02f)) -> TextPrimary
                    !bipolar && normalized > 0.01f -> TextPrimary
                    bipolar && abs(normalized - 0.5f) > 0.01f -> TextPrimary
                    else -> TextSecondary
                }
                rotate(degrees = currentAngleDeg + 90f, pivot = Offset(nx, ny)) {
                    val nw = (capRadius * 0.12f).coerceIn(3.dp.toPx(), 5.dp.toPx())
                    val nh = (capRadius * 0.28f).coerceIn(7.dp.toPx(), 13.dp.toPx())
                    drawRoundRect(
                        color = notchColor,
                        topLeft = Offset(nx - nw / 2f, ny - nh / 2f),
                        size = Size(nw, nh),
                        cornerRadius = CornerRadius(nw / 2f, nw / 2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = if (enabled) TextPrimary else TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = valueFormatter(value),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = if (enabled && (if (bipolar) abs(value) > 0.01f else value > minValue + 0.005f)) {
                if (showOuterArc) NeonLimeBright else TextSecondary
            } else {
                TextMuted
            },
            maxLines = 1
        )
    }
}

/**
 * Hardware rack pill toggle / action button matching Screenshot Equ / Tone / Limit / Preset / Mono / Reset / Save / Reverb.
 */
@Composable
fun RackPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    isToggle: Boolean = true,
    testTag: String = "pill_$text"
) {
    val borderColor by animateColorAsState(
        targetValue = if (active && isToggle) NeonLime else ControlBorder,
        animationSpec = tween(160),
        label = "pillBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (active && isToggle) Color(0xFF10240C) else Color(0xFF0A0B0A),
        animationSpec = tween(160),
        label = "pillBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (active && isToggle) NeonLimeBright else TextPrimary,
        animationSpec = tween(160),
        label = "pillText"
    )

    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        border = BorderStroke(if (active && isToggle) 1.5.dp else 1.2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = bgColor,
            contentColor = textColor
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Sleek horizontal glowing neon-lime bar beneath the 10-band EQ faders.
 * Reacts live with Visualizer FFT bands when permission is granted, otherwise renders
 * the crisp glowing hardware console rail.
 */
@Composable
fun LiveOutputGlowBar(
    bands: FloatArray,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 24.dp)
            .testTag("live_output_glow_bar"),
        shape = RoundedCornerShape(50),
        color = Color(0xFF131513),
        border = BorderStroke(1.dp, ControlBorderSubtle)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .padding(horizontal = 4.dp)
        ) {
            val midY = size.height / 2f
            val glowColor = if (active) NeonLime else TextMuted.copy(alpha = 0.5f)
            val bloomColor = if (active) NeonLimeHalo else Color.Transparent

            val hasSignal = active && bands.any { it > 0.04f }
            if (hasSignal) {
                val count = bands.size
                val slotWidth = size.width / count
                for (i in 0 until count) {
                    val mag = bands[i].coerceIn(0f, 1f)
                    val barH = (size.height * 0.82f * mag).coerceAtLeast(3.dp.toPx())
                    val x = i * slotWidth + slotWidth * 0.14f
                    val w = (slotWidth * 0.72f).coerceAtLeast(2.dp.toPx())
                    drawRoundRect(
                        color = NeonLimeGlow,
                        topLeft = Offset(x, midY - barH / 2f - 1.dp.toPx()),
                        size = Size(w, barH + 2.dp.toPx()),
                        cornerRadius = CornerRadius(w / 2f, w / 2f)
                    )
                    drawRoundRect(
                        color = NeonLime,
                        topLeft = Offset(x, midY - barH / 2f),
                        size = Size(w, barH),
                        cornerRadius = CornerRadius(w / 2f, w / 2f)
                    )
                }
            } else {
                // Iconic flat glowing neon-lime hardware bus line (matches Screenshot 1!)
                drawLine(
                    color = bloomColor,
                    start = Offset(4.dp.toPx(), midY),
                    end = Offset(size.width - 4.dp.toPx(), midY),
                    strokeWidth = 9.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = glowColor,
                    start = Offset(4.dp.toPx(), midY),
                    end = Offset(size.width - 4.dp.toPx(), midY),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Compact live spectrum meter used in the bottom media output dock.
 */
@Composable
fun SpectrumMiniBar(
    bands: FloatArray,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = 12
        val gap = 2.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1.5.dp.toPx())
        for (i in 0 until count) {
            val idx = ((i.toFloat() / count) * bands.size).toInt().coerceIn(0, (bands.size - 1).coerceAtLeast(0))
            val level = if (active && bands.isNotEmpty()) bands[idx].coerceIn(0.10f, 1f) else 0.12f
            val h = size.height * level
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = if (active) NeonLime else TextMuted.copy(alpha = 0.45f),
                topLeft = Offset(x, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

/**
 * Smooth neon-lime EQ frequency curve preview for Preset cards.
 */
@Composable
fun EqCurvePreview(
    bandsDb: List<Float>,
    maxGainDb: Float = 15f,
    active: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (bandsDb.isEmpty()) return@Canvas
        val midY = size.height / 2f
        val usableH = size.height * 0.40f
        val stepX = if (bandsDb.size > 1) size.width / (bandsDb.size - 1) else size.width

        // Zero dB dashed baseline
        drawLine(
            color = ControlBorderSubtle,
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )

        val points = bandsDb.mapIndexed { idx, db ->
            val norm = (db / maxGainDb).coerceIn(-1f, 1f)
            Offset(idx * stepX, midY - norm * usableH)
        }

        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(path)
            lineTo(points.last().x, midY)
            lineTo(points.first().x, midY)
            close()
        }

        val strokeColor = if (active) NeonLime else NeonLime.copy(alpha = 0.72f)
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(strokeColor.copy(alpha = 0.28f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

fun formatDb(value: Float): String {
    val clean = if (abs(value) < 0.05f) 0f else value
    return if (clean > 0f) "+%.1f".format(clean) else "%.1f".format(clean)
}

fun formatPercent(value: Float): String = "${value.toInt()}%"

fun formatBalance(value: Float): String {
    val clean = if (abs(value) < 0.01f) 0f else value
    return when {
        clean < 0f -> "L%.2f".format(abs(clean))
        clean > 0f -> "R%.2f".format(clean)
        else -> "0.00"
    }
}

fun formatUnit(value: Float): String = "%.2f".format(value.coerceIn(0f, 1f))
