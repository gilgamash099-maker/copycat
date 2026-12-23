package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptFormat
import java.io.File
import java.io.FileOutputStream

object ScriptExportHelper {

    fun generateFormattedScriptText(
        script: AnalyzedVideoScript,
        format: ScriptFormat = ScriptFormat.FULL_SCREENPLAY
    ): String {
        return when (format) {
            ScriptFormat.TWO_COLUMN_AV -> buildTwoColumnAvText(script)
            ScriptFormat.FULL_SCREENPLAY -> buildFullScreenplayText(script)
            ScriptFormat.SUMMARY_BULLETS -> buildSummaryBulletsText(script)
        }
    }

    private fun buildFullScreenplayText(script: AnalyzedVideoScript): String = buildString {
        appendLine("TITLE: ${script.videoTitle.uppercase()}")
        appendLine("URL: ${script.youtubeUrl}")
        appendLine("CHANNEL: ${script.channelName}")
        appendLine("DURATION: ${script.estimatedDuration} | TONE: ${script.tone}")
        appendLine("======================================================================")
        appendLine()

        if (script.overview.isNotBlank()) {
            appendLine("LOGLINE & OVERVIEW:")
            appendLine(script.overview)
            appendLine()
        }

        if (script.summary.isNotBlank()) {
            appendLine("BRIEF SUMMARY:")
            appendLine(script.summary)
            appendLine()
        }

        appendLine("=========================== SCENE BREAKDOWN ===========================")
        appendLine()

        for (scene in script.scenes) {
            val ts = if (scene.timestamp.isNotBlank()) " - [${scene.timestamp}]" else ""
            appendLine("SCENE ${scene.sceneNumber}: ${scene.title.uppercase()}$ts")
            appendLine("----------------------------------------------------------------------")

            if (scene.visualCue.isNotBlank()) {
                appendLine("[ACTION / VISUAL CUE]")
                appendLine(scene.visualCue)
                appendLine()
            }

            if (scene.narrationDialogue.isNotBlank()) {
                val speakerLabel = if (scene.speaker.isNotBlank()) scene.speaker.uppercase() else "SPEAKER"
                appendLine(speakerLabel.padStart((speakerLabel.length + 30) / 2))
                appendLine(scene.narrationDialogue)
                appendLine()
            }

            if (scene.audioSfx.isNotBlank()) {
                appendLine("(SOUND FX / MUSIC: ${scene.audioSfx})")
                appendLine()
            }

            if (scene.directorNote.isNotBlank()) {
                appendLine("(DIRECTOR'S NOTE: ${scene.directorNote})")
                appendLine()
            }
            appendLine()
        }

        if (script.keyTakeaways.isNotEmpty()) {
            appendLine("============================ KEY TAKEAWAYS ============================")
            for ((index, point) in script.keyTakeaways.withIndex()) {
                appendLine("${index + 1}. $point")
            }
            appendLine()
        }

        if (script.callToAction.isNotBlank()) {
            appendLine("============================ CALL TO ACTION ============================")
            appendLine(script.callToAction)
            appendLine()
        }
    }

    private fun buildTwoColumnAvText(script: AnalyzedVideoScript): String = buildString {
        appendLine("================================================================================")
        appendLine("                    TWO-COLUMN AUDIO / VISUAL (A/V) SCRIPT                     ")
        appendLine("Project: ${script.videoTitle}")
        appendLine("Source: ${script.youtubeUrl} | Creator: ${script.channelName}")
        appendLine("Estimated Runtime: ${script.estimatedDuration} | Vibe: ${script.tone}")
        appendLine("================================================================================")
        appendLine()

        if (script.overview.isNotBlank()) {
            appendLine("PROJECT OVERVIEW:")
            appendLine(script.overview)
            appendLine()
        }

        appendLine(String.format("%-6s | %-12s | %-28s | %s", "SCENE", "TIME", "VIDEO / VISUAL CUE", "AUDIO / DIALOGUE / SFX"))
        appendLine("".padEnd(80, '-'))

        for (scene in script.scenes) {
            appendLine(String.format("SCN %-2d | %-12s | %-28s | %s",
                scene.sceneNumber,
                scene.timestamp.take(12),
                scene.title.take(28),
                if (scene.speaker.isNotBlank()) "[${scene.speaker}]" else ""
            ))
            if (scene.visualCue.isNotBlank()) {
                appendLine("       |              | VISUAL: ${scene.visualCue}")
            }
            if (scene.narrationDialogue.isNotBlank()) {
                appendLine("       |              | AUDIO:  ${scene.narrationDialogue}")
            }
            if (scene.audioSfx.isNotBlank()) {
                appendLine("       |              | SFX:    ${scene.audioSfx}")
            }
            appendLine("".padEnd(80, '.'))
        }

        if (script.keyTakeaways.isNotEmpty()) {
            appendLine()
            appendLine("KEY TAKEAWAYS & LESSONS:")
            for (t in script.keyTakeaways) {
                appendLine("• $t")
            }
        }
    }

