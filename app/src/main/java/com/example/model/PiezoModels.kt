package com.example.model

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

enum class ForceProfile(val microAmpsPerDisc: Int, val label: String, val shortLabel: String) {
    LIGHT_WALK(18, "Light Walk", "Light"),
    NORMAL_STEP(35, "Normal Step", "Normal"),
    HEAVY_STOMP(50, "Heavy Stomp", "Stomp")
}

enum class TelemetryTone {
    GREEN, BLUE, MUTED, ALERT
}

data class PhysicsOutput(
    val peakCurrentUa: Int,
    val peakCurrentMa: Double,
    val utilizationPct: Double,
    val stepsPerSec: Double,
    val dutyCycle: Double,
    val sustainedAvgUa: Double,
    val powerBurstMw: Double,
    val energyPerStepMj: Double,
    val cyclesTo33V: Int,
    val cyclesTo50V: Int,
    val totalDailySteps: Int,
    val dailyEnergyJoules: Double,
    val dailyMah: Double,
    val ledRuntimeSec: Double,
    val regimeLabel: String
)

data class HardwareSpanEvent(
    val id: String,
    val spanName: String,
    val subtitle: String,
    val startMs: Int,
    val durationMs: Int,
    val tone: TelemetryTone,
    val pin: String,
    val signalReadout: String,
    val statusLabel: String,
    val isBreach: Boolean = false
)

data class ScrollActInfo(
    val index: Int,
    val pillLabel: String,
    val stageTag: String,
    val title: String,
    val description: String,
    val metricLeft: String,
    val metricMid: String,
    val metricRight: String,
    val targetProgress: Float
)

data class MetricCellData(
    val value: String,
    val unit: String,
    val description: String
)

data class SubsystemSpec(
    val name: String,
    val spec: String,
    val statusLabel: String,
    val tone: TelemetryTone
)

data class EnergyBarSpec(
    val title: String,
    val stat: String,
    val fraction: Float,
    val tone: TelemetryTone
)

enum class DiffLineType { CONTEXT, ADDED, MODIFIED }

data class FirmwareDiffLine(
    val lineNumber: Int,
    val type: DiffLineType,
    val code: String
)

data class BomComponent(
    val partId: String,
    val name: String,
    val qty: String,
    val spec: String,
    val statusLabel: String,
    val tone: TelemetryTone
)

data class PiezoUiState(
    val activeDiscs: Int = 6,
    val struckDiscIndices: Set<Int> = setOf(0, 1, 2, 5, 6, 7),
    val cadence: Int = 60,
    val forceProfile: ForceProfile = ForceProfile.NORMAL_STEP,
    val dailyVisitors: Int = 150,
    val sessionSteps: Int = 14,
    val capVoltage: Double = 2.42,
    val breachActive: Boolean = false,
    val traceHexCounter: Int = 0x8F,
    val activeMat: Int = 0, // 0 = Mat A, 1 = Mat B
    val selectedEventId: String = "EVT_01_MAT_A_STEP",
    val isReplayingTrace: Boolean = false,
    val replayTimeMs: Float = -1f,
    val stepEventNonce: Int = 0,
    val toastMessage: String? = null,
    val physics: PhysicsOutput = PiezoPhysicsEngine.compute(6, 60, ForceProfile.NORMAL_STEP, 150),
    val traceEvents: List<HardwareSpanEvent> = emptyList()
)

object PiezoPhysicsEngine {
    const val PULSE_DURATION_SEC = 0.05 // 50 ms mechanical pulse
    const val V_RAW_PEAK = 3.8          // Raw piezo voltage peak (V)
    const val V_BRIDGE_DROP = 1.4       // 1N4007 4-diode full-bridge forward drop (V)
    const val V_NET_DC = 2.4            // Net rectified DC into capacitor bank (V)
    const val CAP_FARADS = 100e-6       // 100 µF storage capacitor bank
    const val STEPS_PER_VISITOR = 8     // 5m corridor traversal
    const val MAX_THEORETICAL_UA = 1500 // 30 discs * 50 µA = 1.50 mA
    const val TRACE_WINDOW_MS = 1500

