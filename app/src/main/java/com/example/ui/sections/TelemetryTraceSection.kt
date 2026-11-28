package com.example.ui.sections

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HardwareSpanEvent
import com.example.model.PiezoPhysicsEngine
import com.example.model.PiezoUiState
import com.example.model.TelemetryTone
import com.example.ui.components.HardwareCard
import com.example.ui.components.SectionHeaderBlock
import com.example.ui.components.SquareGhostButton
import com.example.ui.components.StatusDot
import com.example.ui.components.StatusPillChip
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AlertOffWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingBorder
import com.example.ui.theme.SubTextWhite
import com.example.ui.theme.SubtleBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelemetryTraceSection(
    uiState: PiezoUiState,
    onSelectEvent: (String) -> Unit,
    onCaptureFootstep: () -> Unit,
    onToggleBreach: () -> Unit,
    onReplaySweep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val traceHex = "0x" + uiState.traceHexCounter.toString(16).uppercase()
    val selectedEvent = uiState.traceEvents.firstOrNull { it.id == uiState.selectedEventId }
        ?: uiState.traceEvents.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SectionHeaderBlock(
            kicker = stringResource(R.string.section_trace_kicker),
            title = stringResource(R.string.section_trace_title),
            dotTone = TelemetryTone.GREEN,
            subtitle = "Millisecond-resolution trace from ceramic disc compression through 1N4007 rectification, capacitor bank ramp, ADC sampling, and Laser-LDR security polling."
        )

        HardwareCard {
            // Trace Toolbar Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPillChip(label = "TRACE_ID: UNO_R3_$traceHex", tone = TelemetryTone.BLUE)
                    StatusPillChip(label = "WINDOW: 1500ms", mutedText = true)
                    StatusPillChip(
                        label = if (uiState.breachActive) "BREACH // PIN D8 HIGH" else "ARMED // NOMINAL",
                        tone = if (uiState.breachActive) TelemetryTone.ALERT else TelemetryTone.GREEN,
                        pulsing = uiState.breachActive
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SquareGhostButton(
                        text = "CAPTURE STEP",
                        onClick = onCaptureFootstep,
                        testTagName = "trace_capture_step_btn"
                    )
                    SquareGhostButton(
                        text = if (uiState.isReplayingTrace) "SWEEPING..." else "REPLAY SWEEP",
                        isActive = uiState.isReplayingTrace,
                        onClick = onReplaySweep,
                        testTagName = "trace_replay_btn"
                    )
                    SquareGhostButton(
                        text = if (uiState.breachActive) "CLEAR BREACH" else "SIMULATE BREACH",
                        isAlert = uiState.breachActive,
                        leadingDotTone = if (uiState.breachActive) TelemetryTone.ALERT else TelemetryTone.MUTED,
                        onClick = onToggleBreach,
                        testTagName = "trace_breach_btn"
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = RingBorder)

            // Responsive Body: Sidebar + Span Table on wide screens, Horizontal Event Strip + Table on compact screens
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 700.dp
                if (isWide) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TraceSidebarColumn(
                            events = uiState.traceEvents,
                            selectedEventId = uiState.selectedEventId,
                            onSelectEvent = onSelectEvent,
                            modifier = Modifier.width(240.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(RingBorder)
                        )
                        TraceWaterfallTable(
                            events = uiState.traceEvents,
                            selectedEventId = uiState.selectedEventId,
                            replayTimeMs = uiState.replayTimeMs,
                            onSelectEvent = onSelectEvent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Compact Event ID selector strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ElevatedCard)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.traceEvents.forEach { ev ->
                                val selected = ev.id == uiState.selectedEventId
                                Row(
                                    modifier = Modifier
                                        .testTag("sidebar_event_${ev.id}")
                                        .background(
                                            if (selected) AccentBlue.copy(alpha = 0.14f) else PureBlack
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) AccentBlue else SubtleBorder
                                        )
                                        .clickable { onSelectEvent(ev.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusDot(tone = ev.tone, pulsing = ev.isBreach)
                                    Text(
                                        text = ev.id,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (selected) PureWhite else MutedLabel
                                    )
                                }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = RingBorder)
                        TraceWaterfallTable(
                            events = uiState.traceEvents,
                            selectedEventId = uiState.selectedEventId,
                            replayTimeMs = uiState.replayTimeMs,
                            onSelectEvent = onSelectEvent,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Bottom Selected Span Pin & Signal Inspector
            if (selectedEvent != null) {
                HorizontalDivider(thickness = 1.dp, color = RingBorder)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PureBlack)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InspectorKeyVal("SELECTED", selectedEvent.id, AccentBlue)
                    InspectorKeyVal("PIN", selectedEvent.pin, PureWhite)
                    InspectorKeyVal("SIGNAL", selectedEvent.signalReadout, AccentGreen)
                    StatusPillChip(
                        label = selectedEvent.statusLabel,
                        tone = selectedEvent.tone,
                        pulsing = selectedEvent.isBreach
                    )
                }
            }
        }
    }
}

@Composable
private fun TraceSidebarColumn(
    events: List<HardwareSpanEvent>,
    selectedEventId: String,
    onSelectEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(ElevatedCard)) {
        Text(
            text = "CAPTURED EVENTS (${events.size})",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = MutedLabel,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        )
        HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
        events.forEach { ev ->
            val isSelected = ev.id == selectedEventId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sidebar_event_${ev.id}")
                    .background(if (isSelected) AccentBlue.copy(alpha = 0.12f) else Color.Transparent)
                    .drawBehind {
                        if (isSelected) {
                            drawRect(
                                color = AccentBlue,
                                topLeft = Offset.Zero,
                                size = Size(2.dp.toPx(), size.height)
                            )
                        }
                    }
                    .clickable { onSelectEvent(ev.id) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    StatusDot(tone = ev.tone, pulsing = ev.isBreach)
                    Text(
                        text = ev.id,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = if (isSelected) PureWhite else MutedLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${ev.durationMs}ms",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = MutedLabel
                )
            }
            HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
        }
    }
}

