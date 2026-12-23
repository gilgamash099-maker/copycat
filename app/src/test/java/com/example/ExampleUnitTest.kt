package com.example

import com.example.util.YouTubeUrlParser
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testYouTubeUrlParser_standardWatchUrl() {
    val url = "https://www.youtube.com/watch?v=UF8uR6Z6KLc"
    val videoId = YouTubeUrlParser.extractVideoId(url)
    assertEquals("UF8uR6Z6KLc", videoId)
  }

  @Test
  fun testYouTubeUrlParser_shortenedUrl() {
    val url = "https://youtu.be/UF8uR6Z6KLc"
    val videoId = YouTubeUrlParser.extractVideoId(url)
    assertEquals("UF8uR6Z6KLc", videoId)
  }

  @Test
  fun testYouTubeUrlParser_shortsUrl() {
    val url = "https://www.youtube.com/shorts/tkm0P3b6bPg"
    val videoId = YouTubeUrlParser.extractVideoId(url)
    assertEquals("tkm0P3b6bPg", videoId)
  }

  @Test
  fun testYouTubeUrlParser_rawId() {
    val id = "20SHvU2PKsM"
    val videoId = YouTubeUrlParser.extractVideoId(id)
    assertEquals("20SHvU2PKsM", videoId)
  }

  @Test
  fun testScriptFormat_definitions() {
    val formats = com.example.data.model.ScriptFormat.values()
    assertEquals(3, formats.size)
    assertTrue(formats.any { it.name == "TWO_COLUMN_AV" })
    assertTrue(formats.any { it.name == "FULL_SCREENPLAY" })
    assertTrue(formats.any { it.name == "SUMMARY_BULLETS" })
  }

  @Test
  fun testScriptExportHelper_formatsText() {
    val dummyScript = com.example.data.model.AnalyzedVideoScript(
      youtubeUrl = "https://www.youtube.com/watch?v=UF8uR6Z6KLc",
      videoId = "UF8uR6Z6KLc",
      videoTitle = "Building with Gemini 2.5 Flash",
      channelName = "Google for Developers",
      estimatedDuration = "12 mins",
      tone = "Technical & Informative",
      overview = "A developer walkthrough of building with Gemini models.",
      summary = "Covers latency benefits and multimodal inputs.",
      scenes = listOf(
        com.example.data.model.ScriptScene(
          sceneNumber = 1,
          title = "Introduction & Model Lineup",
          timestamp = "00:00",
          speaker = "Host",
          visualCue = "Opening slides with architecture diagram",
          narrationDialogue = "Welcome everyone to today's deep dive.",
          audioSfx = "Subtle synth riser",
          directorNote = "Medium close-up"
        )
      ),
      keyTakeaways = listOf("Fast time to first token", "High quality tool use"),
      callToAction = "Check out the repo on GitHub!"
    )

    val screenplayText = com.example.util.ScriptExportHelper.generateFormattedScriptText(
      dummyScript,
      com.example.data.model.ScriptFormat.FULL_SCREENPLAY
    )
    assertTrue(screenplayText.contains("BUILDING WITH GEMINI 2.5 FLASH"))
    assertTrue(screenplayText.contains("SCENE 1: INTRODUCTION & MODEL LINEUP"))

    val twoColumnText = com.example.util.ScriptExportHelper.generateFormattedScriptText(
      dummyScript,
      com.example.data.model.ScriptFormat.TWO_COLUMN_AV
    )
    assertTrue(twoColumnText.contains("TWO-COLUMN AUDIO / VISUAL"))

    val summaryText = com.example.util.ScriptExportHelper.generateFormattedScriptText(
      dummyScript,
      com.example.data.model.ScriptFormat.SUMMARY_BULLETS
    )
    assertTrue(summaryText.contains("VIDEO SCRIPT SUMMARY & BULLET POINTS"))
  }
}