    fun compute(
        activeDiscs: Int,
        cadenceStepsPerMin: Int,
        forceProfile: ForceProfile,
        dailyVisitors: Int
    ): PhysicsOutput {
        val clampedDiscs = activeDiscs.coerceIn(1, 30)
        val iPeakUa = clampedDiscs * forceProfile.microAmpsPerDisc
        val iPeakMa = iPeakUa / 1000.0
        val utilPct = (iPeakUa.toDouble() / MAX_THEORETICAL_UA.toDouble()) * 100.0

        val stepsPerSec = cadenceStepsPerMin / 60.0
        val dutyCycle = min(1.0, stepsPerSec * PULSE_DURATION_SEC)
        val sustainedAvgUa = iPeakUa * dutyCycle

        val powerBurstMw = V_NET_DC * iPeakMa
        val energyStepMj = powerBurstMw * PULSE_DURATION_SEC

        val eCap33Mj = 0.5 * CAP_FARADS * (3.3 * 3.3) * 1000.0 // 0.5445 mJ
        val eCap50Mj = 0.5 * CAP_FARADS * (5.0 * 5.0) * 1000.0 // 1.2500 mJ
        val cycles33 = max(1, ceil(eCap33Mj / energyStepMj).toInt())
        val cycles50 = max(1, ceil(eCap50Mj / energyStepMj).toInt())

        val totalDailySteps = dailyVisitors * STEPS_PER_VISITOR
        val dailyEnergyJoules = (totalDailySteps * energyStepMj) / 1000.0
        val dailyChargeCoulombs = totalDailySteps * (iPeakUa * 1e-6) * PULSE_DURATION_SEC
        val dailyMah = dailyChargeCoulombs / 3.6
        val ledRuntimeSec = (dailyEnergyJoules * 1000.0) / 2.0 // 2.0 mW indicator LED

        val regimeLabel = when {
            iPeakUa >= 1000 -> "PEAK SURGE BURST"
            iPeakUa >= 300 -> "HIGH HARVEST YIELD"
            else -> "NOMINAL HARVEST"
        }

        return PhysicsOutput(
            peakCurrentUa = iPeakUa,
            peakCurrentMa = iPeakMa,
            utilizationPct = utilPct,
            stepsPerSec = stepsPerSec,
            dutyCycle = dutyCycle,
            sustainedAvgUa = sustainedAvgUa,
            powerBurstMw = powerBurstMw,
            energyPerStepMj = energyStepMj,
            cyclesTo33V = cycles33,
            cyclesTo50V = cycles50,
            totalDailySteps = totalDailySteps,
            dailyEnergyJoules = dailyEnergyJoules,
            dailyMah = dailyMah,
            ledRuntimeSec = ledRuntimeSec,
            regimeLabel = regimeLabel
        )
    }

