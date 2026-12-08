package com.blitzlabx.hatseqr.data.repository

import com.blitzlabx.hatseqr.data.local.ScanHistoryDao
import com.blitzlabx.hatseqr.data.local.ScanHistoryEntity
import com.blitzlabx.hatseqr.data.local.SettingsDataStore
import com.blitzlabx.hatseqr.domain.model.AppSettings
import com.blitzlabx.hatseqr.domain.model.QrPayloadParser
import com.blitzlabx.hatseqr.domain.model.ScanRecord
import com.blitzlabx.hatseqr.domain.model.ScanType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScanRepository(
    private val dao: ScanHistoryDao,
    private val settingsStore: SettingsDataStore
) {
    val historyFlow: Flow<List<ScanRecord>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            ScanRecord(
                id = entity.id,
                rawValue = entity.rawValue,
                scanType = runCatching { ScanType.valueOf(entity.scanType) }.getOrDefault(ScanType.TEXT),
                timestampMillis = entity.timestampMillis
            )
        }
    }

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow

    suspend fun saveScan(rawValue: String, timestampMillis: Long = System.currentTimeMillis()): ScanRecord {
        val parsed = QrPayloadParser.parse(rawValue)
        val id = dao.insert(
            ScanHistoryEntity(
                rawValue = parsed.rawValue,
                scanType = parsed.scanType.name,
                timestampMillis = timestampMillis
            )
        )
        return ScanRecord(
            id = id,
            rawValue = parsed.rawValue,
            scanType = parsed.scanType,
            timestampMillis = timestampMillis
        )
    }

    suspend fun deleteScan(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearHistory() {
        dao.clearAll()
    }

    suspend fun setOnboardingCompleted(completed: Boolean) = settingsStore.setOnboardingCompleted(completed)
    suspend fun setHapticEnabled(enabled: Boolean) = settingsStore.setHapticEnabled(enabled)
    suspend fun setBeepEnabled(enabled: Boolean) = settingsStore.setBeepEnabled(enabled)
    suspend fun setAutoOpenUrls(enabled: Boolean) = settingsStore.setAutoOpenUrls(enabled)
    suspend fun setSaveHistory(enabled: Boolean) = settingsStore.setSaveHistory(enabled)
    suspend fun setAutoCopy(enabled: Boolean) = settingsStore.setAutoCopy(enabled)
}