    private fun buildSummaryBulletsText(script: AnalyzedVideoScript): String = buildString {
        appendLine("================================================================================")
        appendLine("                        VIDEO SCRIPT SUMMARY & BULLET POINTS                    ")
        appendLine("Video: ${script.videoTitle}")
        appendLine("Link: ${script.youtubeUrl} | Channel: ${script.channelName}")
        appendLine("Runtime: ${script.estimatedDuration} | Tone: ${script.tone}")
        appendLine("================================================================================")
        appendLine()

        if (script.overview.isNotBlank()) {
            appendLine("EXECUTIVE OVERVIEW:")
            appendLine(script.overview)
            appendLine()
        }

        if (script.summary.isNotBlank()) {
            appendLine("CORE ARGUMENTS & CONCLUSIONS:")
            appendLine(script.summary)
            appendLine()
        }

        if (script.hookAnalysis.isNotBlank()) {
            appendLine("HOOK ANALYSIS (RETENTION STRATEGY):")
            appendLine("• ${script.hookAnalysis}")
            appendLine()
        }

        appendLine("CHRONOLOGICAL SCENE BREAKDOWN (BULLET POINTS):")
        for (scene in script.scenes) {
            val speakerInfo = if (scene.speaker.isNotBlank()) " (${scene.speaker})" else ""
            appendLine("• [${scene.timestamp}] Scene ${scene.sceneNumber}: ${scene.title}$speakerInfo")
            if (scene.narrationDialogue.isNotBlank()) {
                appendLine("    Quote/Dialogue: \"${scene.narrationDialogue.take(180)}\"")
            }
            if (scene.visualCue.isNotBlank()) {
                appendLine("    Action: ${scene.visualCue.take(140)}")
            }
        }
        appendLine()

        if (script.keyTakeaways.isNotEmpty()) {
            appendLine("CORE INSIGHTS & TAKEAWAYS:")
            for (takeaway in script.keyTakeaways) {
                appendLine("• $takeaway")
            }
            appendLine()
        }

        if (script.callToAction.isNotBlank()) {
            appendLine("CLOSING CALL TO ACTION:")
            appendLine("• ${script.callToAction}")
        }
    }

    /**
     * Creates a text file (.txt) in app cache and launches Android Share Sheet
     */
    fun shareAsTextFile(
        context: Context,
        script: AnalyzedVideoScript,
        format: ScriptFormat = ScriptFormat.FULL_SCREENPLAY
    ) {
        try {
            val scriptsDir = File(context.cacheDir, "scripts").apply { mkdirs() }
            val sanitizedTitle = script.videoTitle.replace("[^a-zA-Z0-9_ -]".toRegex(), "").take(30).trim()
            val fileName = "script_${if (sanitizedTitle.isNotBlank()) sanitizedTitle else script.videoId}.txt"
            val file = File(scriptsDir, fileName)

            val textContent = generateFormattedScriptText(script, format)
            FileOutputStream(file).use { out ->
                out.write(textContent.toByteArray(Charsets.UTF_8))
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Script: ${script.videoTitle} (${format.title})")
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, textContent)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Export Script as Text File"))
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to direct text share
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Script: ${script.videoTitle}")
                putExtra(Intent.EXTRA_TEXT, generateFormattedScriptText(script, format))
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Video Script"))
        }
    }

