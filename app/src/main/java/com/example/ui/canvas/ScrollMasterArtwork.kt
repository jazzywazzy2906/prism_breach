package com.example.ui.canvas

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PiezoStaticCatalog
import com.example.model.TelemetryTone
import com.example.ui.components.StatusDot
import com.example.ui.components.StatusPillChip
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AlertOffWhite
import com.example.ui.theme.ChipSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingBorder
import com.example.ui.theme.SubTextWhite
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

/**
 * Continuous Scroll-Scrubbed Generative Hardware Digital Art Sequence.
 * As the user scrolls down through this tall runway, one unified 3D vector hardware sculpture
 * smoothly morphs from 0% to 100% through 5 choreographed engineering acts:
 *   Act 01 (0.00–0.20): 5m × 1.25m × 3m Corridor Wireframe & Laser Ignition
 *   Act 02 (0.20–0.42): Exploded 60 GSM Bubble-Wrap & 30-Disc Piezo Floor Stack
 *   Act 03 (0.42–0.64): Kinetic Footfall Wave & Micro-Charge Photon Emission
 *   Act 04 (0.64–0.84): 1N4007 Full-Bridge Rectifier Diamond & 100 µF Capacitor Charge
 *   Act 05 (0.84–1.00): Arduino Uno R3 Telemetry Die & Dual Laser-LDR Security Matrix
 */
