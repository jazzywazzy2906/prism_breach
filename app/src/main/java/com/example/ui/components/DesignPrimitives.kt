package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TelemetryTone
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AlertOffWhite
import com.example.ui.theme.ButtonDarkText
import com.example.ui.theme.ChipSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalPiezoColors
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingBorder
import com.example.ui.theme.SubtleBorder

fun TelemetryTone.toColor(): Color = when (this) {
    TelemetryTone.GREEN -> AccentGreen
    TelemetryTone.BLUE -> AccentBlue
    TelemetryTone.MUTED -> MutedLabel
    TelemetryTone.ALERT -> AlertOffWhite
}

/**
 * Minimal geometric vector emblem matching PIEZO // GRID branding.
 */
@Composable
fun BrandEmblemIcon(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    contentDescriptionText: String = "Piezo Grid emblem"
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val strokePx = 1.5.dp.toPx()
        drawRect(
            color = PureWhite.copy(alpha = 0.45f),
            topLeft = Offset(strokePx / 2f, strokePx / 2f),
            size = Size(this.size.width - strokePx, this.size.height - strokePx),
            style = Stroke(width = strokePx)
        )
        drawLine(
            color = AccentBlue,
            start = Offset(0f, this.size.height * 0.74f),
            end = Offset(this.size.width, this.size.height * 0.26f),
            strokeWidth = 1.4.dp.toPx()
        )
        drawLine(
            color = PureWhite.copy(alpha = 0.28f),
            start = Offset(0f, this.size.height * 0.34f),
            end = Offset(this.size.width, this.size.height * 0.82f),
            strokeWidth = 1.dp.toPx()
        )
        drawCircle(
            color = AccentGreen,
            radius = 2.4.dp.toPx(),
            center = Offset(this.size.width * 0.31f, this.size.height * 0.60f)
        )
        drawCircle(
            color = PureWhite,
            radius = 2.4.dp.toPx(),
            center = Offset(this.size.width * 0.69f, this.size.height * 0.41f)
        )
    }
}

/**
 * Crisp 12dp diagonal arrow icon (↗) paired with brutalist square CTAs.
 */
@Composable
fun DiagonalArrowIcon(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 12.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = 1.6.dp.toPx()
        drawLine(
            color = color,
            start = Offset(w * 0.18f, h * 0.82f),
            end = Offset(w * 0.82f, h * 0.18f),
            strokeWidth = sw,
            cap = StrokeCap.Square
        )
        drawLine(
            color = color,
            start = Offset(w * 0.32f, h * 0.18f),
            end = Offset(w * 0.82f, h * 0.18f),
            strokeWidth = sw,
            cap = StrokeCap.Square
        )
        drawLine(
            color = color,
            start = Offset(w * 0.82f, h * 0.18f),
            end = Offset(w * 0.82f, h * 0.68f),
            strokeWidth = sw,
            cap = StrokeCap.Square
        )
    }
}

/**
 * Primary Brutalist CTA (`btn-square`):
 * Strict 0dp border-radius, #FFFFFF background, #121212 text, 12dp diagonal arrow ↗.
 */
@Composable
fun SquarePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "square_primary_btn",
    large: Boolean = false,
    fontSize: TextUnit = if (large) 18.sp else 14.sp,
    contentPadding: PaddingValues = if (large) {
        PaddingValues(horizontal = 22.dp, vertical = 14.dp)
    } else {
        PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    }
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "btn_scale"
    )

    Surface(
        color = PureWhite,
        contentColor = ButtonDarkText,
        shape = RectangleShape,
        modifier = modifier
            .testTag(testTagName)
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = ButtonDarkText),
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = fontSize,
                letterSpacing = (-0.3).sp,
                color = ButtonDarkText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(if (large) 10.dp else 7.dp))
            DiagonalArrowIcon(
                color = ButtonDarkText,
                size = if (large) 14.dp else 12.dp
            )
        }
    }
}

/**
 * Secondary Brutalist Square Ghost / Toggle Button (0dp corners, 1dp ring border).
 */
@Composable
fun SquareGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "square_ghost_btn",
    isActive: Boolean = false,
    isAlert: Boolean = false,
    leadingDotTone: TelemetryTone? = null,
    subLabel: String? = null
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isActive -> PureWhite
            isAlert -> AlertOffWhite.copy(alpha = 0.12f)
            else -> ElevatedCard
        },
        animationSpec = tween(180),
        label = "ghost_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> PureWhite
            isAlert -> AlertOffWhite
            else -> RingBorder
        },
        animationSpec = tween(180),
        label = "ghost_border"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isActive -> ButtonDarkText
            isAlert -> AlertOffWhite
            else -> MutedLabel
        },
        animationSpec = tween(180),
        label = "ghost_fg"
    )

    Surface(
        color = bgColor,
        contentColor = contentColor,
        shape = RectangleShape,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .testTag(testTagName)
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
    ) {
        if (subLabel != null) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = text,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subLabel,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = if (isActive) ButtonDarkText.copy(alpha = 0.78f) else MutedLabel,
                    maxLines = 1
                )
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingDotTone != null) {
                    StatusDot(tone = leadingDotTone, pulsing = isAlert)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusDot(
    tone: TelemetryTone,
    modifier: Modifier = Modifier,
    pulsing: Boolean = false
) {
    val dotColor = tone.toColor()
    val alphaVal = if (pulsing) {
        val infiniteTransition = rememberInfiniteTransition(label = "dot_pulse")
        val anim by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot_alpha"
        )
        anim
    } else {
        1f
    }

    Box(
        modifier = modifier
            .size(6.dp)
            .alpha(alphaVal)
            .clip(CircleShape)
            .background(dotColor)
    )
}

/**
 * Status Pill (`v-chip`):
 * Strict 100.dp pill border-radius, #1F1F1F fill, 6dp status dot + 11-12sp uppercase JetBrains Mono label.
 */
@Composable
fun StatusPillChip(
    label: String,
    modifier: Modifier = Modifier,
    tone: TelemetryTone? = null,
    pulsing: Boolean = false,
    mutedText: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(ChipSurface)
            .border(1.dp, SubtleBorder, RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (tone != null) {
            StatusDot(tone = tone, pulsing = pulsing)
        }
        Text(
            text = label.uppercase(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.6.sp,
            color = if (mutedText) MutedLabel else PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Elevated #0A0A0A hardware card framed by 1dp RingBorder (rgba(255,255,255,0.145)).
 */
@Composable
fun HardwareCard(
    modifier: Modifier = Modifier,
    borderColor: Color = LocalPiezoColors.current.ringBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ElevatedCard)
            .border(1.dp, borderColor),
        content = content
    )
}

/**
 * Consistent editorial section header with monospace kicker & tight Inter headline.
 */
@Composable
fun SectionHeaderBlock(
    kicker: String,
    title: String,
    dotTone: TelemetryTone,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusDot(tone = dotTone)
            Text(
                text = kicker,
                style = MaterialTheme.typography.labelMedium,
                color = MutedLabel
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedLabel
            )
        }
    }
}
