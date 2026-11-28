package com.example.ui.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DiffLineType
import com.example.model.MetricCellData
import com.example.model.PiezoStaticCatalog
import com.example.model.TelemetryTone
import com.example.ui.components.HardwareCard
import com.example.ui.components.SectionHeaderBlock
import com.example.ui.components.StatusPillChip
import com.example.ui.components.toColor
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
import com.example.ui.theme.SubTextWhite
import com.example.ui.theme.SubtleBorder

/**
 * Section C: 4-Column Border-Connected Metrics Grid
 * Seamless 1dp ring-border grid adapting cleanly from 2x2 on phones to 4-column on tablets.
 */
@Composable
fun BorderConnectedMetricsGrid(modifier: Modifier = Modifier) {
    val metrics = PiezoStaticCatalog.coreMetrics
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(PureBlack)
            .border(1.dp, RingBorder)
    ) {
        val isWide = maxWidth >= 680.dp
        if (isWide) {
            Row(modifier = Modifier.fillMaxWidth()) {
                metrics.forEachIndexed { index, item ->
                    MetricCellCard(item = item, modifier = Modifier.weight(1f))
                    if (index < metrics.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(152.dp)
                                .background(RingBorder)
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricCellCard(item = metrics[0], modifier = Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).height(146.dp).background(RingBorder))
                    MetricCellCard(item = metrics[1], modifier = Modifier.weight(1f))
                }
                HorizontalDivider(thickness = 1.dp, color = RingBorder)
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricCellCard(item = metrics[2], modifier = Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).height(146.dp).background(RingBorder))
                    MetricCellCard(item = metrics[3], modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MetricCellCard(
    item: MetricCellData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(PureBlack)
            .padding(horizontal = 20.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = item.value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                letterSpacing = (-2.6).sp,
                color = PureWhite
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = item.unit,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                color = AccentBlue,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Text(
            text = item.description,
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = MutedLabel
        )
    }
}

/**
 * Section F: 3-Column Bento Architecture Grid
 */
@Composable
fun ArchitectureBentoSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SectionHeaderBlock(
            kicker = stringResource(R.string.section_arch_kicker),
            title = stringResource(R.string.section_arch_title),
            dotTone = TelemetryTone.BLUE
        )

        StatusPillChip(label = "CORRIDOR: 5m × 1.25m × 3m", mutedText = true)

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 820.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FloorMatArrayCard(modifier = Modifier.weight(1f))
                    EnergyConversionCard(modifier = Modifier.weight(1f))
                    FirmwareDiffCard(modifier = Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FloorMatArrayCard()
                    EnergyConversionCard()
                    FirmwareDiffCard()
                }
            }
        }
    }
}

@Composable
private fun FloorMatArrayCard(modifier: Modifier = Modifier) {
    HardwareCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BentoCardTitleBlock(
                tag = "SUBSYSTEM 01 // TRANSDUCER FLOOR",
                title = "Floor Mat Array & Cushioning",
                subtitle = "Dual modular walking mats engineered with sustainable substrates and protective elastomer air-cushioning."
            )
            HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
            Column {
                PiezoStaticCatalog.subsystems.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = row.name,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = PureWhite
                            )
                            Text(
                                text = row.spec,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MutedLabel
                            )
                        }
                        StatusPillChip(label = row.statusLabel, tone = row.tone)
                    }
                    if (idx < PiezoStaticCatalog.subsystems.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
                    }
                }
            }
        }
    }
}

@Composable
private fun EnergyConversionCard(modifier: Modifier = Modifier) {
    HardwareCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BentoCardTitleBlock(
                tag = "SUBSYSTEM 02 // POWER CONDITIONING",
                title = "Energy Conversion & Load Distribution",
                subtitle = "Stage-by-stage voltage budget across the 1N4007 full-wave bridge rectifier, storage capacitor bank, and LED load."
            )
            HorizontalDivider(thickness = 1.dp, color = SubtleBorder)

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PiezoStaticCatalog.energyBars.forEach { bar ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = bar.title,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = PureWhite
                            )
                            Text(
                                text = bar.stat,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MutedLabel
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .background(ChipSurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(bar.fraction)
                                    .height(10.dp)
                                    .background(bar.tone.toColor())
                            )
                        }
                    }
                }
            }

            // Combined Stage Stacked Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .border(1.dp, SubtleBorder)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "COMBINED STAGE RATIO",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MutedLabel
                    )
                    Text(
                        text = "63.2% NET RECTIFIED",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = AccentGreen
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(ChipSurface),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(modifier = Modifier.weight(0.526f).height(14.dp).background(AccentGreen))
                    Box(modifier = Modifier.weight(0.106f).height(14.dp).background(AccentBlue))
                    Box(modifier = Modifier.weight(0.368f).height(14.dp).background(MutedLabel))
                }
            }
        }
    }
}