    /**
     * Generates a multi-page PDF document and launches Android Share Sheet
     */
    fun shareAsPdfFile(
        context: Context,
        script: AnalyzedVideoScript,
        format: ScriptFormat = ScriptFormat.FULL_SCREENPLAY
    ) {
        try {
            val scriptsDir = File(context.cacheDir, "scripts").apply { mkdirs() }
            val sanitizedTitle = script.videoTitle.replace("[^a-zA-Z0-9_ -]".toRegex(), "").take(30).trim()
            val fileName = "script_${if (sanitizedTitle.isNotBlank()) sanitizedTitle else script.videoId}.pdf"
            val file = File(scriptsDir, fileName)

            val pdfDocument = PdfDocument()
            val pageWidth = 595 // A4 standard width in points
            val pageHeight = 842 // A4 standard height in points
            val margin = 40f
            val maxContentWidth = (pageWidth - margin * 2).toInt()

            val textContent = generateFormattedScriptText(script, format)
            val lines = textContent.split("\n")

            val titlePaint = Paint().apply {
                color = Color.rgb(20, 20, 30)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val normalPaint = Paint().apply {
                color = Color.rgb(40, 40, 50)
                textSize = 9.5f
                typeface = Typeface.MONOSPACE
                isAntiAlias = true
            }

            val headerPaint = Paint().apply {
                color = Color.rgb(220, 38, 38)
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var currentY = margin + 15f

            // Draw Header on first page
            canvas.drawText("VIDEO SCRIPT: ${script.videoTitle.take(45)}", margin, currentY, titlePaint)
            currentY += 16f
            canvas.drawText("Format: ${format.title} | Channel: ${script.channelName.take(35)}", margin, currentY, headerPaint)
            currentY += 20f

            for (rawLine in lines) {
                // Word wrap long lines to fit page width
                val wrappedLines = wrapText(rawLine, normalPaint, maxContentWidth.toFloat())

                for (wLine in wrappedLines) {
                    if (currentY > pageHeight - margin) {
                        pdfDocument.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        currentY = margin + 15f

                        // Page number indicator on header
                        val pageNumStr = "Page $pageNumber"
                        canvas.drawText(pageNumStr, pageWidth - margin - 45f, margin, normalPaint)
                    }

                    val isSectionHeader = wLine.startsWith("SCENE") || wLine.startsWith("===") || wLine.startsWith("PROJECT")
                    val paintToUse = if (isSectionHeader) headerPaint else normalPaint

                    canvas.drawText(wLine, margin, currentY, paintToUse)
                    currentY += 13f
                }
            }

            pdfDocument.finishPage(page)

            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_SUBJECT, "PDF Script: ${script.videoTitle} (${format.title})")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Export Script as PDF"))
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to sharing as text
            shareAsTextFile(context, script, format)
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isEmpty()) return listOf("")
        if (paint.measureText(text) <= maxWidth) return listOf(text)

        val words = text.split(" ")
        val result = mutableListOf<String>()
        val currentLine = StringBuilder()

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine.clear()
                currentLine.append(testLine)
            } else {
                if (currentLine.isNotEmpty()) {
                    result.add(currentLine.toString())
                    currentLine.clear()
                }
                // If single word is longer than maxWidth, hard wrap it
                if (paint.measureText(word) > maxWidth) {
                    var subWord = word
                    while (paint.measureText(subWord) > maxWidth && subWord.length > 1) {
                        var end = subWord.length - 1
                        while (end > 0 && paint.measureText(subWord.substring(0, end)) > maxWidth) {
                            end--
                        }
                        result.add(subWord.substring(0, end))
                        subWord = subWord.substring(end)
                    }
                    currentLine.append(subWord)
                } else {
                    currentLine.append(word)
                }
            }
        }
        if (currentLine.isNotEmpty()) {
            result.add(currentLine.toString())
        }
        return result
    }
}
