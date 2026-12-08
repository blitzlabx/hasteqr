package com.blitzlabx.hatseqr.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.blitzlabx.hatseqr.data.local.HasteDatabase
import com.blitzlabx.hatseqr.data.local.SettingsDataStore
import com.blitzlabx.hatseqr.data.repository.ScanRepository
import com.blitzlabx.hatseqr.domain.model.AppSettings
import com.blitzlabx.hatseqr.domain.model.QrPayloadParser
import com.blitzlabx.hatseqr.domain.model.ScanRecord
import com.blitzlabx.hatseqr.domain.model.ScanType
import com.blitzlabx.hatseqr.scanner.FeedbackHelper
import com.blitzlabx.hatseqr.scanner.QrImageDecoder
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HasteUiState(
    val settings: AppSettings = AppSettings(),
    val history: List<ScanRecord> = emptyList(),
    val isReady: Boolean = false
)

sealed interface ScanEvent {
    data class ScanCompleted(
        val rawValue: String,
        val scanType: ScanType,
        val recordId: Long,
        val shouldAutoOpen: Boolean
    ) : ScanEvent

    data class Message(val messageType: ScanMessage) : ScanEvent
}

enum class ScanMessage {
    GALLERY_NOT_FOUND,
    GALLERY_READ_ERROR
}

class HasteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScanRepository by lazy {
        val db = HasteDatabase.getInstance(application)
        val settingsStore = SettingsDataStore(application)
        ScanRepository(db.scanHistoryDao(), settingsStore)
    }

    val uiState: StateFlow<HasteUiState> = combine(
        repository.settingsFlow,
        repository.historyFlow
    ) { settings, history ->
        HasteUiState(
            settings = settings,
            history = history,
            isReady = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HasteUiState(isReady = false)
    )

    private val _events = MutableSharedFlow<ScanEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<ScanEvent> = _events.asSharedFlow()

    private val _isScanningLocked = MutableStateFlow(false)
    val isScanningLocked: StateFlow<Boolean> = _isScanningLocked.asStateFlow()

    private val _isDecodingGallery = MutableStateFlow(false)
    val isDecodingGallery: StateFlow<Boolean> = _isDecodingGallery.asStateFlow()

    fun unlockScanner() {
        _isScanningLocked.value = false
    }

    fun onQrDetected(rawValue: String) {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty() || _isScanningLocked.value) return
        _isScanningLocked.value = true

        val currentSettings = uiState.value.settings
        val appContext = getApplication<Application>()

        if (currentSettings.hapticEnabled) {
            FeedbackHelper.triggerHaptic(appContext)
        }
        if (currentSettings.beepEnabled) {
            FeedbackHelper.playScanBeep()
        }
        if (currentSettings.autoCopy) {
            FeedbackHelper.copyToClipboard(appContext, "Haste QR", trimmed)
        }

        viewModelScope.launch {
            val parsed = QrPayloadParser.parse(trimmed)
            val savedId = if (currentSettings.saveHistory) {
                repository.saveScan(trimmed).id
            } else {
                0L
            }
            val shouldAutoOpen = currentSettings.autoOpenUrls &&
                parsed.scanType == ScanType.URL &&
                parsed.launchTarget != null &&
                (parsed.launchTarget.startsWith("https://", ignoreCase = true) ||
                    parsed.launchTarget.startsWith("http://", ignoreCase = true))

            _events.emit(
                ScanEvent.ScanCompleted(
                    rawValue = parsed.rawValue,
                    scanType = parsed.scanType,
                    recordId = savedId,
                    shouldAutoOpen = shouldAutoOpen
                )
            )
        }
    }

    fun decodeFromGalleryUri(uri: Uri) {
        if (_isDecodingGallery.value) return
        _isDecodingGallery.value = true
        viewModelScope.launch {
            try {
                val decoded = QrImageDecoder.decodeFromUri(getApplication(), uri)
                if (decoded.isNullOrBlank()) {
                    _events.emit(ScanEvent.Message(ScanMessage.GALLERY_NOT_FOUND))
                } else {
                    onQrDetected(decoded)
                }
            } catch (_: Exception) {
                _events.emit(ScanEvent.Message(ScanMessage.GALLERY_READ_ERROR))
            } finally {
                _isDecodingGallery.value = false
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(true)
        }
    }

    fun deleteHistoryItem(id: Long) {
        if (id <= 0L) return
        viewModelScope.launch {
            repository.deleteScan(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticEnabled(enabled) }
    }

    fun setBeepEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBeepEnabled(enabled) }
    }

    fun setAutoOpenUrls(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoOpenUrls(enabled) }
    }

    fun setSaveHistory(enabled: Boolean) {
        viewModelScope.launch { repository.setSaveHistory(enabled) }
    }

    fun setAutoCopy(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoCopy(enabled) }
    }
}
