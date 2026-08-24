package com.wavegotchi.app.data

import kotlinx.coroutines.flow.Flow

class WavegotchiRepository(
    private val dao: WifiScanDao,
) {

    fun observeRecords(): Flow<List<WifiScanRecord>> = dao.observeAll()

    suspend fun saveNewSsids(ssids: List<String>, capturedAt: Long): Int {
        if (ssids.isEmpty()) return 0

        val normalized = ssids
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        if (normalized.isEmpty()) return 0

        val existing = dao.getExistingSsids(normalized).toHashSet()
        val newRecords = normalized
            .filterNot(existing::contains)
            .map { ssid ->
                WifiScanRecord(
                    ssid = ssid,
                    discoveredAtEpochMillis = capturedAt,
                )
            }

        if (newRecords.isEmpty()) return 0

        return dao.insertAll(newRecords).count { it != -1L }
    }

    suspend fun totalCount(): Int = dao.countAll()
}
