package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.ForceProfile
import com.example.model.PiezoPhysicsEngine
import com.example.model.PiezoUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PiezoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<PiezoUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var replayJob: Job? = null

    private fun createInitialState(): PiezoUiState {
        val initialDiscs = 6
        val initialPhysics = PiezoPhysicsEngine.compute(
            activeDiscs = initialDiscs,
            cadenceStepsPerMin = 60,
            forceProfile = ForceProfile.NORMAL_STEP,
            dailyVisitors = 150
        )
        val initialEvents = PiezoPhysicsEngine.buildTraceEvents(
            physics = initialPhysics,
            activeMat = 0,
            capVoltage = 2.42,
            breachActive = false
        )
        return PiezoUiState(
            activeDiscs = initialDiscs,
            struckDiscIndices = defaultDiscPattern(initialDiscs),
            physics = initialPhysics,
            traceEvents = initialEvents
        )
    }

    private fun defaultDiscPattern(count: Int): Set<Int> {
        // Fill naturally across Mat A (0..14) then Mat B (15..29)
        return (0 until count.coerceIn(1, 30)).toSet()
    }

    fun onDiscCountChanged(count: Int) {
        val clamped = count.coerceIn(1, 30)
        _uiState.update { current ->
            val updatedSet = if (current.struckDiscIndices.size == clamped) {
                current.struckDiscIndices
            } else {
                defaultDiscPattern(clamped)
            }
            recompute(
                current.copy(
                    activeDiscs = clamped,
                    struckDiscIndices = updatedSet
                )
            )
        }
    }

    fun onToggleSingleDisc(discIndex: Int) {
        if (discIndex !in 0..29) return
        _uiState.update { current ->
            val nextSet = current.struckDiscIndices.toMutableSet()
            if (nextSet.contains(discIndex)) {
                if (nextSet.size > 1) {
                    nextSet.remove(discIndex)
                }
            } else {
                nextSet.add(discIndex)
            }
            recompute(
                current.copy(
                    activeDiscs = nextSet.size,
                    struckDiscIndices = nextSet,
                    stepEventNonce = current.stepEventNonce + 1
                )
            )
        }
    }

    fun onCadenceChanged(cadence: Int) {
        val clamped = cadence.coerceIn(10, 120)
        _uiState.update { current ->
            recompute(current.copy(cadence = clamped))
        }
    }

    fun onForceProfileSelected(profile: ForceProfile) {
        _uiState.update { current ->
            recompute(
                current.copy(
                    forceProfile = profile,
                    stepEventNonce = current.stepEventNonce + 1
                )
            )
        }
    }

    fun onDailyVisitorsChanged(visitors: Int) {
        val clamped = visitors.coerceIn(1, 500)
        _uiState.update { current ->
            recompute(current.copy(dailyVisitors = clamped))
        }
    }

    fun resetCalculator() {
        _uiState.update { current ->
            recompute(
                current.copy(
                    activeDiscs = 6,
                    struckDiscIndices = defaultDiscPattern(6),
                    cadence = 60,
                    forceProfile = ForceProfile.NORMAL_STEP,
                    dailyVisitors = 150
                )
            )
        }
        showToast("CALCULATOR :: RESTORED BASELINE HARDWARE PARAMETERS")
    }

    fun simulateFootstep(overrideMat: Int? = null) {
        val snapshot = _uiState.value
        val nextMat = overrideMat ?: if (snapshot.activeMat == 0) 1 else 0
        val nextSteps = snapshot.sessionSteps + 1
        val nextHex = snapshot.traceHexCounter + 1
        val nextCapVoltage = (snapshot.capVoltage + 0.14).let { if (it > 3.35) 2.15 else it }
        val nextSelectedId = if (nextMat == 0) "EVT_01_MAT_A_STEP" else "EVT_01_MAT_B_STEP"

        _uiState.update { current ->
            recompute(
                current.copy(
                    sessionSteps = nextSteps,
                    activeMat = nextMat,
                    traceHexCounter = nextHex,
                    capVoltage = nextCapVoltage,
                    selectedEventId = nextSelectedId,
                    stepEventNonce = current.stepEventNonce + 1
                )
            )
        }

        val updated = _uiState.value
        val matLabel = if (nextMat == 0) "MAT_A" else "MAT_B"
        showToast(
            "STEP #$nextSteps :: $matLabel · ${updated.physics.peakCurrentUa} µA · +${"%.4f".format(updated.physics.energyPerStepMj)} mJ"
        )
    }

    fun toggleLaserBreach() {
        val nextBreach = !_uiState.value.breachActive
        _uiState.update { current ->
            val nextSelected = if (nextBreach) {
                "EVT_06_LASER_LDR_1"
            } else {
                if (current.activeMat == 0) "EVT_01_MAT_A_STEP" else "EVT_01_MAT_B_STEP"
            }
            recompute(
                current.copy(
                    breachActive = nextBreach,
                    selectedEventId = nextSelected
                )
            )
        }
        if (nextBreach) {
            showToast("ALERT :: LASER_LDR_1 INTERRUPTED · BUZZER D8 HIGH")
        } else {
            showToast("SECURITY :: LASER BEAMS NOMINAL · ALARM CLEARED")
        }
    }

    fun selectTraceEvent(eventId: String) {
        _uiState.update { it.copy(selectedEventId = eventId) }
    }

    fun replayTraceWaterfall() {
        replayJob?.cancel()
        replayJob = viewModelScope.launch {
            _uiState.update { it.copy(isReplayingTrace = true, replayTimeMs = 0f) }
            val totalSteps = 75
            val stepDelayMs = 24L
            for (i in 0..totalSteps) {
                val ms = (i.toFloat() / totalSteps.toFloat()) * PiezoPhysicsEngine.TRACE_WINDOW_MS
                val activeSpan = _uiState.value.traceEvents.lastOrNull { ev ->
                    ms >= ev.startMs && ms <= (ev.startMs + ev.durationMs)
                }
                _uiState.update { current ->
                    current.copy(
                        replayTimeMs = ms,
                        selectedEventId = activeSpan?.id ?: current.selectedEventId
                    )
                }
                delay(stepDelayMs)
            }
            _uiState.update { it.copy(isReplayingTrace = false, replayTimeMs = -1f) }
        }
    }

    private fun recompute(state: PiezoUiState): PiezoUiState {
        val physics = PiezoPhysicsEngine.compute(
            activeDiscs = state.activeDiscs,
            cadenceStepsPerMin = state.cadence,
            forceProfile = state.forceProfile,
            dailyVisitors = state.dailyVisitors
        )
        val events = PiezoPhysicsEngine.buildTraceEvents(
            physics = physics,
            activeMat = state.activeMat,
            capVoltage = state.capVoltage,
            breachActive = state.breachActive
        )
        val validSelection = if (events.any { it.id == state.selectedEventId }) {
            state.selectedEventId
        } else {
            events.first().id
        }
        return state.copy(
            physics = physics,
            traceEvents = events,
            selectedEventId = validSelection
        )
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
