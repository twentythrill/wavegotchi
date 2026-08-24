package com.wavegotchi.app.ui

import com.wavegotchi.app.data.WifiScanRecord

data class WavegotchiUiState(
    val currentFace: WavegotchiFace = WavegotchiFaces.Awakening,
    val todayCount: Int = 0,
    val totalCount: Int = 0,
    val records: List<WifiScanRecord> = emptyList(),
    val isListVisible: Boolean = false,
    val hasPermissions: Boolean = false,
    val isLocationEnabled: Boolean = false,
    val isWifiEnabled: Boolean = true,
    val statusLine: String = "awakening",
)