@Composable
private fun TraceWaterfallTable(
    events: List<HardwareSpanEvent>,
    selectedEventId: String,
    replayTimeMs: Float,
    onSelectEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val windowMs = PiezoPhysicsEngine.TRACE_WINDOW_MS.toFloat()

    Column(modifier = modifier.background(ElevatedCard)) {
        // Table Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElevatedCard)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SPAN",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MutedLabel,
                modifier = Modifier.weight(1.35f)
            )
            Text(
                text = "START / DUR",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MutedLabel,
                modifier = Modifier.weight(0.75f)
            )
            Text(
                text = "TIMELINE (0–1500ms)",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MutedLabel,
                modifier = Modifier.weight(1.25f)
            )
        }
        HorizontalDivider(thickness = 1.dp, color = RingBorder)

        // Span Rows
        events.forEach { ev ->
            val isSelected = ev.id == selectedEventId
            val isSwept = replayTimeMs >= ev.startMs && replayTimeMs <= (ev.startMs + ev.durationMs)
            val isHighlighted = isSelected || isSwept

            val rowBg by animateColorAsState(
                targetValue = when {
                    isSwept -> AccentBlue.copy(alpha = 0.16f)
                    isSelected -> AccentBlue.copy(alpha = 0.10f)
                    else -> Color.Transparent
                },
                animationSpec = tween(150),
                label = "trace_row_bg"
            )
            val barColor by animateColorAsState(
                targetValue = when {
                    ev.isBreach -> AlertOffWhite
                    isHighlighted -> AccentBlue
                    else -> PureWhite.copy(alpha = 0.22f)
                },
                animationSpec = tween(160),
                label = "trace_bar_col"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trace_row_${ev.id}")
                    .background(rowBg)
                    .clickable { onSelectEvent(ev.id) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.35f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusDot(tone = ev.tone, pulsing = ev.isBreach)
                        Text(
                            text = ev.spanName,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (isHighlighted) FontWeight.Medium else FontWeight.Normal,
                            color = if (isHighlighted) PureWhite else SubTextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = ev.subtitle,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        color = MutedLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(0.75f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${ev.startMs}ms",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MutedLabel
                    )
                    Text(
                        text = "${ev.durationMs}ms",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = if (isHighlighted) PureWhite else SubTextWhite
                    )
                }

                // Timeline Progress Bar (6dp height container with absolute left & width fractions + replay playhead)
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .height(6.dp)
                        .background(PureWhite.copy(alpha = 0.06f))
                        .drawBehind {
                            val leftFrac = (ev.startMs / windowMs).coerceIn(0f, 1f)
                            val widthFrac = (ev.durationMs / windowMs).coerceIn(0.02f, 1f - leftFrac)
                            drawRect(
                                color = barColor,
                                topLeft = Offset(size.width * leftFrac, 0f),
                                size = Size(size.width * widthFrac, size.height)
                            )
                            if (replayTimeMs >= 0f) {
                                val headFrac = (replayTimeMs / windowMs).coerceIn(0f, 1f)
                                drawLine(
                                    color = AccentBlue,
                                    start = Offset(size.width * headFrac, -4.dp.toPx()),
                                    end = Offset(size.width * headFrac, size.height + 4.dp.toPx()),
                                    strokeWidth = 1.5.dp.toPx()
                                )
                            }
                        }
                )
            }
            HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
        }
    }
}

@Composable
private fun InspectorKeyVal(key: String, value: String, valueColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$key:",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = MutedLabel
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}
