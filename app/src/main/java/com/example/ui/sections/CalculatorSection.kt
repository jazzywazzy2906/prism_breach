package com.example.ui.sections

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ForceProfile
import com.example.model.PiezoUiState
import com.example.model.TelemetryTone
import com.example.ui.components.HardwareCard
import com.example.ui.components.SectionHeaderBlock
import com.example.ui.components.SquareGhostButton
import com.example.ui.components.StatusPillChip
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.ChipSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingBorder
import com.example.ui.theme.SubtleBorder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CalculatorSection(
    uiState: PiezoUiState,
    onDiscCountChanged: (Int) -> Unit,
    onToggleSingleDisc: (Int) -> Unit,
    onCadenceChanged: (Int) -> Unit,
    onForceProfileSelected: (ForceProfile) -> Unit,
    onDailyVisitorsChanged: (Int) -> Unit,
    onResetCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SectionHeaderBlock(
            kicker = stringResource(R.string.section_calc_kicker),
            title = stringResource(R.string.section_calc_title),
            dotTone = TelemetryTone.BLUE
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPillChip(label = "PARALLEL BUS: 2 × 15 DISCS", tone = TelemetryTone.GREEN)
            StatusPillChip(label = "V_NET: 2.4V DC", mutedText = true)
        }

        HardwareCard {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 720.dp
                if (isWide) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalculatorControlsPane(
                            uiState = uiState,
                            onDiscCountChanged = onDiscCountChanged,
                            onToggleSingleDisc = onToggleSingleDisc,
                            onCadenceChanged = onCadenceChanged,
                            onForceProfileSelected = onForceProfileSelected,
                            onDailyVisitorsChanged = onDailyVisitorsChanged,
                            onResetCalculator = onResetCalculator,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .background(RingBorder)
                        )
                        CalculatorOutputsPane(
                            uiState = uiState,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        CalculatorControlsPane(
                            uiState = uiState,
                            onDiscCountChanged = onDiscCountChanged,
                            onToggleSingleDisc = onToggleSingleDisc,
                            onCadenceChanged = onCadenceChanged,
                            onForceProfileSelected = onForceProfileSelected,
                            onDailyVisitorsChanged = onDailyVisitorsChanged,
                            onResetCalculator = onResetCalculator
                        )
                        HorizontalDivider(thickness = 1.dp, color = RingBorder)
                        CalculatorOutputsPane(uiState = uiState)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorControlsPane(
    uiState: PiezoUiState,
    onDiscCountChanged: (Int) -> Unit,
    onToggleSingleDisc: (Int) -> Unit,
    onCadenceChanged: (Int) -> Unit,
    onForceProfileSelected: (ForceProfile) -> Unit,
    onDailyVisitorsChanged: (Int) -> Unit,
    onResetCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "INPUT PARAMETERS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = MutedLabel
            )
            SquareGhostButton(
                text = "RESET",
                onClick = onResetCalculator,
                testTagName = "reset_calculator_button"
            )
        }

        HorizontalDivider(thickness = 1.dp, color = SubtleBorder)

        // 1. Active Piezo Discs Slider
        HardwareSliderControl(
            label = "Active Piezo Discs Struck per Footfall",
            readout = "${uiState.activeDiscs} ${if (uiState.activeDiscs == 1) "disc" else "discs"}",
            value = uiState.activeDiscs.toFloat(),
            valueRange = 1f..30f,
            minHint = "1 disc (toe edge)",
            maxHint = "30 discs (full array)",
            testTagName = "slider_active_discs",
            onValueChange = { onDiscCountChanged(it.roundToInt()) }
        )

        // Interactive Clickable 30-Disc Dual-Mat Tactile Pad
        InteractivePiezoMatPad(
            struckDiscs = uiState.struckDiscIndices,
            onToggleDisc = onToggleSingleDisc
        )

        // 2. Footstep Cadence Slider
        HardwareSliderControl(
            label = "Footstep Cadence",
            readout = "${uiState.cadence} steps/min",
            value = uiState.cadence.toFloat(),
            valueRange = 10f..120f,
            minHint = "10 steps/min (cautious)",
            maxHint = "120 steps/min (brisk)",
            testTagName = "slider_cadence",
            onValueChange = { onCadenceChanged(it.roundToInt()) }
        )

        // 3. Impact Force Profile Toggles (btn-square style)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Impact Force Profile",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = PureWhite
                )
                Text(
                    text = "${uiState.forceProfile.microAmpsPerDisc} µA / disc",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    color = AccentBlue
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForceProfile.entries.forEach { profile ->
                    SquareGhostButton(
                        text = profile.shortLabel,
                        subLabel = "${profile.microAmpsPerDisc} µA",
                        isActive = uiState.forceProfile == profile,
                        onClick = { onForceProfileSelected(profile) },
                        testTagName = "force_profile_${profile.name.lowercase()}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Daily Exhibition Foot Traffic Slider
        HardwareSliderControl(
            label = "Daily Exhibition Foot Traffic",
            readout = "${uiState.dailyVisitors} visitors/day",
            value = uiState.dailyVisitors.toFloat(),
            valueRange = 1f..500f,
            minHint = "1 visitor (8 steps/pass)",
            maxHint = "500 visitors (4,000 steps)",
            testTagName = "slider_visitors",
            onValueChange = { onDailyVisitorsChanged(it.roundToInt()) }
        )

        // Physics Model Summary Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureBlack)
                .border(1.dp, SubtleBorder)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "MODEL: I_peak = N_active × I_disc  |  t_pulse = 50 ms",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedLabel
            )
            Text(
                text = "RECTIFIER: 3.8V raw − 1.4V (1N4007) = 2.4V net DC",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = PureWhite
            )
            Text(
                text = "STORAGE: 100 µF bank  |  8 steps per 5m traversal",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedLabel
            )
        }
    }
}