    fun buildTraceEvents(
        physics: PhysicsOutput,
        activeMat: Int,
        capVoltage: Double,
        breachActive: Boolean
    ): List<HardwareSpanEvent> {
        val matId = if (activeMat == 0) "EVT_01_MAT_A_STEP" else "EVT_01_MAT_B_STEP"
        val matLabel = if (activeMat == 0) "Mat A (Discs 01–15)" else "Mat B (Discs 16–30)"
        val adcReading = min(1023, ((V_NET_DC / 5.0) * 1023).toInt())

        return listOf(
            HardwareSpanEvent(
                id = matId,
                spanName = "piezo.floor.compress",
                subtitle = matLabel,
                startMs = 42,
                durationMs = 50,
                tone = TelemetryTone.GREEN,
                pin = "ANALOG A0 (PRE-BRIDGE)",
                signalReadout = "${"%.2f".format(V_RAW_PEAK)} V pk / ${physics.peakCurrentUa} µA",
                statusLabel = "HARVESTING"
            ),
            HardwareSpanEvent(
                id = "EVT_02_BRIDGE_RECT",
                spanName = "rectifier.1n4007.conduct",
                subtitle = "Full-wave AC→DC (-1.4V)",
                startMs = 46,
                durationMs = 52,
                tone = TelemetryTone.BLUE,
                pin = "BRIDGE BUS (+DC)",
                signalReadout = "${"%.2f".format(V_NET_DC)} V net DC",
                statusLabel = "RECTIFIED"
            ),
            HardwareSpanEvent(
                id = "EVT_03_CAP_CHARGE",
                spanName = "storage.cap_100uf.ramp",
                subtitle = "+ΔE into storage bank",
                startMs = 64,
                durationMs = 145,
                tone = TelemetryTone.GREEN,
                pin = "CAP NODE V_STORE",
                signalReadout = "+${"%.4f".format(physics.energyPerStepMj)} mJ (${"%.2f".format(capVoltage)} V)",
                statusLabel = "CHARGING"
            ),
            HardwareSpanEvent(
                id = "EVT_04_ADC_SAMPLE",
                spanName = "uno_r3.adc.analogRead",
                subtitle = "10-bit harvest logger",
                startMs = 112,
                durationMs = 28,
                tone = TelemetryTone.BLUE,
                pin = "ATMEGA328P :: A0",
                signalReadout = "ADC $adcReading / 1023",
                statusLabel = "LOGGED"
            ),
            HardwareSpanEvent(
                id = "EVT_05_LED_PULSE",
                spanName = "load.indicator_led.flash",
                subtitle = "Visual harvest confirm",
                startMs = 185,
                durationMs = 190,
                tone = TelemetryTone.GREEN,
                pin = "LED RAIL (2.0V)",
                signalReadout = "2.0 mW pulsed indicator",
                statusLabel = "PASS"
            ),
            HardwareSpanEvent(
                id = "EVT_06_LASER_LDR_1",
                spanName = if (breachActive) "security.ldr_1.BREACH" else "security.ldr_1.poll",
                subtitle = if (breachActive) "Beam 1 interrupted (<320)" else "Beam 1 continuous (842)",
                startMs = 420,
                durationMs = if (breachActive) 380 else 120,
                tone = if (breachActive) TelemetryTone.ALERT else TelemetryTone.GREEN,
                pin = "ANALOG A1 (LDR_1)",
                signalReadout = if (breachActive) "ADC 114 :: BEAM BROKEN" else "ADC 842 :: NOMINAL",
                statusLabel = if (breachActive) "BREACH" else "ARMED",
                isBreach = breachActive
            ),
            HardwareSpanEvent(
                id = "EVT_07_LASER_LDR_2",
                spanName = "security.ldr_2.poll",
                subtitle = "Beam 2 continuous (868)",
                startMs = 690,
                durationMs = 135,
                tone = TelemetryTone.GREEN,
                pin = "ANALOG A2 (LDR_2)",
                signalReadout = "ADC 868 :: NOMINAL",
                statusLabel = "ARMED"
            ),
            HardwareSpanEvent(
                id = if (breachActive) "EVT_08_BUZZER_ALARM" else "EVT_08_BUZZER_IDLE",
                spanName = if (breachActive) "actuator.buzzer.HIGH" else "actuator.buzzer.standby",
                subtitle = if (breachActive) "5V alarm latched (D8)" else "Pin D8 LOW (silent)",
                startMs = if (breachActive) 810 else 960,
                durationMs = if (breachActive) 540 else 180,
                tone = if (breachActive) TelemetryTone.ALERT else TelemetryTone.MUTED,
                pin = "DIGITAL D8",
                signalReadout = if (breachActive) "HIGH (5.0V) :: 2.4 kHz" else "LOW (0.0V) :: IDLE",
                statusLabel = if (breachActive) "BREACH" else "STANDBY",
                isBreach = breachActive
            )
        )
    }
}

object PiezoStaticCatalog {
    val coreMetrics = listOf(
        MetricCellData("30", "discs", "34mm piezo elements wired in parallel"),
        MetricCellData("1.50", "mA", "Peak theoretical current burst (30-disc simultaneous)"),
        MetricCellData("6.25", "m²", "5m × 1.25m walk-in laser-LDR corridor footprint"),
        MetricCellData("1.4", "V", "1N4007 full-bridge forward rectification drop")
    )

