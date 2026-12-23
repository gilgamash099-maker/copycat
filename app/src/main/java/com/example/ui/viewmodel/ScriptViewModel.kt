package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.model.AnalysisMode
import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptFormat
import com.example.data.repository.ScriptRepository
import com.example.util.YouTubeUrlParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScriptUiState(
    val urlInput: String = "",
    val detectedVideoId: String? = null,
    val selectedMode: AnalysisMode = AnalysisMode.SEARCH_GROUNDED,
    val selectedFormat: ScriptFormat = ScriptFormat.FULL_SCREENPLAY,
    val isLoading: Boolean = false,
    val loadingStep: String = "",
    val progressFraction: Float = 0f,
    val currentPhaseIndex: Int = 0,
    val currentScript: AnalyzedVideoScript? = null,
    val errorMessage: String? = null,
    val isQuotaError: Boolean = false,
    val isApiKeyConfigured: Boolean = false,
    val searchFilter: String = "",
    val selectedViewMode: Int = 0, // 0 = Scene Cards, 1 = Screenplay Text, 2 = Video Info
    val isPlayerVisible: Boolean = false,
    val activeTimestampSeconds: Int? = null,
    val lastNavigatedTimestamp: String? = null
)

class ScriptViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScriptRepository

    private val _uiState = MutableStateFlow(ScriptUiState())
    val uiState: StateFlow<ScriptUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ScriptRepository(database.scriptDao())

        val apiKey = BuildConfig.GEMINI_API_KEY
        val keyConfigured = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"
        _uiState.value = _uiState.value.copy(isApiKeyConfigured = keyConfigured)
    }

    val savedScripts: StateFlow<List<AnalyzedVideoScript>> = repository.savedScripts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onUrlChange(newUrl: String) {
        val videoId = YouTubeUrlParser.extractVideoId(newUrl)
        _uiState.value = _uiState.value.copy(
            urlInput = newUrl,
            detectedVideoId = videoId,
            errorMessage = null
        )
    }

    fun selectSampleVideo(sample: YouTubeUrlParser.SampleVideo) {
        _uiState.value = _uiState.value.copy(
            urlInput = sample.url,
            detectedVideoId = sample.videoId,
            errorMessage = null
        )
    }

    fun setAnalysisMode(mode: AnalysisMode) {
        _uiState.value = _uiState.value.copy(selectedMode = mode)
    }

    fun setScriptFormat(format: ScriptFormat) {
        _uiState.value = _uiState.value.copy(selectedFormat = format)
    }

    fun setViewMode(index: Int) {
        _uiState.value = _uiState.value.copy(selectedViewMode = index)
    }

    fun setSearchFilter(query: String) {
        _uiState.value = _uiState.value.copy(searchFilter = query)
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun togglePlayerVisibility() {
        _uiState.value = _uiState.value.copy(
            isPlayerVisible = !_uiState.value.isPlayerVisible
        )
    }

    fun hidePlayer() {
        _uiState.value = _uiState.value.copy(isPlayerVisible = false)
    }

    fun navigateToTimestamp(timestampStr: String) {
        val seconds = YouTubeUrlParser.parseTimestampToSeconds(timestampStr)
        _uiState.value = _uiState.value.copy(
            isPlayerVisible = true,
            activeTimestampSeconds = seconds,
            lastNavigatedTimestamp = timestampStr
        )
    }

    fun onSeekComplete() {
        _uiState.value = _uiState.value.copy(activeTimestampSeconds = null)
    }

    fun clearCurrentScript() {
        _uiState.value = _uiState.value.copy(
            currentScript = null,
            searchFilter = "",
            selectedViewMode = 0,
            isPlayerVisible = false,
            activeTimestampSeconds = null,
            lastNavigatedTimestamp = null
        )
    }

    fun selectScriptFromHistory(script: AnalyzedVideoScript) {
        _uiState.value = _uiState.value.copy(
            currentScript = script,
            urlInput = script.youtubeUrl,
            detectedVideoId = script.videoId,
            searchFilter = "",
            selectedViewMode = 0,
            isPlayerVisible = false,
            activeTimestampSeconds = null
        )
    }

    fun deleteScript(id: Long) {
        viewModelScope.launch {
            repository.deleteScript(id)
            if (_uiState.value.currentScript?.id == id) {
                _uiState.value = _uiState.value.copy(currentScript = null)
            }
        }
    }

    fun generatePreviewScript() {
        val url = _uiState.value.urlInput.trim().ifBlank {
            YouTubeUrlParser.SAMPLE_VIDEOS.first().url
        }
        val videoId = YouTubeUrlParser.extractVideoId(url) ?: YouTubeUrlParser.SAMPLE_VIDEOS.first().videoId

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                loadingStep = "Loading comprehensive sample breakdown script...",
                progressFraction = 0.5f,
                currentPhaseIndex = 2
            )
            delay(300)
            val result = repository.generateDemoPreview(videoId, url)
            result.onSuccess { script ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loadingStep = "",
                    progressFraction = 1f,
                    currentPhaseIndex = 0,
                    currentScript = script,
                    errorMessage = null,
                    isQuotaError = false,
                    selectedViewMode = 0
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loadingStep = "",
                    progressFraction = 0f,
                    currentPhaseIndex = 0,
                    errorMessage = err.localizedMessage ?: "Failed to generate preview script."
                )
            }
        }
    }

    fun analyzeVideo() {
        val url = _uiState.value.urlInput.trim()
        val videoId = YouTubeUrlParser.extractVideoId(url)

        if (url.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter a YouTube video URL."
            )
            return
        }

        if (videoId == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Could not find a valid YouTube video ID in the URL. Please check the link."
            )
            return
        }

        val mode = _uiState.value.selectedMode
        val format = _uiState.value.selectedFormat

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                loadingStep = "Phase 1/3: Validating YouTube URL & resolving metadata...",
                progressFraction = 0.25f,
                currentPhaseIndex = 1
            )

            delay(400)
            _uiState.value = _uiState.value.copy(
                loadingStep = when (mode) {
                    AnalysisMode.HIGH_THINKING -> "Phase 2/3: Gemini 3.1 Pro analyzing scenes & audio cues (${format.title})..."
                    AnalysisMode.SEARCH_GROUNDED -> "Phase 2/3: Gemini 3.5 Flash searching transcripts & scenes (${format.title})..."
                    AnalysisMode.FAST_SUMMARY -> "Phase 2/3: Gemini 3.1 Flash Lite extracting timestamps & dialogue (${format.title})..."
                },
                progressFraction = 0.65f,
                currentPhaseIndex = 2
            )

            val result = repository.analyzeVideo(url, mode, format)

            result.onSuccess { script ->
                _uiState.value = _uiState.value.copy(
                    loadingStep = "Phase 3/3: Formatting production script & scene breakdown...",
                    progressFraction = 0.95f,
                    currentPhaseIndex = 3
                )
                delay(200)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loadingStep = "",
                    progressFraction = 1f,
                    currentPhaseIndex = 0,
                    currentScript = script,
                    errorMessage = null,
                    isQuotaError = false,
                    selectedViewMode = 0
                )
            }.onFailure { error ->
                val msg = error.localizedMessage ?: "Failed to analyze YouTube video."
                val isQuota = msg.contains("429") || msg.contains("quota", ignoreCase = true)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loadingStep = "",
                    progressFraction = 0f,
                    currentPhaseIndex = 0,
                    errorMessage = msg,
                    isQuotaError = isQuota
                )
            }
        }
    }
}
