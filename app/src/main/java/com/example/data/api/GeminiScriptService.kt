package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AnalysisMode
import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptFormat
import com.example.data.model.ScriptScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiScriptService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val TAG = "GeminiScriptService"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
    }

    suspend fun analyzeVideoToScript(
        youtubeUrl: String,
        videoId: String,
        confirmedTitle: String?,
        confirmedAuthor: String?,
        mode: AnalysisMode,
        format: ScriptFormat = ScriptFormat.FULL_SCREENPLAY
    ): AnalyzedVideoScript = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException(
                "Gemini API key is missing. Please configure GEMINI_API_KEY in the AI Studio Secrets panel."
            )
        }

        val prompt = buildAnalysisPrompt(
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            confirmedTitle = confirmedTitle,
            confirmedAuthor = confirmedAuthor,
            format = format
        )

        val requestJson = JSONObject()

        // 1. Contents
        val partsArray = JSONArray().put(JSONObject().put("text", prompt))
        val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
        requestJson.put("contents", contentsArray)

        // 2. System Instruction
        val systemInstructionParts = JSONArray().put(
            JSONObject().put(
                "text",
                """
                You are a world-class professional film, screenplay, and YouTube video script analyst and scriptwriter.
                Your task is to analyze YouTube videos and reconstruct or generate a comprehensive, highly detailed, production-ready script.
                The script must break down the video scene-by-scene with realistic timestamps, rich visual and camera cues, full dialogue and spoken narration, B-roll recommendations, sound effects/music cues, and directorial notes.
                Respond with valid JSON following the required schema so that the application can parse every scene and metadata attribute cleanly.
                """.trimIndent()
            )
        )
        requestJson.put(
            "systemInstruction",
            JSONObject().put("parts", systemInstructionParts)
        )

        // 3. Generation Config & Thinking Mode
        val generationConfig = JSONObject()
        generationConfig.put("temperature", 0.4)

        if (mode == AnalysisMode.HIGH_THINKING) {
            val thinkingConfig = JSONObject()
            thinkingConfig.put("thinkingLevel", "HIGH")
            generationConfig.put("thinkingConfig", thinkingConfig)
            // Note: Per guidelines, do NOT set maxOutputTokens when using thinkingLevel = HIGH
        }

        requestJson.put("generationConfig", generationConfig)

        // 4. Tools (Search Grounding)
        if (mode == AnalysisMode.SEARCH_GROUNDED) {
            val toolsArray = JSONArray()
            val searchTool = JSONObject()
            searchTool.put("googleSearch", JSONObject())
            toolsArray.put(searchTool)
            requestJson.put("tools", toolsArray)
        }

        val endpointUrl = "$BASE_URL${mode.modelId}:generateContent?key=$apiKey"
        val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(endpointUrl)
            .post(requestBody)
            .build()

        var response = client.newCall(request).execute()
        var responseBodyString = response.body?.string() ?: ""
        var resolvedModelName = mode.modelId

        // Handle 429 Rate Limit / Quota Exceeded or 503 Overloaded
        if (!response.isSuccessful && (response.code == 429 || response.code == 503 || responseBodyString.contains("RESOURCE_EXHAUSTED", ignoreCase = true))) {
            Log.w(TAG, "${mode.modelId} hit ${response.code} quota/rate limit ($responseBodyString). Checking retry/fallback models...")

            // 1. Try gemini-3.5-flash if we weren't already using it
            if (mode.modelId != "gemini-3.5-flash") {
                val fallbackJson = JSONObject(requestJson.toString())
                val genConfig = fallbackJson.optJSONObject("generationConfig")
                genConfig?.remove("thinkingConfig") // flash doesn't need high thinking config

                val fallbackUrl = "${BASE_URL}gemini-3.5-flash:generateContent?key=$apiKey"
                val fallbackRequestBody = fallbackJson.toString().toRequestBody("application/json".toMediaType())
                val fallbackRequest = Request.Builder()
                    .url(fallbackUrl)
                    .post(fallbackRequestBody)
                    .build()

                val fallbackResponse = client.newCall(fallbackRequest).execute()
                if (fallbackResponse.isSuccessful) {
                    response = fallbackResponse
                    responseBodyString = fallbackResponse.body?.string() ?: ""
                    resolvedModelName = "gemini-3.5-flash"
                } else {
                    val fallbackError = fallbackResponse.body?.string() ?: ""
                    Log.w(TAG, "gemini-3.5-flash also returned ${fallbackResponse.code}: $fallbackError")
                    // If still 429, try gemini-3.1-flash-lite-preview as final fast tier
                    val liteJson = JSONObject(requestJson.toString())
                    liteJson.optJSONObject("generationConfig")?.remove("thinkingConfig")
                    liteJson.remove("tools") // lite works best without heavy tool schemas

                    val liteUrl = "${BASE_URL}gemini-3.1-flash-lite-preview:generateContent?key=$apiKey"
                    val liteRequestBody = liteJson.toString().toRequestBody("application/json".toMediaType())
                    val liteRequest = Request.Builder()
                        .url(liteUrl)
                        .post(liteRequestBody)
                        .build()

                    val liteResponse = client.newCall(liteRequest).execute()
                    if (liteResponse.isSuccessful) {
                        response = liteResponse
                        responseBodyString = liteResponse.body?.string() ?: ""
                        resolvedModelName = "gemini-3.1-flash-lite-preview"
                    } else {
                        // Keep the latest response for error reporting
                        response = fallbackResponse
                        responseBodyString = fallbackError
                    }
                }
            }
        }

        if (!response.isSuccessful) {
            Log.e(TAG, "Gemini API error code: ${response.code}, body: $responseBodyString")
            val rawMsg = try {
                val errorJson = JSONObject(responseBodyString)
                errorJson.optJSONObject("error")?.optString("message") ?: "API Error (${response.code})"
            } catch (_: Exception) {
                "API Error (${response.code})"
            }

            val friendlyMsg = if (response.code == 429 || rawMsg.contains("quota", ignoreCase = true) || rawMsg.contains("RESOURCE_EXHAUSTED", ignoreCase = true)) {
                "Gemini API free tier rate limit reached (429: quota exceeded for ${mode.modelId}). Please wait 30 seconds or tap 'Retry with Gemini 3.5 Flash' below."
            } else {
                "Gemini API Error: $rawMsg"
            }
            throw RuntimeException(friendlyMsg)
        }

        parseGeminiResponse(
            responseBodyString = responseBodyString,
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            fallbackTitle = confirmedTitle ?: "YouTube Video Analysis",
            fallbackAuthor = confirmedAuthor ?: "Creator",
            mode = mode,
            actualModelName = resolvedModelName
        )
    }

    private fun buildAnalysisPrompt(
        youtubeUrl: String,
        videoId: String,
        confirmedTitle: String?,
        confirmedAuthor: String?,
        format: ScriptFormat = ScriptFormat.FULL_SCREENPLAY
    ): String {
        val titleHint = if (!confirmedTitle.isNullOrBlank()) "Confirmed Title: '$confirmedTitle'" else ""
        val authorHint = if (!confirmedAuthor.isNullOrBlank()) "Channel: '$confirmedAuthor'" else ""

        return """
        Analyze the following YouTube video and generate a comprehensive, detailed production script breakdown:
        Video URL: $youtubeUrl
        Video ID: $videoId
        $titleHint
        $authorHint
        Target Script Format: ${format.title} (${format.subtitle})
        Format Guidance: ${format.instructions}

        Provide an in-depth breakdown covering:
        1. Overview: Executive summary of what the video is about.
        2. Brief Summary: A clear, concise synthesis highlighting the main points, core arguments, key revelations, and ultimate conclusions of the video.
        3. Hook Analysis: The opening retention strategy (first 10-30 seconds), visual hook, verbal hook.
        4. Pacing & Tone: Estimated duration and stylistic vibe.
        5. Extracted Keywords & Key Phrases: 6 to 12 most relevant keywords, entities, and core topics extracted from the video dialogue and script.
        6. Speaker Identification & Chronological Scenes (at least 4 to 8 scenes spanning beginning to end):
           Differentiate between speakers in the audio (e.g. 'Host', 'Narrator', 'Guest / Expert', 'Speaker 1', 'Speaker 2', or specific identified names like 'Interviewer', 'CEO', 'Creator').
           For each scene:
           - sceneNumber (integer)
           - title (e.g., 'The Unexpected Problem', 'Demonstrating the Solution')
           - timestamp (e.g., '00:00', '00:55', '03:46' or ranges '00:55 - 03:45') - provide precise time markers!
           - speaker (e.g., 'Host / Creator', 'Narrator', 'Guest Speaker', or specific named individual)
           - visualCue (describe camera framing, host actions, B-roll, on-screen text/diagrams)
           - narrationDialogue (spoken words, dialogue, voiceover, verbatim/reconstructed transcript with speaker dialogue clearly indicated)
           - audioSfx (background track mood, sound design, risers, whooshes)
           - directorNote (pacing guidance, energy level, framing tips)
        7. Key Takeaways: 3 to 5 core insights or lessons from the video.
        8. Call To Action (CTA): The closing hook, outro message, and engagement prompt.

        IMPORTANT: Return your response strictly as a JSON object matching this structure:
        {
          "videoTitle": "...",
          "channelName": "...",
          "overview": "...",
          "summary": "...",
          "hookAnalysis": "...",
          "estimatedDuration": "...",
          "tone": "...",
          "keywords": ["keyword 1", "keyword 2", "key phrase 3", "..."],
          "scenes": [
            {
              "sceneNumber": 1,
              "title": "...",
              "timestamp": "...",
              "speaker": "...",
              "visualCue": "...",
              "narrationDialogue": "...",
              "audioSfx": "...",
              "directorNote": "..."
            }
          ],
          "keyTakeaways": ["...", "..."],
          "callToAction": "..."
        }
        """.trimIndent()
    }

    private fun parseGeminiResponse(
        responseBodyString: String,
        youtubeUrl: String,
        videoId: String,
        fallbackTitle: String,
        fallbackAuthor: String,
        mode: AnalysisMode,
        actualModelName: String = mode.modelId
    ): AnalyzedVideoScript {
        val jsonRoot = JSONObject(responseBodyString)
        val candidates = jsonRoot.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            throw RuntimeException("Gemini returned no candidates in response.")
        }

        val firstCandidate = candidates.getJSONObject(0)
        val content = firstCandidate.optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        if (parts == null || parts.length() == 0) {
            throw RuntimeException("Gemini response contained no content parts.")
        }

        val textBuilder = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.getJSONObject(i)
            if (part.has("text")) {
                textBuilder.append(part.getString("text"))
            }
        }

        val rawText = textBuilder.toString().trim()
        if (rawText.isEmpty()) {
            throw RuntimeException("Empty response received from Gemini.")
        }

        // Extract JSON string from potentially markdown formatted response
        val cleanJsonString = extractJsonSubstring(rawText)

        return try {
            val scriptJson = JSONObject(cleanJsonString)
            val scenesList = mutableListOf<ScriptScene>()
            val scenesArray = scriptJson.optJSONArray("scenes")
            if (scenesArray != null) {
                for (i in 0 until scenesArray.length()) {
                    val s = scenesArray.getJSONObject(i)
                    scenesList.add(
                        ScriptScene(
                            sceneNumber = s.optInt("sceneNumber", i + 1),
                            title = s.optString("title", "Scene ${i + 1}"),
                            timestamp = s.optString("timestamp", "[--:--]"),
                            visualCue = s.optString("visualCue", ""),
                            narrationDialogue = s.optString("narrationDialogue", ""),
                            speaker = s.optString("speaker", ""),
                            audioSfx = s.optString("audioSfx", ""),
                            directorNote = s.optString("directorNote", "")
                        )
                    )
                }
            }

            val takeawaysList = mutableListOf<String>()
            val takeawaysArray = scriptJson.optJSONArray("keyTakeaways")
            if (takeawaysArray != null) {
                for (i in 0 until takeawaysArray.length()) {
                    takeawaysList.add(takeawaysArray.getString(i))
                }
            }

            val keywordsList = mutableListOf<String>()
            val keywordsArray = scriptJson.optJSONArray("keywords")
            if (keywordsArray != null) {
                for (i in 0 until keywordsArray.length()) {
                    val kw = keywordsArray.getString(i).trim()
                    if (kw.isNotEmpty()) keywordsList.add(kw)
                }
            }

            val title = scriptJson.optString("videoTitle", fallbackTitle).ifBlank { fallbackTitle }
            val author = scriptJson.optString("channelName", fallbackAuthor).ifBlank { fallbackAuthor }
            val overview = scriptJson.optString("overview", "")
            val summary = scriptJson.optString("summary", "").ifBlank { overview }
            val hook = scriptJson.optString("hookAnalysis", "")
            val duration = scriptJson.optString("estimatedDuration", "")
            val tone = scriptJson.optString("tone", "")
            val cta = scriptJson.optString("callToAction", "")

            AnalyzedVideoScript(
                id = 0,
                youtubeUrl = youtubeUrl,
                videoId = videoId,
                videoTitle = title,
                channelName = author,
                thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
                overview = overview,
                summary = summary,
                hookAnalysis = hook,
                estimatedDuration = duration,
                tone = tone,
                scenes = scenesList,
                keyTakeaways = takeawaysList,
                keywords = keywordsList,
                callToAction = cta,
                rawScriptMarkdown = rawText,
                createdAt = System.currentTimeMillis(),
                analysisModel = actualModelName
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse structured JSON from Gemini response, building fallback script", e)
            buildFallbackFromRawText(
                rawText = rawText,
                youtubeUrl = youtubeUrl,
                videoId = videoId,
                fallbackTitle = fallbackTitle,
                fallbackAuthor = fallbackAuthor,
                mode = mode
            )
        }
    }

    private fun extractJsonSubstring(text: String): String {
        var str = text.trim()
        if (str.startsWith("```json")) {
            str = str.removePrefix("```json").trim()
        } else if (str.startsWith("```")) {
            str = str.removePrefix("```").trim()
        }

        if (str.endsWith("```")) {
            str = str.removeSuffix("```").trim()
        }

        val firstBrace = str.indexOf('{')
        val lastBrace = str.lastIndexOf('}')
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return str.substring(firstBrace, lastBrace + 1)
        }
        return str
    }

    private fun buildFallbackFromRawText(
        rawText: String,
        youtubeUrl: String,
        videoId: String,
        fallbackTitle: String,
        fallbackAuthor: String,
        mode: AnalysisMode
    ): AnalyzedVideoScript {
        val lines = rawText.lines()
        val scenes = mutableListOf<ScriptScene>()
        var sceneCounter = 1

        val currentVisual = StringBuilder()
        val currentDialogue = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("[Visual:") || trimmed.startsWith("Visual:")) {
                currentVisual.append(trimmed).append("\n")
            } else if (trimmed.startsWith("[Audio:") || trimmed.startsWith("Audio:") || trimmed.startsWith("[Dialogue:") || trimmed.startsWith("Dialogue:")) {
                currentDialogue.append(trimmed).append("\n")
            }
        }

        if (scenes.isEmpty()) {
            scenes.add(
                ScriptScene(
                    sceneNumber = 1,
                    title = "Full Video Script Breakdown",
                    timestamp = "00:00 - End",
                    visualCue = if (currentVisual.isNotEmpty()) currentVisual.toString() else "Visual presentation following dialogue narrative.",
                    narrationDialogue = if (currentDialogue.isNotEmpty()) currentDialogue.toString() else rawText,
                    audioSfx = "Background audio and speech.",
                    directorNote = "Extracted from Gemini analysis."
                )
            )
        }

        return AnalyzedVideoScript(
            id = 0,
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            videoTitle = fallbackTitle,
            channelName = fallbackAuthor,
            thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
            overview = "Video script breakdown generated by ${mode.displayName}",
            hookAnalysis = "Attention hook at start of video.",
            estimatedDuration = "Dynamic",
            tone = "Informative",
            scenes = scenes,
            keyTakeaways = listOf("Detailed script breakdown available in scenes section."),
            keywords = listOf("YouTube Script", "Video Breakdown", "Dialogue", "Production", "Analysis"),
            callToAction = "Watch video or share script.",
            rawScriptMarkdown = rawText,
            createdAt = System.currentTimeMillis(),
            analysisModel = mode.modelId
        )
    }
}
