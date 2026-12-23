package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptScene
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "saved_scripts")
data class ScriptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val youtubeUrl: String,
    val videoId: String,
    val videoTitle: String,
    val channelName: String,
    val thumbnailUrl: String,
    val overview: String,
    val summary: String = "",
    val hookAnalysis: String,
    val estimatedDuration: String,
    val tone: String,
    val scenesJson: String,
    val keyTakeawaysJson: String,
    val keywordsJson: String = "[]",
    val callToAction: String,
    val rawScriptMarkdown: String,
    val createdAt: Long = System.currentTimeMillis(),
    val analysisModel: String
) {
    fun toAnalyzedVideoScript(): AnalyzedVideoScript {
        val parsedScenes = mutableListOf<ScriptScene>()
        try {
            val array = JSONArray(scenesJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                parsedScenes.add(
                    ScriptScene(
                        sceneNumber = obj.optInt("sceneNumber", i + 1),
                        title = obj.optString("title", "Scene ${i + 1}"),
                        timestamp = obj.optString("timestamp", ""),
                        visualCue = obj.optString("visualCue", ""),
                        narrationDialogue = obj.optString("narrationDialogue", ""),
                        speaker = obj.optString("speaker", ""),
                        audioSfx = obj.optString("audioSfx", ""),
                        directorNote = obj.optString("directorNote", "")
                    )
                )
            }
        } catch (_: Exception) {}

        val parsedTakeaways = mutableListOf<String>()
        try {
            val array = JSONArray(keyTakeawaysJson)
            for (i in 0 until array.length()) {
                parsedTakeaways.add(array.getString(i))
            }
        } catch (_: Exception) {}

        val parsedKeywords = mutableListOf<String>()
        try {
            val array = JSONArray(keywordsJson)
            for (i in 0 until array.length()) {
                parsedKeywords.add(array.getString(i))
            }
        } catch (_: Exception) {}

        return AnalyzedVideoScript(
            id = id,
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            videoTitle = videoTitle,
            channelName = channelName,
            thumbnailUrl = thumbnailUrl,
            overview = overview,
            summary = summary.ifBlank { overview },
            hookAnalysis = hookAnalysis,
            estimatedDuration = estimatedDuration,
            tone = tone,
            scenes = parsedScenes,
            keyTakeaways = parsedTakeaways,
            keywords = parsedKeywords,
            callToAction = callToAction,
            rawScriptMarkdown = rawScriptMarkdown,
            createdAt = createdAt,
            analysisModel = analysisModel
        )
    }

    companion object {
        fun fromModel(model: AnalyzedVideoScript): ScriptEntity {
            val scenesArray = JSONArray()
            for (scene in model.scenes) {
                val obj = JSONObject()
                obj.put("sceneNumber", scene.sceneNumber)
                obj.put("title", scene.title)
                obj.put("timestamp", scene.timestamp)
                obj.put("visualCue", scene.visualCue)
                obj.put("narrationDialogue", scene.narrationDialogue)
                obj.put("speaker", scene.speaker)
                obj.put("audioSfx", scene.audioSfx)
                obj.put("directorNote", scene.directorNote)
                scenesArray.put(obj)
            }

            val takeawaysArray = JSONArray()
            for (t in model.keyTakeaways) {
                takeawaysArray.put(t)
            }

            val keywordsArray = JSONArray()
            for (k in model.keywords) {
                keywordsArray.put(k)
            }

            return ScriptEntity(
                id = model.id,
                youtubeUrl = model.youtubeUrl,
                videoId = model.videoId,
                videoTitle = model.videoTitle,
                channelName = model.channelName,
                thumbnailUrl = model.thumbnailUrl,
                overview = model.overview,
                summary = model.summary,
                hookAnalysis = model.hookAnalysis,
                estimatedDuration = model.estimatedDuration,
                tone = model.tone,
                scenesJson = scenesArray.toString(),
                keyTakeawaysJson = takeawaysArray.toString(),
                keywordsJson = keywordsArray.toString(),
                callToAction = model.callToAction,
                rawScriptMarkdown = model.rawScriptMarkdown,
                createdAt = model.createdAt,
                analysisModel = model.analysisModel
            )
        }
    }
}
