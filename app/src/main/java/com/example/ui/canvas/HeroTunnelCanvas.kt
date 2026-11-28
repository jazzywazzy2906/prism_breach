package com.example.ui.canvas

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AlertOffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class HeroShockwave(
    val normX: Float,
    val normY: Float,
    val bornSec: Float,
    val isGreen: Boolean
)

/**
 * Interactive 3D vanishing-point architectural hardware canvas for the Hero section.
 * Touch or drag to shift 3D perspective parallax and fire live kinetic ripples across the 30 discs.
 */
@Composable
fun HeroTunnelCanvas(
    activeDiscCount: Int,
    activeMat: Int,
    breachActive: Boolean,
    stepEventNonce: Int,
    onCanvasFootstepTap: (matIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var timeSec by remember { mutableFloatStateOf(0f) }
    var targetParallaxX by remember { mutableFloatStateOf(0f) }
    var targetParallaxY by remember { mutableFloatStateOf(0f) }

    val parallaxX by animateFloatAsState(
        targetValue = targetParallaxX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 120f),
        label = "hero_px"
    )
    val parallaxY by animateFloatAsState(
        targetValue = targetParallaxY,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 120f),
        label = "hero_py"
    )

    val shockwaves = remember { mutableStateListOf<HeroShockwave>() }
    val discEnergies = remember { FloatArray(30) }

    // Continuous 60fps clock
    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                timeSec = (now - startNanos) / 1_000_000_000f
                for (i in 0 until 30) {
                    if (discEnergies[i] > 0.004f) {
                        discEnergies[i] *= 0.945f
                    } else {
                        discEnergies[i] = 0f
                    }
                }
                val expired = shockwaves.filter { (timeSec - it.bornSec) > 1.8f }
                if (expired.isNotEmpty()) {
                    shockwaves.removeAll(expired.toSet())
                }
            }
        }
    }

    // Trigger disc illumination & shockwave whenever a footstep event occurs globally
    LaunchedEffect(stepEventNonce) {
        if (stepEventNonce > 0) {
            val startIdx = if (activeMat == 0) 0 else 15
            for (i in 0 until activeDiscCount.coerceIn(1, 30)) {
                discEnergies[(startIdx + i) % 30] = 1f
            }
            shockwaves.add(
                HeroShockwave(
                    normX = if (activeMat == 0) 0.42f else 0.58f,
                    normY = 0.54f,
                    bornSec = timeSec,
                    isGreen = activeMat == 0
                )
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Interactive 3D piezoelectric laser security corridor digital art"
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    targetParallaxX = (nx - 0.5f) * 2f
                    targetParallaxY = (ny - 0.5f) * 2f
                    shockwaves.add(HeroShockwave(nx, ny, timeSec, isGreen = nx < 0.5f))
                    onCanvasFootstepTap(if (nx < 0.5f) 0 else 1)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        targetParallaxX *= 0.35f
                        targetParallaxY *= 0.35f
                    },
                    onDrag = { change, _ ->
                        val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        targetParallaxX = (nx - 0.5f) * 2f
                        targetParallaxY = (ny - 0.5f) * 2f
                    }
                )
            }
    ) {
        val w = size.width
        val h = size.height

        drawRect(color = PureBlack, size = size)

        // Subtle atmospheric technical blueprint grid
        val gridSpacing = 44.dp.toPx()
        val gridDriftX = parallaxX * 14f
        val gridDriftY = parallaxY * 10f
        var gx = (gridDriftX % gridSpacing)
        while (gx < w) {
            drawLine(
                color = PureWhite.copy(alpha = 0.032f),
                start = Offset(gx, 0f),
                end = Offset(gx, h),
                strokeWidth = 1f
            )
            gx += gridSpacing
        }
        var gy = (gridDriftY % gridSpacing)
        while (gy < h) {
            drawLine(
                color = PureWhite.copy(alpha = 0.032f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
            gy += gridSpacing
        }

        // 3D Vanishing-Point Corridor Geometry (5.0m depth x 1.25m width x 3.0m height)
        val vpX = w * (0.52f + parallaxX * 0.085f + sin(timeSec * 0.42f) * 0.015f)
        val vpY = h * (0.35f + parallaxY * 0.055f + cos(timeSec * 0.35f) * 0.01f)

        val outerHalfW = w * 0.58f
        val outerTop = h * 0.02f
        val outerBottom = h * 0.88f

        val innerHalfW = w * 0.14f
        val innerTop = vpY - h * 0.11f
        val innerBottom = vpY + h * 0.13f

        // 4 Perspective Corner Rails receding into the corridor
        val corners = listOf(
            Pair(Offset(vpX - outerHalfW, outerTop), Offset(vpX - innerHalfW, innerTop)),
            Pair(Offset(vpX + outerHalfW, outerTop), Offset(vpX + innerHalfW, innerTop)),
            Pair(Offset(vpX - outerHalfW, outerBottom), Offset(vpX - innerHalfW, innerBottom)),
            Pair(Offset(vpX + outerHalfW, outerBottom), Offset(vpX + innerHalfW, innerBottom))
        )
        corners.forEach { (start, end) ->
            drawLine(
                color = PureWhite.copy(alpha = 0.14f),
                start = start,
                end = end,
                strokeWidth = 1.2f
            )
        }

        // Architectural depth frames along the 5m corridor axis
        val ribCount = 8
        for (i in 0..ribCount) {
            val rawT = i.toFloat() / ribCount.toFloat()
            val perspT = rawT * rawT // exponential perspective spacing
            val lx = lerp(vpX - innerHalfW, vpX - outerHalfW, perspT)
            val rx = lerp(vpX + innerHalfW, vpX + outerHalfW, perspT)
            val ty = lerp(innerTop, outerTop, perspT)
            val by = lerp(innerBottom, outerBottom, perspT)

            val ribAlpha = 0.05f + 0.13f * perspT
            drawRect(
                color = PureWhite.copy(alpha = ribAlpha),
                topLeft = Offset(lx, ty),
                size = Size(rx - lx, by - ty),
                style = Stroke(width = 1f)
            )
        }

        // Floor perspective center seam separating Mat A & Mat B
        drawLine(
            color = AccentBlue.copy(alpha = 0.25f),
            start = Offset(vpX, innerBottom),
            end = Offset(vpX, outerBottom),
            strokeWidth = 1.2f
        )

        // 30 Piezoelectric 34mm Ceramic Discs projected onto the 3D corridor floor (6 rows x 5 cols)
        val rows = 6
        val cols = 5
        for (r in 0 until rows) {
            val depthFrac = (r + 0.55f) / rows.toFloat()
            val perspZ = 0.16f + 0.80f * (depthFrac * depthFrac)
            val rowY = lerp(innerBottom, outerBottom, perspZ)
            val rowLeft = lerp(vpX - innerHalfW, vpX - outerHalfW, perspZ)
            val rowRight = lerp(vpX + innerHalfW, vpX + outerHalfW, perspZ)
            val rowSpan = rowRight - rowLeft

            for (c in 0 until cols) {
                val discIdx = r * cols + c
                val u = (c + 0.5f) / cols.toFloat()
                val dx = rowLeft + rowSpan * (0.12f + 0.76f * u)

                // Ambient harmonic travelling wave + active step energy
                val waveGlow = (0.5f + 0.5f * sin(timeSec * 2.2f - r * 0.75f + c * 0.4f)) * 0.26f
                val energy = (discEnergies[discIdx] + waveGlow).coerceIn(0f, 1f)
                val rxRadius = (4.5f + 10.5f * perspZ) * (1f + discEnergies[discIdx] * 0.22f)
                val ryRadius = rxRadius * 0.34f

                // Outer brass-piezo ring ellipse
                val ringColor = if (discEnergies[discIdx] > 0.15f) {
                    AccentGreen.copy(alpha = 0.35f + energy * 0.65f)
                } else {
                    AccentBlue.copy(alpha = 0.16f + energy * 0.42f)
                }
                drawOval(
                    color = ringColor,
                    topLeft = Offset(dx - rxRadius, rowY - ryRadius),
                    size = Size(rxRadius * 2f, ryRadius * 2f),
                    style = Stroke(width = if (discEnergies[discIdx] > 0.15f) 1.8f else 1f)
                )

                // Inner glowing ceramic core
                if (energy > 0.12f) {
                    drawOval(
                        color = if (discEnergies[discIdx] > 0.2f) {
                            AccentGreen.copy(alpha = energy * 0.42f)
                        } else {
                            AccentBlue.copy(alpha = energy * 0.22f)
                        },
                        topLeft = Offset(dx - rxRadius * 0.52f, rowY - ryRadius * 0.52f),
                        size = Size(rxRadius * 1.04f, ryRadius * 1.04f)
                    )
                }
            }
        }

        // Dual Crisscrossing Optical Laser-LDR Security Beams
        drawLaserBeam(
            start = Offset(lerp(vpX - innerHalfW, vpX - outerHalfW, 0.35f), lerp(innerTop, outerTop, 0.22f) + h * 0.08f),
            end = Offset(lerp(vpX + innerHalfW, vpX + outerHalfW, 0.72f), lerp(innerBottom, outerBottom, 0.52f)),
            timeSec = timeSec,
            breached = breachActive,
            phaseOffset = 0f
        )
        drawLaserBeam(
            start = Offset(lerp(vpX + innerHalfW, vpX + outerHalfW, 0.28f), lerp(innerTop, outerTop, 0.30f) + h * 0.11f),
            end = Offset(lerp(vpX - innerHalfW, vpX - outerHalfW, 0.78f), lerp(innerBottom, outerBottom, 0.68f)),
            timeSec = timeSec,
            breached = false,
            phaseOffset = 2.1f
        )

        // Kinetic Footstep Shockwave Ripples
        shockwaves.forEach { wave ->
            val age = (timeSec - wave.bornSec).coerceAtLeast(0f)
            val progress = (age / 1.8f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
            val center = Offset(wave.normX * w, wave.normY * h)
            val maxR = w * 0.48f
            val r = 12f + eased * maxR
            val alpha = (1f - progress) * 0.75f
            val ringCol = if (wave.isGreen) AccentGreen else AccentBlue

            drawOval(
                color = ringCol.copy(alpha = alpha),
                topLeft = Offset(center.x - r, center.y - r * 0.42f),
                size = Size(r * 2f, r * 0.84f),
                style = Stroke(width = 1.6f * (1f - progress * 0.5f))
            )
            drawOval(
                color = PureWhite.copy(alpha = alpha * 0.35f),
                topLeft = Offset(center.x - r * 0.65f, center.y - r * 0.27f),
                size = Size(r * 1.3f, r * 0.54f),
                style = Stroke(width = 1f)
            )
        }

        // Top radial darken for header legibility
        drawRect(
            brush = Brush.verticalGradient(
                0f to PureBlack.copy(alpha = 0.82f),
                0.24f to Color.Transparent
            ),
            size = size
        )

        // Exact specified bottom scrim: linear-gradient(to top, rgba(0,0,0,0.76) 0%, rgba(0,0,0,0) 93.785%)
        drawRect(
            brush = Brush.verticalGradient(
                0.062f to Color.Transparent,
                0.68f to PureBlack.copy(alpha = 0.48f),
                1.0f to PureBlack.copy(alpha = 0.90f)
            ),
            size = size
        )
    }
}

private fun DrawScope.drawLaserBeam(
    start: Offset,
    end: Offset,
    timeSec: Float,
    breached: Boolean,
    phaseOffset: Float
) {
    val flicker = if (breached) {
        0.55f + 0.45f * sin(timeSec * 28f)
    } else {
        0.65f + 0.25f * sin(timeSec * 3.6f + phaseOffset)
    }
    val actualEnd = if (breached) {
        Offset(lerp(start.x, end.x, 0.48f), lerp(start.y, end.y, 0.48f))
    } else {
        end
    }
    val beamColor = if (breached) AlertOffWhite else AccentBlue

    // Outer optical glow halo
    drawLine(
        color = beamColor.copy(alpha = 0.16f * flicker),
        start = start,
        end = actualEnd,
        strokeWidth = 10f,
        cap = StrokeCap.Round
    )
    // Core precision laser ray
    drawLine(
        color = beamColor.copy(alpha = 0.85f * flicker),
        start = start,
        end = actualEnd,
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    // Emitter node
    drawCircle(
        color = beamColor,
        radius = 4f,
        center = start
    )
    // Receiver / Interruption spark node
    drawCircle(
        color = if (breached) AlertOffWhite else AccentGreen,
        radius = if (breached) 5.5f else 3.5f,
        center = actualEnd
    )

    // Animated micro-photons travelling down the beam
    val photonCount = 5
    for (p in 0 until photonCount) {
        val t = ((timeSec * 0.45f + p.toFloat() / photonCount + phaseOffset * 0.1f) % 1f)
        val px = lerp(start.x, actualEnd.x, t)
        val py = lerp(start.y, actualEnd.y, t)
        drawCircle(
            color = PureWhite.copy(alpha = (1f - t) * 0.72f),
            radius = 1.8f,
            center = Offset(px, py)
        )
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
