package com.example

import com.example.data.local.ScriptEntity
import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScriptFeatureTest {

    @Test
    fun `test speaker identification and summary serialization in ScriptEntity`() {
        val testScene = ScriptScene(
            sceneNumber = 1,
            title = "Introduction",
            timestamp = "00:00 - 01:15",
            visualCue = "Host speaking directly to camera with motion graphic intro.",
            narrationDialogue = "Welcome everyone, today we break down AI agents in depth.",
            speaker = "Host (Alex)",
            audioSfx = "Upbeat intro theme fade out",
            directorNote = "Energetic delivery"
        )

        val testScript = AnalyzedVideoScript(
            id = 10,
            youtubeUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            videoId = "dQw4w9WgXcQ",
            videoTitle = "Building Next-Gen Autonomous Agents",
            channelName = "Tech Insights",
            thumbnailUrl = "https://img.youtube.com/vi/dQw4w9WgXcQ/hqdefault.jpg",
            overview = "An executive deep dive into autonomous software architectures.",
            summary = "The video details how modern LLM pipelines leverage reflection, tool calling, and long-term memory to solve real problems, concluding with best practices for edge cases.",
            hookAnalysis = "High-energy hook showing agent terminal output.",
            estimatedDuration = "12 mins",
            tone = "Educational, Technical",
            scenes = listOf(testScene),
            keyTakeaways = listOf("Agents require robust recovery loops.", "Context engineering beats fine-tuning for tools."),
            keywords = listOf("Agents", "LLM", "Memory", "Architecture"),
            callToAction = "Subscribe and clone the GitHub repo.",
            analysisModel = "gemini-3.1-pro-preview"
        )

        // Convert to entity and back
        val entity = ScriptEntity.fromModel(testScript)
        assertEquals("The video details how modern LLM pipelines leverage reflection, tool calling, and long-term memory to solve real problems, concluding with best practices for edge cases.", entity.summary)
        assertTrue(entity.scenesJson.contains("Host (Alex)"))

        val reconstructed = entity.toAnalyzedVideoScript()
        assertEquals(testScript.videoTitle, reconstructed.videoTitle)
        assertEquals(testScript.summary, reconstructed.summary)
        assertEquals(1, reconstructed.scenes.size)
        assertEquals("Host (Alex)", reconstructed.scenes[0].speaker)
        assertEquals("00:00 - 01:15", reconstructed.scenes[0].timestamp)
    }
}