@Composable
private fun HardwareSliderControl(
    label: String,
    readout: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    minHint: String,
    maxHint: String,
    testTagName: String,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = PureWhite,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = readout,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                color = AccentBlue
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = AccentBlue,
                activeTrackColor = AccentBlue,
                inactiveTrackColor = ChipSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTagName)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = minHint, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedLabel)
            Text(text = maxHint, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedLabel)
        }
    }
}

/**
 * Interactive 30-Disc Dual-Mat Tactile Pad (2 mats x 15 clickable 34mm discs).
 */
@Composable
private fun InteractivePiezoMatPad(
    struckDiscs: Set<Int>,
    onToggleDisc: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PureBlack)
            .border(1.dp, SubtleBorder)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TAP INDIVIDUAL 34MM PIEZO DISCS (MAT A / MAT B)",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = MutedLabel
            )
            Text(
                text = "${struckDiscs.size}/30 ON",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = AccentGreen
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(2) { matIndex ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(ElevatedCard)
                        .border(1.dp, SubtleBorder)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (matIndex == 0) "MAT_A [01–15]" else "MAT_B [16–30]",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MutedLabel
                    )
                    repeat(3) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(5) { col ->
                                val idx = matIndex * 15 + row * 5 + col
                                val active = struckDiscs.contains(idx)
                                val borderColor by animateColorAsState(
                                    targetValue = if (active) AccentBlue else RingBorder,
                                    animationSpec = tween(160),
                                    label = "disc_border"
                                )
                                val fillColor by animateColorAsState(
                                    targetValue = if (active) AccentBlue.copy(alpha = 0.22f) else PureBlack,
                                    animationSpec = tween(160),
                                    label = "disc_fill"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(fillColor)
                                        .border(1.dp, borderColor, CircleShape)
                                        .testTag("piezo_disc_$idx")
                                        .semantics {
                                            contentDescription = "Piezo disc ${idx + 1}, ${if (active) "active" else "inactive"}"
                                        }
                                        .clickable { onToggleDisc(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (active) AccentGreen else Color.Transparent)
                                            .border(
                                                1.dp,
                                                if (active) AccentGreen else SubtleBorder,
                                                CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorOutputsPane(
    uiState: PiezoUiState,
    modifier: Modifier = Modifier
) {
    val physics = uiState.physics
    val animatedPeakUa by animateFloatAsState(
        targetValue = physics.peakCurrentUa.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 240f),
        label = "peak_ua"
    )
    val animatedUtilFrac by animateFloatAsState(
        targetValue = (physics.utilizationPct / 100.0).toFloat().coerceIn(0.02f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "util_bar"
    )

    Column(
        modifier = modifier.padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LIVE TELEMETRY OUTPUTS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = MutedLabel
            )
            StatusPillChip(
                label = physics.regimeLabel,
                tone = TelemetryTone.BLUE
            )
        }

        // Peak Instantaneous Current Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureBlack)
                .border(1.dp, RingBorder)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "PEAK INSTANTANEOUS CURRENT (I_PEAK)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.7.sp,
                        color = MutedLabel
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${animatedPeakUa.roundToInt()} µA",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 34.sp,
                            letterSpacing = (-1.8).sp,
                            color = PureWhite,
                            modifier = Modifier.testTag("output_peak_current")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "(${"%.3f".format(physics.peakCurrentMa)} mA)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = AccentBlue,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "UTILIZATION",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MutedLabel
                    )
                    Text(
                        text = "${"%.1f".format(physics.utilizationPct)}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 16.sp,
                        color = AccentGreen
                    )
                }
            }

            // Load Bar (#52a8ff -> #62c073)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(ChipSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedUtilFrac)
                        .height(8.dp)
                        .background(Brush.horizontalGradient(listOf(AccentBlue, AccentGreen)))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("18 µA", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedLabel)
                Text("750 µA", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedLabel)
                Text("1,500 µA / 1.50 mA", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedLabel)
            }
        }

        // 2x2 Border-Connected Output Grid
        val ledRuntimeLabel = if (physics.ledRuntimeSec >= 60.0) {
            "${"%.1f".format(physics.ledRuntimeSec / 60.0)}m LED runtime"
        } else {
            "${"%.1f".format(physics.ledRuntimeSec)}s LED runtime"
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, RingBorder)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                OutputMetricCell(
                    label = "SUSTAINED AVG CURRENT",
                    value = "${"%.2f".format(physics.sustainedAvgUa)} µA",
                    meta = "${"%.1f".format(physics.dutyCycle * 100.0)}% duty @ ${"%.2f".format(physics.stepsPerSec)} Hz",
                    valueColor = AccentBlue,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(1.dp).height(94.dp).background(RingBorder))
                OutputMetricCell(
                    label = "ENERGY / FOOTSTEP",
                    value = "${"%.4f".format(physics.energyPerStepMj)} mJ",
                    meta = "${"%.3f".format(physics.powerBurstMw)} mW (2.4V DC)",
                    valueColor = AccentGreen,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = RingBorder)
            Row(modifier = Modifier.fillMaxWidth()) {
                OutputMetricCell(
                    label = "CAP CYCLES (100 µF)",
                    value = "${physics.cyclesTo33V} / ${physics.cyclesTo50V}",
                    meta = "steps to 3.3V / 5.0V",
                    valueColor = PureWhite,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(1.dp).height(94.dp).background(RingBorder))
                OutputMetricCell(
                    label = "EXHIBITION YIELD / DAY",
                    value = "${"%.4f".format(physics.dailyEnergyJoules)} J",
                    meta = "${"%.4f".format(physics.dailyMah)} mAh · $ledRuntimeLabel",
                    valueColor = AccentGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Live Dual-Channel Rectification Oscilloscope
        LiveRectifierOscilloscope(
            cadence = uiState.cadence,
            utilizationPct = physics.utilizationPct.toFloat(),
            stepEventNonce = uiState.stepEventNonce
        )
    }
}

