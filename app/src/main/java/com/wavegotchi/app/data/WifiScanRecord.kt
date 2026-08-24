package com.wavegotchi.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wifi_scan_records",
    indices = [Index(value = ["ssid"], unique = true)],
)
data class WifiScanRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ssid: String,
    val discoveredAtEpochMillis: Long,
)
