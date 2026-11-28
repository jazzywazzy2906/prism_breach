package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.PiezoUiState
import com.example.model.TelemetryTone
import com.example.ui.canvas.HeroTunnelCanvas
import com.example.ui.canvas.ScrollMasterArtworkRunway
import com.example.ui.components.BrandEmblemIcon
import com.example.ui.components.SquareGhostButton
import com.example.ui.components.SquarePrimaryButton
import com.example.ui.components.StatusDot
import com.example.ui.components.StatusPillChip
import com.example.ui.sections.ArchitectureBentoSection
import com.example.ui.sections.BomAndFooterSection
import com.example.ui.sections.BorderConnectedMetricsGrid
import com.example.ui.sections.CalculatorSection
import com.example.ui.sections.TelemetryTraceSection
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingBorder
import com.example.ui.theme.SubTextWhite
import com.example.viewmodel.PiezoViewModel
import kotlinx.coroutines.launch

@Composable
fun PiezoGridApp(
    viewModel: PiezoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var menuOpen by remember { mutableStateOf(false) }

    // Section Y anchors for smooth jump navigation
    var sequenceY by remember { mutableFloatStateOf(0f) }
    var calculatorY by remember { mutableFloatStateOf(0f) }
    var telemetryY by remember { mutableFloatStateOf(0f) }
    var architectureY by remember { mutableFloatStateOf(0f) }
    var bomY by remember { mutableFloatStateOf(0f) }

    val globalScrollFraction by remember {
        derivedStateOf {
            val max = scrollState.maxValue.coerceAtLeast(1)
            (scrollState.value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        }
    }

    fun jumpTo(targetY: Float) {
        menuOpen = false
        coroutineScope.launch {
            scrollState.animateScrollTo(targetY.toInt().coerceAtLeast(0))
        }
    }

    // BackHandler for full-screen mobile navigation overlay
    BackHandler(enabled = menuOpen) {
        menuOpen = false
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        val viewportHeight = maxHeight
        val isWideViewport = maxWidth >= 820.dp

        // Main Continuous Scrollable Hardware Telemetry & Digital Art Experience
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(PureBlack)
                .navigationBarsPadding()
        ) {
            // =================================================================
            // B. HERO SECTION (100svh Interactive 3D Laser Corridor Canvas)
            // =================================================================
            HeroSection(
                uiState = uiState,
                viewportHeight = viewportHeight,
                isWideViewport = isWideViewport,
                onOpenMenu = { menuOpen = true },
                onSimulateStep = { mat -> viewModel.simulateFootstep(mat) },
                onToggleBreach = { viewModel.toggleLaserBreach() },
                onJumpSequence = { jumpTo(sequenceY) },
                onJumpCalculator = { jumpTo(calculatorY) },
                onJumpTelemetry = { jumpTo(telemetryY) },
                onJumpArchitecture = { jumpTo(architectureY) },
                onJumpBom = { jumpTo(bomY) }
            )

            // =================================================================
            // C. 4-COLUMN BORDER-CONNECTED METRICS GRID
            // =================================================================
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                BorderConnectedMetricsGrid(
                    modifier = Modifier.widthIn(max = 1280.dp)
                )
            }

            // =================================================================
            // CONTINUOUS SCROLL-SCRUBBED DIGITAL ART MASTER SEQUENCE
            // =================================================================
            ScrollMasterArtworkRunway(
                parentScrollState = scrollState,
                viewportHeightDp = viewportHeight,
                activeDiscCount = uiState.activeDiscs,
                peakCurrentUa = uiState.physics.peakCurrentUa,
                breachActive = uiState.breachActive,
                stepEventNonce = uiState.stepEventNonce,
                onArtworkFootstepTap = { viewModel.simulateFootstep() },
                onRunwayTopMeasured = { sequenceY = it }
            )

            // =================================================================
            // D. INTERACTIVE CURRENT & POWER CALCULATOR (#calculator)
            // =================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { calculatorY = it.positionInParent().y },
                contentAlignment = Alignment.Center
            ) {
                CalculatorSection(
                    uiState = uiState,
                    onDiscCountChanged = viewModel::onDiscCountChanged,
                    onToggleSingleDisc = viewModel::onToggleSingleDisc,
                    onCadenceChanged = viewModel::onCadenceChanged,
                    onForceProfileSelected = viewModel::onForceProfileSelected,
                    onDailyVisitorsChanged = viewModel::onDailyVisitorsChanged,
                    onResetCalculator = viewModel::resetCalculator,
                    modifier = Modifier.widthIn(max = 1280.dp)
                )
            }

            HorizontalDivider(thickness = 1.dp, color = RingBorder)

            // =================================================================
            // E. HARDWARE SIGNAL & EVENT STREAM TABLE (#telemetry)
            // =================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { telemetryY = it.positionInParent().y },
                contentAlignment = Alignment.Center
            ) {
                TelemetryTraceSection(
                    uiState = uiState,
                    onSelectEvent = viewModel::selectTraceEvent,
                    onCaptureFootstep = { viewModel.simulateFootstep() },
                    onToggleBreach = viewModel::toggleLaserBreach,
                    onReplaySweep = viewModel::replayTraceWaterfall,
                    modifier = Modifier.widthIn(max = 1280.dp)
                )
            }

            HorizontalDivider(thickness = 1.dp, color = RingBorder)

            // =================================================================
            // F. 3-COLUMN BENTO ARCHITECTURE GRID (#architecture)
            // =================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { architectureY = it.positionInParent().y },
                contentAlignment = Alignment.Center
            ) {
                ArchitectureBentoSection(
                    modifier = Modifier.widthIn(max = 1280.dp)
                )
            }

            HorizontalDivider(thickness = 1.dp, color = RingBorder)

            // =================================================================
            // G. HARDWARE BILL OF MATERIALS (#bom) & FOOTER
            // =================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { bomY = it.positionInParent().y },
                contentAlignment = Alignment.Center
            ) {
                BomAndFooterSection(
                    modifier = Modifier.widthIn(max = 1280.dp)
                )
            }
        }

        // Global Top Scroll Progress Hairline (2dp #52a8ff -> #62c073)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(2.dp)
                .align(Alignment.TopStart)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(globalScrollFraction)
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(AccentBlue, AccentGreen)))
            )
        }

        // Floating Live Step / Breach Telemetry Toast
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            uiState.toastMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .background(ElevatedCard.copy(alpha = 0.96f))
                        .border(1.dp, AccentBlue)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusDot(tone = TelemetryTone.BLUE, pulsing = true)
                    Text(
                        text = msg,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = PureWhite
                    )
                }
            }
        }

        // Full-Screen Mobile Navigation Drawer Overlay
        AnimatedVisibility(
            visible = menuOpen,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize()
        ) {
            MobileNavigationOverlay(
                onClose = { menuOpen = false },
                onSimulateStep = {
                    menuOpen = false
                    viewModel.simulateFootstep()
                },
                onSelectSequence = { jumpTo(sequenceY) },
                onSelectCalculator = { jumpTo(calculatorY) },
                onSelectTelemetry = { jumpTo(telemetryY) },
                onSelectArchitecture = { jumpTo(architectureY) },
                onSelectBom = { jumpTo(bomY) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSection(
    uiState: PiezoUiState,
    viewportHeight: androidx.compose.ui.unit.Dp,
    isWideViewport: Boolean,
    onOpenMenu: () -> Unit,
    onSimulateStep: (Int?) -> Unit,
    onToggleBreach: () -> Unit,
    onJumpSequence: () -> Unit,
    onJumpCalculator: () -> Unit,
    onJumpTelemetry: () -> Unit,
    onJumpArchitecture: () -> Unit,
    onJumpBom: () -> Unit
) {
    val heroHeight = viewportHeight.coerceIn(640.dp, 900.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .background(PureBlack)
    ) {
        // 1. Interactive 3D Laser Security Corridor Canvas
        HeroTunnelCanvas(
            activeDiscCount = uiState.activeDiscs,
            activeMat = uiState.activeMat,
            breachActive = uiState.breachActive,
            stepEventNonce = uiState.stepEventNonce,
            onCanvasFootstepTap = { matIdx -> onSimulateStep(matIdx) },
            modifier = Modifier.fillMaxSize()
        )

        // 2. A. Absolute Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = if (isWideViewport) 44.dp else 20.dp, vertical = 18.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrandEmblemIcon(
                    size = 24.dp,
                    contentDescriptionText = stringResource(R.string.cd_brand_emblem)
                )
                Text(
                    text = stringResource(R.string.brand_title),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    letterSpacing = (-0.6).sp,
                    color = PureWhite
                )
            }

            if (isWideViewport) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderNavLink(stringResource(R.string.nav_sequence), onJumpSequence)
                    HeaderNavLink(stringResource(R.string.nav_telemetry), onJumpTelemetry)
                    HeaderNavLink(stringResource(R.string.nav_calculator), onJumpCalculator)
                    HeaderNavLink(stringResource(R.string.nav_architecture), onJumpArchitecture)
                    HeaderNavLink("BOM", onJumpBom)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SquarePrimaryButton(
                    text = stringResource(R.string.cta_simulate_step),
                    onClick = { onSimulateStep(null) },
                    testTagName = "header_simulate_step_btn"
                )
                if (!isWideViewport) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier
                            .testTag("open_mobile_menu_btn")
                            .size(48.dp)
                            .background(ElevatedCard.copy(alpha = 0.85f))
                            .border(1.dp, RingBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        // 3. Bottom Editorial Hero Content Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1280.dp)
                .align(Alignment.BottomStart)
                .padding(horizontal = if (isWideViewport) 44.dp else 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPillChip(
                    label = stringResource(R.string.status_harvesting),
                    tone = TelemetryTone.GREEN,
                    pulsing = true
                )
                StatusPillChip(
                    label = if (uiState.breachActive) {
                        stringResource(R.string.status_breach_buzzer)
                    } else {
                        stringResource(R.string.status_laser_armed)
                    },
                    tone = if (uiState.breachActive) TelemetryTone.ALERT else TelemetryTone.GREEN,
                    pulsing = uiState.breachActive
                )
                StatusPillChip(
                    label = stringResource(R.string.status_adc_badge),
                    tone = TelemetryTone.BLUE,
                    mutedText = true
                )
            }

            Text(
                text = stringResource(R.string.hero_headline),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (isWideViewport) 52.sp else 32.sp,
                lineHeight = if (isWideViewport) 55.sp else 35.sp,
                letterSpacing = if (isWideViewport) (-2.6).sp else (-1.4).sp,
                color = PureWhite,
                modifier = Modifier.widthIn(max = 752.dp)
            )

            Text(
                text = stringResource(R.string.hero_subtext),
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = SubTextWhite,
                modifier = Modifier.widthIn(max = 620.dp)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                SquarePrimaryButton(
                    text = stringResource(R.string.cta_launch_estimator),
                    onClick = onJumpCalculator,
                    large = true,
                    testTagName = "hero_launch_estimator_btn"
                )
                SquareGhostButton(
                    text = if (uiState.breachActive) {
                        stringResource(R.string.cta_reset_breach)
                    } else {
                        stringResource(R.string.cta_test_breach)
                    },
                    isAlert = uiState.breachActive,
                    leadingDotTone = if (uiState.breachActive) TelemetryTone.ALERT else TelemetryTone.MUTED,
                    onClick = onToggleBreach,
                    testTagName = "hero_breach_toggle_btn"
                )
            }

            // Live Session Telemetry HUD Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElevatedCard.copy(alpha = 0.86f))
                    .border(1.dp, RingBorder)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroHudStat(
                    label = "SESSION STEPS",
                    value = uiState.sessionSteps.toString().padStart(4, '0'),
                    valueColor = PureWhite
                )
                HeroHudStat(
                    label = "LAST PULSE",
                    value = "${uiState.physics.peakCurrentUa} µA",
                    valueColor = AccentBlue
                )
                HeroHudStat(
                    label = "CAP BANK V",
                    value = "${"%.2f".format(uiState.capVoltage)} V",
                    valueColor = AccentGreen
                )
            }
        }
    }
}

