package com.wavegotchi.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wavegotchi.app.data.WavegotchiDatabase
import com.wavegotchi.app.data.WavegotchiRepository
import com.wavegotchi.app.data.WifiScanRecord
import com.wavegotchi.app.scan.PermissionState
import com.wavegotchi.app.scan.WifiScanner
import com.wavegotchi.app.ui.WavegotchiFace
import com.wavegotchi.app.ui.WavegotchiFaces
import com.wavegotchi.app.ui.WavegotchiUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import kotlin.random.Random

class WavegotchiViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val repository = WavegotchiRepository(
        WavegotchiDatabase.getInstance(application).wifiScanDao(),
    )
    private val wifiScanner = WifiScanner(application)

    private val _uiState = MutableStateFlow(WavegotchiUiState())
    val uiState: StateFlow<WavegotchiUiState> = _uiState.asStateFlow()

    private var emptyScanStreak = 0
    private var lastNewNetworkCount = 0
    private var awakeningEndsAt = System.currentTimeMillis() + AWAKENING_DURATION_MS
    private var activeFaceJob: Job? = null

    init {
        observeDatabase()
        startScanLoop()
        refreshEnvironment(
            permissionState = PermissionState(hasRuntimeAccess = wifiScanner.hasRequiredPermissions()),
        )
    }

    fun refreshEnvironment(permissionState: PermissionState) {
        _uiState.update { current ->
            current.copy(
                hasPermissions = permissionState.hasRuntimeAccess,
                isLocationEnabled = wifiScanner.isLocationEnabled(),
                isWifiEnabled = wifiScanner.isWifiEnabled(),
            )
        }
        applyRestingFace()
    }

    fun onMainScreenDoubleTap() {
        viewModelScope.launch {
            showFaceTemporarily(
                face = WavegotchiFaces.Grateful,
                status = "opening saved SSIDs",
                durationMs = 500L,
            )
            _uiState.update { it.copy(isListVisible = true) }
        }
    }

    fun onListScreenDoubleTap() {
        _uiState.update { it.copy(isListVisible = false) }
        applyRestingFace()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            repository.observeRecords().collect { records ->
                _uiState.update { current ->
                    current.copy(
                        records = records,
                        totalCount = records.size,
                        todayCount = records.countSavedToday(),
                    )
                }
            }
        }
    }

    private fun startScanLoop() {
        viewModelScope.launch {
            delay(AWAKENING_DURATION_MS)
            while (true) {
                runScanCycle()
                delay(SCAN_INTERVAL_MS)
            }
        }
    }

    private suspend fun runScanCycle() {
        refreshEnvironment(PermissionState(hasRuntimeAccess = wifiScanner.hasRequiredPermissions()))

        val state = _uiState.value
        if (!state.hasPermissions || !state.isLocationEnabled) {
            _uiState.update {
                it.copy(statusLine = debugStatus())
            }
            applyRestingFace()
            return
        }
        if (!state.isWifiEnabled) {
            _uiState.update { it.copy(statusLine = "wifi is toggled off") }
            applyRestingFace()
            return
        }

        val scanAnimation = startFaceOscillation(
            faces = listOf(WavegotchiFaces.ScanningA, WavegotchiFaces.ScanningB),
            status = "scanning for nearby SSIDs",
        )
        val scanStart = System.currentTimeMillis()

        try {
            val results = wifiScanner.scanOnce()
            val elapsed = System.currentTimeMillis() - scanStart
            val remainingAnimation = (SCANNING_ANIMATION_DURATION_MS - elapsed).coerceAtLeast(0L)
            if (remainingAnimation > 0L) {
                delay(remainingAnimation)
            }

            scanAnimation.cancel()
            scanAnimation.join()

            val savedCount = repository.saveNewSsids(
                ssids = results,
                capturedAt = System.currentTimeMillis(),
            )
            lastNewNetworkCount = savedCount

            if (savedCount == 0) {
                emptyScanStreak += 1
                showOscillationTemporarily(
                    faces = listOf(WavegotchiFaces.ObservingA, WavegotchiFaces.ObservingB),
                    status = "no new SSIDs this pass",
                    durationMs = OBSERVING_ANIMATION_DURATION_MS,
                )
            } else {
                emptyScanStreak = 0
                showFaceTemporarily(
                    face = WavegotchiFaces.Saving,
                    status = "saved $savedCount new SSID${pluralize(savedCount)}",
                    durationMs = SAVING_ANIMATION_DURATION_MS,
                )

                val totalCount = repository.totalCount()
                if (savedCount > 0 && totalCount % 100 == 0) {
                    showFaceTemporarily(
                        face = WavegotchiFaces.Excited,
                        status = "milestone reached: $totalCount total SSIDs",
                        durationMs = EXCITED_DURATION_MS,
                    )
                }
            }
        } catch (error: Throwable) {
            scanAnimation.cancel()
            scanAnimation.join()
            _uiState.update {
                it.copy(statusLine = error.message ?: "wifi scan error")
            }
        }

        applyRestingFace()
    }

    private fun applyRestingFace() {
        if (activeFaceJob?.isActive == true) {
            return
        }

        val nextFace = when {
            !_uiState.value.hasPermissions || !_uiState.value.isLocationEnabled -> WavegotchiFaces.Debugging
            !_uiState.value.isWifiEnabled -> WavegotchiFaces.Broken
            System.currentTimeMillis() < awakeningEndsAt -> WavegotchiFaces.Awakening
            emptyScanStreak >= 20 -> WavegotchiFaces.Sleeping
            emptyScanStreak >= 15 -> WavegotchiFaces.Lonely
            emptyScanStreak >= 10 -> WavegotchiFaces.Sad
            emptyScanStreak >= 5 -> WavegotchiFaces.Demotivated
            emptyScanStreak >= 3 -> WavegotchiFaces.Bored
            lastNewNetworkCount > 5 -> WavegotchiFaces.Motivated
            lastNewNetworkCount in 3..5 -> WavegotchiFaces.Happy
            friendlyChanceApplies() -> WavegotchiFaces.Friendly
            else -> WavegotchiFaces.Normal
        }

        val status = when (nextFace) {
            WavegotchiFaces.Debugging -> debugStatus()
            WavegotchiFaces.Broken -> "wifi hardware switched off"
            WavegotchiFaces.Awakening -> "booting up"
            WavegotchiFaces.Motivated -> "dense signal field detected"
            WavegotchiFaces.Happy -> "fresh SSIDs found"
            WavegotchiFaces.Friendly -> "just being cute"
            WavegotchiFaces.Bored -> "3 quiet scans in a row"
            WavegotchiFaces.Demotivated -> "5 quiet scans in a row"
            WavegotchiFaces.Sad -> "10 quiet scans in a row"
            WavegotchiFaces.Lonely -> "15 quiet scans in a row"
            WavegotchiFaces.Sleeping -> "20 quiet scans in a row"
            else -> "watching for 802.11 whispers"
        }

        _uiState.update {
            it.copy(
                currentFace = nextFace,
                statusLine = status,
            )
        }
    }

    private fun friendlyChanceApplies(): Boolean {
        if (lastNewNetworkCount < 0) return false
        if (emptyScanStreak > 0) return false
        return Random.nextInt(100) < 5
    }

    private fun startFaceOscillation(
        faces: List<WavegotchiFace>,
        status: String,
    ): Job {
        activeFaceJob?.cancel()
        return viewModelScope.launch {
            var index = 0
            while (true) {
                _uiState.update {
                    it.copy(
                        currentFace = faces[index % faces.size],
                        statusLine = status,
                    )
                }
                index += 1
                delay(OSCILLATION_FRAME_MS)
            }
        }.also { activeFaceJob = it }
    }

    private suspend fun showOscillationTemporarily(
        faces: List<WavegotchiFace>,
        status: String,
        durationMs: Long,
    ) {
        activeFaceJob?.cancel()
        activeFaceJob = viewModelScope.launch {
            var index = 0
            val startedAt = System.currentTimeMillis()
            while (System.currentTimeMillis() - startedAt < durationMs) {
                _uiState.update {
                    it.copy(
                        currentFace = faces[index % faces.size],
                        statusLine = status,
                    )
                }
                index += 1
                delay(OSCILLATION_FRAME_MS)
            }
        }
        activeFaceJob?.join()
        activeFaceJob = null
    }

    private suspend fun showFaceTemporarily(
        face: WavegotchiFace,
        status: String,
        durationMs: Long,
    ) {
        activeFaceJob?.cancel()
        activeFaceJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentFace = face,
                    statusLine = status,
                )
            }
            delay(durationMs)
        }
        activeFaceJob?.join()
        activeFaceJob = null
    }

    private fun List<WifiScanRecord>.countSavedToday(): Int {
        val zoneId = ZoneId.systemDefault()
        val todayStart = Instant.now()
            .atZone(zoneId)
            .toLocalDate()
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        return count { it.discoveredAtEpochMillis >= todayStart }
    }

    private fun pluralize(count: Int): String = if (count == 1) "" else "s"

    private fun debugStatus(): String = when {
        !_uiState.value.hasPermissions && !_uiState.value.isLocationEnabled -> "grant perms + enable location"
        !_uiState.value.hasPermissions -> "grant location permission"
        !_uiState.value.isLocationEnabled -> "enable location services"
        else -> "wifi scan unavailable"
    }

    companion object {
        private const val SCAN_INTERVAL_MS = 2 * 60 * 1000L
        private const val AWAKENING_DURATION_MS = 3_000L
        private const val SCANNING_ANIMATION_DURATION_MS = 3_000L
        private const val OBSERVING_ANIMATION_DURATION_MS = 1_500L
        private const val SAVING_ANIMATION_DURATION_MS = 2_000L
        private const val EXCITED_DURATION_MS = 10_000L
        private const val OSCILLATION_FRAME_MS = 320L
    }
}