@Composable
private fun FirmwareDiffCard(modifier: Modifier = Modifier) {
    HardwareCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BentoCardTitleBlock(
                tag = "SUBSYSTEM 03 // EMBEDDED LOGIC",
                title = "Arduino Uno R3 Firmware Diff",
                subtitle = "Deterministic loop polling analog piezo harvest events alongside dual Laser-LDR security interrupts."
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .border(1.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElevatedCard)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "src/piezo_maze_uno_r3.ino",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MutedLabel
                    )
                    Text(
                        text = "+7 / ~3",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = AccentGreen
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    PiezoStaticCatalog.firmwareDiff.forEach { line ->
                        val sideColor = when (line.type) {
                            DiffLineType.ADDED -> AccentGreen
                            DiffLineType.MODIFIED -> AccentBlue
                            DiffLineType.CONTEXT -> Color.Transparent
                        }
                        val bgColor = when (line.type) {
                            DiffLineType.ADDED -> AccentGreen.copy(alpha = 0.08f)
                            DiffLineType.MODIFIED -> AccentBlue.copy(alpha = 0.08f)
                            DiffLineType.CONTEXT -> Color.Transparent
                        }
                        val sigil = when (line.type) {
                            DiffLineType.ADDED -> "+"
                            DiffLineType.MODIFIED -> "~"
                            DiffLineType.CONTEXT -> " "
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgColor)
                                .drawBehind {
                                    if (sideColor != Color.Transparent) {
                                        drawRect(
                                            color = sideColor,
                                            topLeft = Offset.Zero,
                                            size = Size(2.dp.toPx(), size.height)
                                        )
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = line.lineNumber.toString(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                color = MutedLabel.copy(alpha = 0.55f),
                                modifier = Modifier.width(18.dp)
                            )
                            Text(
                                text = sigil,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (sideColor == Color.Transparent) MutedLabel else sideColor
                            )
                            Text(
                                text = line.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (line.type == DiffLineType.CONTEXT) MutedLabel else PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoCardTitleBlock(tag: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = tag,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            letterSpacing = 0.7.sp,
            color = MutedLabel
        )
        Text(
            text = title,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            letterSpacing = (-0.4).sp,
            color = PureWhite
        )
        Text(
            text = subtitle,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MutedLabel
        )
    }
}

/**
 * Section G: Hardware Bill of Materials (#bom) + Minimalist Footer
 */
@Composable
fun BomAndFooterSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SectionHeaderBlock(
            kicker = stringResource(R.string.section_bom_kicker),
            title = stringResource(R.string.section_bom_title),
            dotTone = TelemetryTone.MUTED
        )

        StatusPillChip(label = "ALL SUBSYSTEMS VERIFIED", tone = TelemetryTone.GREEN)

        HardwareCard {
            PiezoStaticCatalog.bomItems.forEachIndexed { idx, item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = item.partId,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = AccentBlue
                            )
                            Text(
                                text = "QTY ${item.qty}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = SubTextWhite
                            )
                        }
                        StatusPillChip(
                            label = item.statusLabel,
                            tone = item.tone,
                            mutedText = item.tone == TelemetryTone.MUTED
                        )
                    }
                    Text(
                        text = item.name,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = PureWhite
                    )
                    Text(
                        text = item.spec,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MutedLabel
                    )
                }
                if (idx < PiezoStaticCatalog.bomItems.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(thickness = 1.dp, color = RingBorder)

        // Minimalist Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.brand_title),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = PureWhite
            )
            Text(
                text = stringResource(R.string.footer_subtitle),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedLabel
            )
            Text(
                text = stringResource(R.string.footer_specs),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedLabel
            )
        }
    }
}
