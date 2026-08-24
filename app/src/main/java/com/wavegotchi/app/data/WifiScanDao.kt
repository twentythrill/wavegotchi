package com.wavegotchi.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WifiScanDao {

    @Query("SELECT * FROM wifi_scan_records ORDER BY discoveredAtEpochMillis DESC")
    fun observeAll(): Flow<List<WifiScanRecord>>

    @Query("SELECT ssid FROM wifi_scan_records WHERE ssid IN (:ssids)")
    suspend fun getExistingSsids(ssids: List<String>): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(records: List<WifiScanRecord>): List<Long>

    @Query("SELECT COUNT(*) FROM wifi_scan_records")
    suspend fun countAll(): Int
}