    val scrollActs = listOf(
        ScrollActInfo(
            index = 0,
            pillLabel = "01 CORRIDOR",
            stageTag = "ACT 01 / 05 :: ARCHITECTURAL ENVELOPE",
            title = "5.0m × 1.25m × 3.0m Laser Security Corridor",
            description = "Scroll smoothly to fly through the sustainable cardboard-and-bamboo tunnel as dual optical laser-LDR tripwire beams ignite across the 6.25 m² walkway.",
            metricLeft = "FOOTPRINT 6.25 m²",
            metricMid = "BEAMS 2 × LASER-LDR",
            metricRight = "FRAME BAMBOO + CARDBOARD",
            targetProgress = 0.08f
        ),
        ScrollActInfo(
            index = 1,
            pillLabel = "02 FLOOR STACK",
            stageTag = "ACT 02 / 05 :: EXPLODED TRANSDUCER LAYERS",
            title = "60 GSM Bubble-Wrap Cushion & 30-Disc Array",
            description = "The walking floor explodes vertically in 3D: protective top mat, hexagonal 60 GSM elastic air-cell cushion (+42% impact survival), and 30 ceramic 34mm discs wired in 2 × 15 parallel rows.",
            metricLeft = "CUSHION 60 GSM HEX",
            metricMid = "ARRAY 2 × 15 PARALLEL",
            metricRight = "SURVIVAL +42% FLEX",
            targetProgress = 0.30f
        ),
        ScrollActInfo(
            index = 2,
            pillLabel = "03 KINETIC WAVE",
            stageTag = "ACT 03 / 05 :: MECHANICAL-TO-ELECTRICAL SURGE",
            title = "Harmonic Deflection & Micro-Charge Emission",
            description = "Each footfall compresses the parallel ceramic discs for 50 ms, generating summing AC current spikes up to 1,500 µA (1.50 mA) and launching charge carriers down the bus.",
            metricLeft = "PULSE WIDTH 50 ms",
            metricMid = "RAW PEAK 3.80 V AC",
            metricRight = "MAX BURST 1.50 mA",
            targetProgress = 0.52f
        ),
        ScrollActInfo(
            index = 3,
            pillLabel = "04 RECTIFIER",
            stageTag = "ACT 04 / 05 :: POWER CONDITIONING STAGE",
            title = "1N4007 Full-Bridge Rectifier & 100 µF Storage",
            description = "Oscillating AC bursts converge into a 4-diode 1N4007 full-bridge diamond (-1.4V forward drop), emerging as laminar 2.4V DC pulses that progressively fill the capacitor bank.",
            metricLeft = "BRIDGE 4 × 1N4007",
            metricMid = "V_NET 2.40 V DC",
            metricRight = "STORAGE 100 µF BANK",
            targetProgress = 0.74f
        ),
        ScrollActInfo(
            index = 4,
            pillLabel = "05 UNO R3 GRID",
            stageTag = "ACT 05 / 05 :: CLOSED-LOOP TELEMETRY",
            title = "Arduino Uno R3 ADC Logging & Tripwire Logic",
            description = "The ATmega328P continuously polls analog pin A0 for piezo harvest thresholds while monitoring LDR pins A1/A2—latching digital pin D8 buzzer immediately on beam breach.",
            metricLeft = "MCU ARDUINO UNO R3",
            metricMid = "ADC 10-BIT A0/A1/A2",
            metricRight = "ALARM D8 BUZZER",
            targetProgress = 0.94f
        )
    )

    val subsystems = listOf(
        SubsystemSpec("Mat 1 — Entry Zone Array", "15 × 34mm ceramic discs · Parallel bus", "PASS", TelemetryTone.GREEN),
        SubsystemSpec("Mat 2 — Exit Zone Array", "15 × 34mm ceramic discs · Parallel bus", "PASS", TelemetryTone.GREEN),
        SubsystemSpec("60 GSM Bubble-Wrap Cushioning", "+42% disc impact survival · Uniform flex", "PASS", TelemetryTone.GREEN),
        SubsystemSpec("Sustainable Maze Enclosure", "Cardboard, bamboo struts, salvaged optics", "PASS", TelemetryTone.GREEN)
    )