@Composable
private fun HeaderNavLink(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        fontFamily = InterFontFamily,
        fontSize = 15.sp,
        color = PureWhite.copy(alpha = 0.86f),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp)
    )
}

@Composable
private fun HeroHudStat(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            letterSpacing = 0.7.sp,
            color = MutedLabel
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = valueColor
        )
    }
}

@Composable
private fun MobileNavigationOverlay(
    onClose: () -> Unit,
    onSimulateStep: () -> Unit,
    onSelectSequence: () -> Unit,
    onSelectCalculator: () -> Unit,
    onSelectTelemetry: () -> Unit,
    onSelectArchitecture: () -> Unit,
    onSelectBom: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrandEmblemIcon(size = 24.dp)
                Text(
                    text = stringResource(R.string.brand_title),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 19.sp,
                    color = PureWhite
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .testTag("close_mobile_menu_btn")
                    .size(48.dp)
                    .background(ElevatedCard)
                    .border(1.dp, RingBorder)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_close_menu),
                    tint = PureWhite
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MobileNavRow("Scroll Sequence", "00", onSelectSequence)
            MobileNavRow("Yield Calculator", "01", onSelectCalculator)
            MobileNavRow("Signal Telemetry", "02", onSelectTelemetry)
            MobileNavRow("Architecture", "03", onSelectArchitecture)
            MobileNavRow("Hardware BOM", "04", onSelectBom)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SquarePrimaryButton(
                text = stringResource(R.string.cta_simulate_step),
                onClick = onSimulateStep,
                large = true,
                testTagName = "drawer_simulate_step_btn",
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "CORRIDOR: 5.0m × 1.25m × 3.0m // UNO_R3",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedLabel
            )
        }
    }
}

@Composable
private fun MobileNavRow(label: String, indexCode: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 26.sp,
                letterSpacing = (-0.8).sp,
                color = PureWhite
            )
            Text(
                text = indexCode,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                color = AccentBlue
            )
        }
        HorizontalDivider(thickness = 1.dp, color = RingBorder)
    }
}
