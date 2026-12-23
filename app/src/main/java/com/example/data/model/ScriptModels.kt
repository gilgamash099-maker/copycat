package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AnalyzedVideoScript(
    val id: Long = 0,
    val youtubeUrl: String,
    val videoId: String,
    val videoTitle: String,
    val channelName: String = "",
    val thumbnailUrl: String = "",
    val overview: String = "",
    val summary: String = "",
    val hookAnalysis: String = "",
    val estimatedDuration: String = "",
    val tone: String = "",
    val scenes: List<ScriptScene> = emptyList(),
    val keyTakeaways: List<String> = emptyList(),
    val keywords: List<String> = emptyList(),
    val callToAction: String = "",
    val rawScriptMarkdown: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val analysisModel: String = "gemini-3.1-pro-preview"
)

@JsonClass(generateAdapter = true)
data class ScriptScene(
    val sceneNumber: Int,
    val title: String,
    val timestamp: String,
    val visualCue: String,
    val narrationDialogue: String,
    val speaker: String = "",
    val audioSfx: String = "",
    val directorNote: String = ""
)

enum class AnalysisMode(
    val displayName: String,
    val modelId: String,
    val description: String,
    val badge: String
) {
    HIGH_THINKING(
        displayName = "High Thinking Script",
        modelId = "gemini-3.1-pro-preview",
        description = "Deep reasoning breakdown into scene visual cues, dialogue & production cues",
        badge = "Pro + High Thinking"
    ),
    SEARCH_GROUNDED(
        displayName = "Search Grounded",
        modelId = "gemini-3.5-flash",
        description = "Grounds with live Google Search for exact video information & transcripts",
        badge = "Flash + Google Search"
    ),
    FAST_SUMMARY(
        displayName = "Fast Breakdown",
        modelId = "gemini-3.1-flash-lite-preview",
        description = "Rapid turnaround for quick review of video dialogue and cues",
        badge = "Flash Lite"
    )
}

enum class ScriptFormat(
    val title: String,
    val subtitle: String,
    val instructions: String
) {
    TWO_COLUMN_AV(
        title = "Two-column AV",
        subtitle = "Audio & Visual side-by-side production breakdown",
        instructions = "Structure the script with clear Audio vs Visual column pairs suitable for video editors and directors."
    ),
    FULL_SCREENPLAY(
        title = "Full Screenplay",
        subtitle = "Theatrical standard scenes, sluglines, speaker dialogue",
        instructions = "Structure the script as an industry-standard screenplay with scene sluglines, character names in uppercase, and formatted dialogue."
    ),
    SUMMARY_BULLETS(
        title = "Summary Bullet Points",
        subtitle = "Concise key moments, executive takeaway notes, and quotes",
        instructions = "Prioritize high-impact summary bullet points, key timestamps, critical quotes, and actionable takeaways."
    )
}