    val energyBars = listOf(
        EnergyBarSpec("Raw AC Piezo Burst", "3.80 V pk · 100%", 1.0f, TelemetryTone.BLUE),
        EnergyBarSpec("1N4007 Bridge Rectification Loss", "1.40 V drop · 36.8%", 0.368f, TelemetryTone.MUTED),
        EnergyBarSpec("Capacitor Bank Net Storage", "2.00 V retained · 52.6%", 0.526f, TelemetryTone.GREEN),
        EnergyBarSpec("Indicator LED Pulsed Draw", "0.40 V eq · 10.6%", 0.106f, TelemetryTone.BLUE)
    )

    val firmwareDiff = listOf(
        FirmwareDiffLine(14, DiffLineType.CONTEXT, "const int PIN_PIEZO = A0; // 1N4007 out"),
        FirmwareDiffLine(15, DiffLineType.ADDED, "const int LDR_1 = A1, LDR_2 = A2;"),
        FirmwareDiffLine(16, DiffLineType.ADDED, "const int PIN_BUZZER = 8;"),
        FirmwareDiffLine(17, DiffLineType.CONTEXT, ""),
        FirmwareDiffLine(18, DiffLineType.CONTEXT, "void loop() {"),
        FirmwareDiffLine(19, DiffLineType.MODIFIED, "  int vPiezo = analogRead(PIN_PIEZO);"),
        FirmwareDiffLine(20, DiffLineType.ADDED, "  if (vPiezo > PIEZO_THRESH_ADC) {"),
        FirmwareDiffLine(21, DiffLineType.MODIFIED, "    logFootstepEvent(vPiezo, millis());"),
        FirmwareDiffLine(22, DiffLineType.ADDED, "  }"),
        FirmwareDiffLine(23, DiffLineType.ADDED, "  bool trip1 = analogRead(LDR_1) < 320;"),
        FirmwareDiffLine(24, DiffLineType.ADDED, "  bool trip2 = analogRead(LDR_2) < 320;"),
        FirmwareDiffLine(25, DiffLineType.MODIFIED, "  digitalWrite(PIN_BUZZER, trip1 || trip2);"),
        FirmwareDiffLine(26, DiffLineType.CONTEXT, "}")
    )

    val bomItems = listOf(
        BomComponent("PZ-34MM", "Ceramic Piezoelectric Discs", "30", "34mm brass-ceramic, wired in 2 × 15 parallel bus", "HARVESTING", TelemetryTone.GREEN),
        BomComponent("MT-60GSM", "60 GSM Bubble-Wrap Cushioning", "2 mats", "6.25 m² corridor protection, maximizes elastic deflection", "PASS", TelemetryTone.GREEN),
        BomComponent("DI-1N4007", "1N4007 Silicon Rectifier Diodes", "4", "Full-bridge AC→DC stage, 1.4V dual-diode forward drop", "PASS", TelemetryTone.GREEN),
        BomComponent("CP-100UF", "Storage Capacitor Bank & LEDs", "1 bank", "100 µF electrolytic buffer feeding pulsed status LEDs", "PASS", TelemetryTone.GREEN),
        BomComponent("MC-UNO3", "Arduino Uno R3 Controller", "1", "ATmega328P, 10-bit ADC logging + security interrupt logic", "ARMED", TelemetryTone.GREEN),
        BomComponent("OP-LDR2", "Dual Laser Diode + LDR Pairs", "2 pairs", "Cross-corridor optical beams wired to A1/A2 + buzzer alarm", "ARMED", TelemetryTone.GREEN),
        BomComponent("ST-CORR5", "Corridor Frame (Cardboard/Bamboo)", "1 struct", "5m × 1.25m × 3m walk-in tunnel using salvaged materials", "STANDBY", TelemetryTone.MUTED)
    )
}