@Composable
fun ScrollMasterArtworkRunway(
    parentScrollState: ScrollState,
    viewportHeightDp: Dp,
    activeDiscCount: Int,
    peakCurrentUa: Int,
    breachActive: Boolean,
    stepEventNonce: Int,
    onArtworkFootstepTap: () -> Unit,
    onRunwayTopMeasured: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val stageHeightDp = viewportHeightDp.coerceIn(580.dp, 860.dp)
    val runwayHeightDp = stageHeightDp * 3.8f
    val stageHeightPx = with(density) { stageHeightDp.toPx() }
    val runwayHeightPx = with(density) { runwayHeightDp.toPx() }
    val maxTravelPx = (runwayHeightPx - stageHeightPx).coerceAtLeast(1f)

    var runwayTopPx by remember { mutableFloatStateOf(0f) }

    val pinnedOffsetPx by remember(parentScrollState, runwayTopPx, maxTravelPx) {
        derivedStateOf {
            (parentScrollState.value.toFloat() - runwayTopPx).coerceIn(0f, maxTravelPx)
        }
    }

    val targetProgress by remember(pinnedOffsetPx, maxTravelPx) {
        derivedStateOf {
            (pinnedOffsetPx / maxTravelPx).coerceIn(0f, 1f)
        }
    }

    // Frame-damped smooth scroll progress + 60fps clock + interactive 3D orbit
    var smoothProgress by remember { mutableFloatStateOf(0f) }
    var timeSec by remember { mutableFloatStateOf(0f) }
    var userOrbitYaw by remember { mutableFloatStateOf(0f) }
    var pulseBoost by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(stepEventNonce) {
        if (stepEventNonce > 0) {
            pulseBoost = 1f
        }
    }

    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                timeSec = (now - startNanos) / 1_000_000_000f
                smoothProgress += (targetProgress - smoothProgress) * 0.14f
                if (pulseBoost > 0.005f) pulseBoost *= 0.94f else pulseBoost = 0f
                // Gently relax manual orbit back towards natural choreography
                userOrbitYaw *= 0.985f
            }
        }
    }

    val currentActIndex by remember {
        derivedStateOf {
            when {
                smoothProgress < 0.20f -> 0
                smoothProgress < 0.42f -> 1
                smoothProgress < 0.64f -> 2
                smoothProgress < 0.84f -> 3
                else -> 4
            }
        }
    }
    val currentAct = PiezoStaticCatalog.scrollActs[currentActIndex]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(runwayHeightDp)
            .background(PureBlack)
            .onGloballyPositioned { coords ->
                val y = coords.positionInParent().y
                if (y != runwayTopPx) {
                    runwayTopPx = y
                    onRunwayTopMeasured(y)
                }
            }
    ) {
        // Pinned full-viewport stage that stays locked on screen while scrolling 0% -> 100%
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeightDp)
                .graphicsLayer {
                    translationY = pinnedOffsetPx
                }
                .background(PureBlack)
                .border(1.dp, SubtleBorder)
        ) {
            // 1. Generative 3D Vector Hardware Sculpture Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("scroll_master_canvas")
                    .semantics {
                        contentDescription = "Continuous scroll-driven 3D hardware digital art sequence"
                    }
                    .pointerInput(Unit) {
                        detectTapGestures {
                            pulseBoost = 1f
                            onArtworkFootstepTap()
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            userOrbitYaw = (userOrbitYaw + dragAmount * 0.0065f).coerceIn(-1.1f, 1.1f)
                        }
                    }
            ) {
                drawScrollMasterScene(
                    p = smoothProgress,
                    timeSec = timeSec,
                    userOrbitYaw = userOrbitYaw,
                    pulseBoost = pulseBoost,
                    activeDiscCount = activeDiscCount,
                    breachActive = breachActive
                )
            }

            // Vignette for crisp HUD legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to PureBlack.copy(alpha = 0.78f),
                            0.18f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1.0f to PureBlack.copy(alpha = 0.90f)
                        )
                    )
            )

            // 2. Top HUD: Act Jump Pills + Scrub Indicator
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPillChip(
                        label = "SCROLL SEQUENCE",
                        tone = TelemetryTone.BLUE,
                        pulsing = true
                    )
                    Text(
                        text = "${(smoothProgress * 100).toInt().toString().padStart(3, '0')}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp,
                        letterSpacing = (-1.0).sp,
                        color = PureWhite
                    )
                }

                // Horizontal scrollable Act jump pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PiezoStaticCatalog.scrollActs.forEach { act ->
                        val isActive = act.index == currentActIndex
                        Box(
                            modifier = Modifier
                                .testTag("act_pill_${act.index}")
                                .background(
                                    if (isActive) AccentBlue.copy(alpha = 0.16f) else ElevatedCard.copy(alpha = 0.85f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) AccentBlue else RingBorder
                                )
                                .clickable {
                                    coroutineScope.launch {
                                        val dest = (runwayTopPx + act.targetProgress * maxTravelPx).toInt()
                                        parentScrollState.animateScrollTo(dest)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = act.pillLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                letterSpacing = 0.6.sp,
                                color = if (isActive) PureWhite else MutedLabel
                            )
                        }
                    }
                }
            }

            // 3. Bottom HUD: Animated Editorial Stage Caption + Scrubber Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Continuous Scrubber Track
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SWIPE HORIZONTALLY TO ORBIT · TAP FOR PULSE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = MutedLabel
                        )
                        Text(
                            text = "I_PK ${peakCurrentUa}µA",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AccentGreen
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(ChipSurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(smoothProgress.coerceIn(0.01f, 1f))
                                .height(4.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(AccentBlue, AccentGreen))
                                )
                        )
                    }
                }

                // Editorial Caption Card with smooth crossfade between acts
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElevatedCard.copy(alpha = 0.88f))
                        .border(1.dp, RingBorder)
                        .padding(18.dp)
                ) {
                    AnimatedContent(
                        targetState = currentAct,
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 6 })
                                .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 6 })
                        },
                        label = "act_caption_transition"
                    ) { act ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusDot(
                                    tone = if (act.index >= 3) TelemetryTone.GREEN else TelemetryTone.BLUE,
                                    pulsing = true
                                )
                                Text(
                                    text = act.stageTag,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.7.sp,
                                    color = AccentBlue
                                )
                            }
                            Text(
                                text = act.title,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 20.sp,
                                lineHeight = 24.sp,
                                letterSpacing = (-0.8).sp,
                                color = PureWhite
                            )
                            Text(
                                text = act.description,
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MutedLabel
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(width = 0.dp, color = Color.Transparent)
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = act.metricLeft,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = SubTextWhite
                                )
                                Text(
                                    text = act.metricMid,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = AccentBlue
                                )
                                Text(
                                    text = act.metricRight,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = AccentGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Unified 3D vector digital art renderer scrubbed continuously by `p` in [0f, 1f].
 */
private fun DrawScope.drawScrollMasterScene(
    p: Float,
    timeSec: Float,
    userOrbitYaw: Float,
    pulseBoost: Float,
    activeDiscCount: Int,
    breachActive: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.45f
    val baseScale = minOf(w, h) * 0.34f

    // Continuous smooth orbital camera choreography tied directly to scroll progress `p`
    val yaw = -0.55f + p * 2.15f + sin(timeSec * 0.35f) * 0.06f + userOrbitYaw
    val pitch = 0.44f + sin(p * PI.toFloat() * 1.6f) * 0.22f
    val zoom = baseScale * (0.95f + sin(p * PI.toFloat()) * 0.18f)

    fun project(v: Vec3): Offset {
        val cyaw = cos(yaw)
        val syaw = sin(yaw)
        val x1 = v.x * cyaw - v.z * syaw
        val z1 = v.x * syaw + v.z * cyaw

        val cpitch = cos(pitch)
        val spitch = sin(pitch)
        val y2 = v.y * cpitch - z1 * spitch
        val z2 = v.y * spitch + z1 * cpitch

        val persp = 4.6f / (4.6f + z2 * 0.72f)
        return Offset(cx + x1 * zoom * persp, cy + y2 * zoom * persp)
    }

    fun drawEdge3D(a: Vec3, b: Vec3, color: Color, strokeWidth: Float = 1.2f) {
        drawLine(color = color, start = project(a), end = project(b), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }

    // Subtle generative radial radar backdrop that rotates with scroll
    val rings = 4
    for (r in 1..rings) {
        val rad = baseScale * (0.45f * r)
        drawCircle(
            color = PureWhite.copy(alpha = 0.035f),
            radius = rad,
            center = Offset(cx, cy),
            style = Stroke(width = 1f)
        )
    }

    // Compute smooth blend weights for each of the 5 overlapping acts (zero hard cuts!)
    val wCorridor = smoothBell(p, 0.0f, 0.28f) + smoothStep(0.80f, 0.96f, p) * 0.75f
    val wExplode = smoothBell(p, 0.16f, 0.56f)
    val wKinetic = smoothBell(p, 0.38f, 0.74f)
    val wRectifier = smoothBell(p, 0.58f, 0.90f)
    val wArduino = smoothStep(0.76f, 0.94f, p)

    // =========================================================================
    // LAYER A: 5.0m × 1.25m × 3.0m Corridor Wireframe & Optical Laser Planes
    // =========================================================================
    if (wCorridor > 0.02f) {
        val drawProgress = smoothStep(0.0f, 0.16f, p).coerceAtLeast(if (p > 0.7f) 1f else 0f)
        val halfL = 1.65f * drawProgress
        val halfW = 0.62f
        val topY = -0.78f
        val botY = 0.42f

        val ribCount = 6
        for (i in 0..ribCount) {
            val x = -halfL + (2f * halfL * i / ribCount)
            val alpha = wCorridor * (0.12f + 0.12f * (i % 2))
            drawEdge3D(Vec3(x, topY, -halfW), Vec3(x, topY, halfW), PureWhite.copy(alpha = alpha), 1.1f)
            drawEdge3D(Vec3(x, botY, -halfW), Vec3(x, botY, halfW), PureWhite.copy(alpha = alpha), 1.1f)
            drawEdge3D(Vec3(x, topY, -halfW), Vec3(x, botY, -halfW), PureWhite.copy(alpha = alpha), 1.1f)
            drawEdge3D(Vec3(x, topY, halfW), Vec3(x, botY, halfW), PureWhite.copy(alpha = alpha), 1.1f)
        }
        // 4 longitudinal corridor beams
        val railAlpha = wCorridor * 0.32f
        drawEdge3D(Vec3(-halfL, topY, -halfW), Vec3(halfL, topY, -halfW), PureWhite.copy(alpha = railAlpha), 1.4f)
        drawEdge3D(Vec3(-halfL, topY, halfW), Vec3(halfL, topY, halfW), PureWhite.copy(alpha = railAlpha), 1.4f)
        drawEdge3D(Vec3(-halfL, botY, -halfW), Vec3(halfL, botY, -halfW), AccentBlue.copy(alpha = railAlpha * 1.1f), 1.4f)
        drawEdge3D(Vec3(-halfL, botY, halfW), Vec3(halfL, botY, halfW), AccentBlue.copy(alpha = railAlpha * 1.1f), 1.4f)

        // Igniting Laser-LDR Tripwire Beams
        val laserIgnite = smoothStep(0.06f, 0.20f, p).coerceAtLeast(wArduino)
        if (laserIgnite > 0.02f) {
            val lColor1 = if (breachActive) AlertOffWhite else AccentBlue
            val b1Start = Vec3(-halfL * 0.65f, topY * 0.42f, -halfW)
            val b1End = if (breachActive) {
                Vec3(0f, 0.02f, 0f)
            } else {
                Vec3(halfL * 0.35f, botY * 0.65f, halfW)
            }
            val b2Start = Vec3(halfL * 0.62f, topY * 0.30f, halfW)
            val b2End = Vec3(-halfL * 0.25f, botY * 0.72f, -halfW)

            // Glow + core
            drawEdge3D(b1Start, b1End, lColor1.copy(alpha = wCorridor * laserIgnite * 0.22f), 9f)
            drawEdge3D(b1Start, b1End, lColor1.copy(alpha = wCorridor * laserIgnite * 0.9f), 1.8f)
            drawEdge3D(b2Start, b2End, AccentBlue.copy(alpha = wCorridor * laserIgnite * 0.20f), 8f)
            drawEdge3D(b2Start, b2End, AccentBlue.copy(alpha = wCorridor * laserIgnite * 0.85f), 1.6f)
        }
    }

    // =========================================================================
    // LAYER B & C: Exploded 60 GSM Cushion + 30-Disc Piezo Array + Kinetic Wave
    // =========================================================================
    val floorVisibility = (wCorridor * 0.85f + wExplode + wKinetic + wArduino * 0.8f).coerceIn(0f, 1f)
    if (floorVisibility > 0.02f) {
        // Separation height peaks in Act 02 (Exploded stack) and compresses in Act 03 (Footstep impact)
        val compressionDip = wKinetic * (0.5f + 0.5f * sin(timeSec * 4.2f + p * 12f)) * 0.24f + pulseBoost * 0.14f
        val layerSep = (wExplode * 0.42f - compressionDip).coerceAtLeast(0.02f)
        val baseFloorY = 0.42f

        // 1. Top Protective Walking Mat Wireframe (elevated by 2 * layerSep)
        if (wExplode > 0.05f) {
            val topMatY = baseFloorY - layerSep * 2.0f
            val matA = wExplode * 0.35f
            val corners = listOf(
                Vec3(-1.45f, topMatY, -0.58f),
                Vec3(1.45f, topMatY, -0.58f),
                Vec3(1.45f, topMatY, 0.58f),
                Vec3(-1.45f, topMatY, 0.58f)
            )
            for (i in 0 until 4) {
                drawEdge3D(corners[i], corners[(i + 1) % 4], PureWhite.copy(alpha = matA), 1.2f)
            }
        }

        // 2. Middle 60 GSM Bubble-Wrap Hexagonal Air-Cell Cushion Lattice
        if (wExplode > 0.05f || wKinetic > 0.05f) {
            val hexVis = (wExplode + wKinetic * 0.65f).coerceIn(0f, 1f)
            val cushionY = baseFloorY - layerSep
            val hxCols = 7
            val hxRows = 3
            for (r in 0 until hxRows) {
                for (c in 0 until hxCols) {
                    val x = -1.25f + c * 0.41f + if (r % 2 == 1) 0.20f else 0f
                    val z = -0.36f + r * 0.36f
                    val dist = sqrt(x * x + z * z)
                    val flex = if (wKinetic > 0.05f) {
                        sin(dist * 5.2f - timeSec * 5.5f - p * 18f) * 0.09f * wKinetic
                    } else 0f
                    val centerPt = project(Vec3(x, cushionY + flex, z))
                    val rad = (7.5f + hexVis * 4.5f) * (1f + flex * 1.4f)
                    drawCircle(
                        color = AccentBlue.copy(alpha = hexVis * 0.38f),
                        radius = rad,
                        center = centerPt,
                        style = Stroke(width = 1f)
                    )
                }
            }
        }

        // 3. Bottom Layer: 30 Ceramic Piezoelectric Discs (2 mats x 15 discs) + Parallel Bus Rails
        val rows = 3
        val cols = 10 // 5 on Mat A (-X), 5 on Mat B (+X)
        for (r in 0 until rows) {
            val z = -0.38f + r * 0.38f
            // Parallel copper bus line connecting each row
            drawEdge3D(
                Vec3(-1.38f, baseFloorY, z),
                Vec3(1.38f, baseFloorY, z),
                AccentBlue.copy(alpha = floorVisibility * 0.28f),
                1.1f
            )
            for (c in 0 until cols) {
                val discIdx = r * cols + c
                val matGap = if (c >= 5) 0.14f else -0.14f
                val x = -1.24f + c * 0.275f + matGap
                val dist = sqrt(x * x + z * z)

                val waveHeight = if (wKinetic > 0.05f || pulseBoost > 0.05f) {
                    sin(dist * 6.5f - timeSec * 6.5f - p * 22f) * (0.14f * wKinetic + 0.10f * pulseBoost)
                } else 0f

                val pt = project(Vec3(x, baseFloorY + waveHeight, z))
                val isEnergized = discIdx < activeDiscCount
                val pulseGlow = if (isEnergized) {
                    (0.45f + 0.55f * sin(timeSec * 4.5f - dist * 3f + p * 10f)).coerceIn(0f, 1f)
                } else {
                    0.18f
                }

                val discColor = when {
                    isEnergized && (wKinetic > 0.2f || pulseBoost > 0.2f || wArduino > 0.2f) ->
                        AccentGreen.copy(alpha = floorVisibility * (0.35f + 0.65f * pulseGlow))
                    isEnergized ->
                        AccentBlue.copy(alpha = floorVisibility * (0.45f + 0.55f * pulseGlow))
                    else ->
                        PureWhite.copy(alpha = floorVisibility * 0.22f)
                }

                val rPx = 5.5f + (if (isEnergized) 2.2f else 0f) + pulseBoost * 2.5f
                drawCircle(
                    color = discColor,
                    radius = rPx,
                    center = pt,
                    style = Stroke(width = if (isEnergized) 1.6f else 1f)
                )
                if (isEnergized) {
                    drawCircle(
                        color = discColor.copy(alpha = discColor.alpha * 0.45f),
                        radius = rPx * 0.5f,
                        center = pt
                    )
                }

                // Act 03: Erupting Kinetic Micro-Charge Photon Particles
                if (wKinetic > 0.12f && isEnergized && discIdx % 2 == 0) {
                    val particleT = ((timeSec * 0.9f + discIdx * 0.17f + p * 3f) % 1f)
                    val pY = baseFloorY - particleT * 1.15f
                    val pPt = project(Vec3(x, pY, z))
                    drawLine(
                        color = AccentGreen.copy(alpha = wKinetic * (1f - particleT) * 0.65f),
                        start = pt,
                        end = pPt,
                        strokeWidth = 1f
                    )
                    drawCircle(
                        color = if (discIdx % 4 == 0) AccentBlue else AccentGreen,
                        radius = 2.4f * (1f - particleT * 0.5f),
                        center = pPt,
                        alpha = wKinetic * (1f - particleT)
                    )
                }
            }
        }
    }

    // =========================================================================
    // LAYER D: Act 04 — 1N4007 Full-Bridge Diamond Rectifier & 100 µF Cap Bank
    // =========================================================================
    if (wRectifier > 0.02f) {
        val bridgeCenter = Vec3(-0.32f, -0.18f, 0f)
        val bSize = 0.58f
        val topNode = Vec3(bridgeCenter.x, bridgeCenter.y - bSize, bridgeCenter.z)
        val botNode = Vec3(bridgeCenter.x, bridgeCenter.y + bSize, bridgeCenter.z)
        val leftNode = Vec3(bridgeCenter.x - bSize, bridgeCenter.y, bridgeCenter.z)
        val rightNode = Vec3(bridgeCenter.x + bSize, bridgeCenter.y, bridgeCenter.z)

        // 4-diode 1N4007 full-bridge diamond
        val bridgeNodes = listOf(topNode, rightNode, botNode, leftNode)
        for (i in 0 until 4) {
            val a = bridgeNodes[i]
            val b = bridgeNodes[(i + 1) % 4]
            val edgeColor = if (i % 2 == 0) AccentBlue else AccentGreen
            drawEdge3D(a, b, edgeColor.copy(alpha = wRectifier * 0.85f), 2.2f)
            // Diode junction marker midpoint
            val mid = project(Vec3((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f, (a.z + b.z) * 0.5f))
            drawCircle(
                color = PureWhite.copy(alpha = wRectifier * 0.9f),
                radius = 4.2f,
                center = mid
            )
        }

        // Oscillating AC charge stream entering left of 1N4007 bridge (#52a8ff)
        for (k in 0 until 8) {
            val t = ((timeSec * 0.75f + k / 8f + p * 2f) % 1f)
            val px = -1.55f + t * (leftNode.x + 1.55f)
            val py = bridgeCenter.y + sin(t * 14f + timeSec * 8f) * 0.16f
            drawCircle(
                color = AccentBlue.copy(alpha = wRectifier * (0.25f + 0.75f * t)),
                radius = 3.2f,
                center = project(Vec3(px, py, 0f))
            )
        }

        // Laminar Rectified DC pulses flowing from bridge into 3D Cylindrical 100 µF Capacitor Bank (#62c073)
        val capCenter = Vec3(0.88f, -0.18f, 0f)
        drawEdge3D(rightNode, Vec3(capCenter.x - 0.34f, capCenter.y, 0f), AccentGreen.copy(alpha = wRectifier * 0.65f), 1.8f)

        for (k in 0 until 6) {
            val t = ((timeSec * 0.9f + k / 6f) % 1f)
            val px = lerpF(rightNode.x, capCenter.x - 0.34f, t)
            drawCircle(
                color = AccentGreen.copy(alpha = wRectifier),
                radius = 3.4f,
                center = project(Vec3(px, capCenter.y, 0f))
            )
        }

        // 3D Wireframe Cylindrical 100 µF Capacitor Bank with rising voltage rings
        val capRadius = 0.34f
        val capHeight = 0.88f
        val ringLevels = 7
        val chargeFillLevel = smoothStep(0.60f, 0.86f, p)
        for (lv in 0..ringLevels) {
            val frac = lv.toFloat() / ringLevels.toFloat()
            val ringY = capCenter.y + capHeight * 0.5f - frac * capHeight
            val isCharged = frac <= chargeFillLevel
            val ringColor = if (isCharged) {
                AccentGreen.copy(alpha = wRectifier * 0.88f)
            } else {
                PureWhite.copy(alpha = wRectifier * 0.22f)
            }
            val segments = 18
            val path = Path()
            for (s in 0..segments) {
                val angle = (s.toFloat() / segments) * 2f * PI.toFloat()
                val pt = project(
                    Vec3(
                        capCenter.x + cos(angle) * capRadius,
                        ringY,
                        capCenter.z + sin(angle) * capRadius
                    )
                )
                if (s == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            drawPath(path = path, color = ringColor, style = Stroke(width = if (isCharged) 1.8f else 1f))
        }
    }

    // =========================================================================
    // LAYER E: Act 05 — Arduino Uno R3 Controller Die & Closed-Loop Telemetry
    // =========================================================================
    if (wArduino > 0.02f) {
        val boardY = -0.34f
        val bw = 0.72f
        val bd = 0.48f
        val corners = listOf(
            Vec3(-bw, boardY, -bd),
            Vec3(bw, boardY, -bd),
            Vec3(bw, boardY, bd),
            Vec3(-bw, boardY, bd)
        )
        for (i in 0 until 4) {
            drawEdge3D(corners[i], corners[(i + 1) % 4], AccentBlue.copy(alpha = wArduino * 0.85f), 2f)
        }
        // ATmega328P central silicon die
        val dieW = 0.34f
        val dieD = 0.16f
        val dieCorners = listOf(
            Vec3(-dieW, boardY - 0.04f, -dieD),
            Vec3(dieW, boardY - 0.04f, -dieD),
            Vec3(dieW, boardY - 0.04f, dieD),
            Vec3(-dieW, boardY - 0.04f, dieD)
        )
        for (i in 0 until 4) {
            drawEdge3D(dieCorners[i], dieCorners[(i + 1) % 4], AccentGreen.copy(alpha = wArduino * 0.95f), 2.2f)
        }

        // Animated ADC & GPIO Pin Bus Lines dropping down to the floor array & laser nodes
        val pinXs = listOf(-0.52f, -0.18f, 0.18f, 0.52f)
        pinXs.forEachIndexed { idx, px ->
            val topPin = Vec3(px, boardY, bd)
            val botTarget = Vec3(px * 1.45f, 0.42f, 0.38f)
            val lineTone = if (idx == 3 && breachActive) AlertOffWhite else if (idx % 2 == 0) AccentBlue else AccentGreen
            drawEdge3D(topPin, botTarget, lineTone.copy(alpha = wArduino * 0.42f), 1.2f)

            val pulseT = ((timeSec * 1.15f + idx * 0.25f) % 1f)
            val packetPt = project(
                Vec3(
                    lerpF(topPin.x, botTarget.x, pulseT),
                    lerpF(topPin.y, botTarget.y, pulseT),
                    lerpF(topPin.z, botTarget.z, pulseT)
                )
            )
            drawCircle(
                color = lineTone.copy(alpha = wArduino),
                radius = 3.2f,
                center = packetPt
            )
        }
    }
}

private fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun smoothBell(x: Float, start: Float, end: Float): Float {
    val mid = (start + end) * 0.5f
    return smoothStep(start, mid, x) * (1f - smoothStep(mid, end, x))
}

private fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t
