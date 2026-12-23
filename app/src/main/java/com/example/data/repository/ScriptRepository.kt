package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.GeminiScriptService
import com.example.data.api.YouTubeOEmbedService
import com.example.data.local.ScriptDao
import com.example.data.local.ScriptEntity
import com.example.data.mock.DemoScriptProvider
import com.example.data.model.AnalysisMode
import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptFormat
import com.example.util.YouTubeUrlParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScriptRepository(
    private val scriptDao: ScriptDao,
    private val geminiService: GeminiScriptService = GeminiScriptService(),
    private val oEmbedService: YouTubeOEmbedService = YouTubeOEmbedService()
) {
    val savedScripts: Flow<List<AnalyzedVideoScript>> = scriptDao.getAllScripts().map { list ->
        list.map { it.toAnalyzedVideoScript() }
    }

    suspend fun analyzeVideo(
        rawUrl: String,
        mode: AnalysisMode,
        format: ScriptFormat = ScriptFormat.FULL_SCREENPLAY
    ): Result<AnalyzedVideoScript> {
        val videoId = YouTubeUrlParser.extractVideoId(rawUrl)
            ?: return Result.failure(IllegalArgumentException("Please enter a valid YouTube video URL or ID (e.g., https://youtu.be/... or https://youtube.com/watch?v=...)"))

        val canonicalUrl = YouTubeUrlParser.getCanonicalWatchUrl(videoId)

        // 1. Fetch official YouTube oEmbed title and channel name for grounding
        val oEmbedInfo = oEmbedService.fetchVideoInfo(videoId)
        val confirmedTitle = oEmbedInfo?.title
        val confirmedAuthor = oEmbedInfo?.authorName

        val apiKey = BuildConfig.GEMINI_API_KEY
        val isApiKeyConfigured = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (!isApiKeyConfigured) {
            // Generate sample script preview when API key is missing so user can explore the UI immediately
            return generateDemoPreview(videoId, canonicalUrl, confirmedTitle, confirmedAuthor)
        }

        return try {
            val script = geminiService.analyzeVideoToScript(
                youtubeUrl = canonicalUrl,
                videoId = videoId,
                confirmedTitle = confirmedTitle,
                confirmedAuthor = confirmedAuthor,
                mode = mode,
                format = format
            )

            // Save to local Room DB
            val savedId = scriptDao.insertScript(ScriptEntity.fromModel(script))
            Result.success(script.copy(id = savedId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateDemoPreview(
        videoId: String,
        url: String,
        title: String? = null,
        channel: String? = null
    ): Result<AnalyzedVideoScript> {
        val oEmbedInfo = if (title == null || channel == null) oEmbedService.fetchVideoInfo(videoId) else null
        val resolvedTitle = title ?: oEmbedInfo?.title ?: "YouTube Video Breakdown"
        val resolvedAuthor = channel ?: oEmbedInfo?.authorName ?: "Creator"

        val sampleScript = DemoScriptProvider.createSampleScript(
            videoId = videoId,
            title = resolvedTitle,
            channel = resolvedAuthor,
            url = url
        )
        val id = scriptDao.insertScript(ScriptEntity.fromModel(sampleScript))
        return Result.success(sampleScript.copy(id = id))
    }

    suspend fun deleteScript(id: Long) {
        scriptDao.deleteScriptById(id)
    }

    suspend fun clearHistory() {
        scriptDao.clearAll()
    }
}