@Composable
private fun OutputMetricCell(
    label: String,
    value: String,
    meta: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(PureBlack)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            color = MutedLabel,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 19.sp,
            letterSpacing = (-0.6).sp,
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = meta,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = MutedLabel,
            maxLines = 2
        )
    }
}

@Composable
private fun LiveRectifierOscilloscope(
    cadence: Int,
    utilizationPct: Float,
    stepEventNonce: Int
) {
    var phase by remember { mutableFloatStateOf(0f) }
    var pulseSpike by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(stepEventNonce) {
        if (stepEventNonce > 0) pulseSpike = 1f
    }

    LaunchedEffect(cadence) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                val speed = 1.6f + (cadence / 120f) * 3.8f
                phase += dt * speed
                if (pulseSpike > 0.005f) pulseSpike *= 0.94f else pulseSpike = 0f
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PureBlack)
            .border(1.dp, RingBorder)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "OSCILLOSCOPE :: CH1 AC / CH2 1N4007 DC",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = MutedLabel
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("3.8V AC", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = AccentBlue)
                Text("2.4V DC", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = AccentGreen)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .semantics { contentDescription = "Live dual channel piezo rectification oscilloscope" }
        ) {
            val w = size.width
            val h = size.height
            val midY = h * 0.58f

            // Scope reticle grid
            drawLine(
                color = PureWhite.copy(alpha = 0.08f),
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 1f
            )
            val cols = 6
            for (i in 1 until cols) {
                val x = (w / cols) * i
                drawLine(
                    color = PureWhite.copy(alpha = 0.05f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
            }

            val ampScale = 0.36f + (utilizationPct / 100f) * 0.52f + pulseSpike * 0.16f
            val samples = 110
            val acPath = Path()
            val dcPath = Path()

            for (i in 0..samples) {
                val frac = i.toFloat() / samples.toFloat()
                val x = frac * w
                val t = frac * (PI.toFloat() * 5.5f) - phase
                val burstEnv = max(0f, sin(t * 0.36f)).pow(4)

                // CH1: Raw AC damped piezo spike
                val rawAc = sin(t * 3.8f) * burstEnv * (h * 0.40f * ampScale)
                val yAc = midY - rawAc
                if (i == 0) acPath.moveTo(x, yAc) else acPath.lineTo(x, yAc)

                // CH2: 1N4007 full-bridge rectified DC (minus 1.4V diode forward drop ratio)
                val rawMag = abs(sin(t * 3.8f)) * burstEnv
                val rectDc = max(0f, rawMag - 0.28f) * (h * 0.42f * ampScale)
                val yDc = midY - rectDc
                if (i == 0) dcPath.moveTo(x, yDc) else dcPath.lineTo(x, yDc)
            }

            drawPath(path = acPath, color = AccentBlue, style = Stroke(width = 1.6.dp.toPx()))
            drawPath(path = dcPath, color = AccentGreen, style = Stroke(width = 2.dp.toPx()))
        }
    }
}
