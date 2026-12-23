package com.example.util

import java.util.regex.Pattern

object YouTubeUrlParser {
    private val YOUTUBE_PATTERNS = listOf(
        // Standard watch url: https://www.youtube.com/watch?v=VIDEO_ID
        Pattern.compile("(?:https?:\\/\\/)?(?:www\\.|m\\.)?youtube\\.com\\/watch\\?.*v=([a-zA-Z0-9_-]{11})"),
        // Shortened youtu.be url: https://youtu.be/VIDEO_ID
        Pattern.compile("(?:https?:\\/\\/)?youtu\\.be\\/([a-zA-Z0-9_-]{11})"),
        // Shorts url: https://www.youtube.com/shorts/VIDEO_ID
        Pattern.compile("(?:https?:\\/\\/)?(?:www\\.)?youtube\\.com\\/shorts\\/([a-zA-Z0-9_-]{11})"),
        // Embed url: https://www.youtube.com/embed/VIDEO_ID
        Pattern.compile("(?:https?:\\/\\/)?(?:www\\.)?youtube\\.com\\/embed\\/([a-zA-Z0-9_-]{11})"),
        // Live url: https://www.youtube.com/live/VIDEO_ID
        Pattern.compile("(?:https?:\\/\\/)?(?:www\\.)?youtube\\.com\\/live\\/([a-zA-Z0-9_-]{11})"),
        // Raw 11-character video ID
        Pattern.compile("^([a-zA-Z0-9_-]{11})$")
    )

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        for (pattern in YOUTUBE_PATTERNS) {
            val matcher = pattern.matcher(trimmed)
            if (matcher.find()) {
                val group = matcher.group(1)
                if (!group.isNullOrBlank()) {
                    return group
                }
            }
        }
        return null
    }

    fun getThumbnailUrl(videoId: String): String {
        return "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
    }

    fun getCanonicalWatchUrl(videoId: String): String {
        return "https://www.youtube.com/watch?v=$videoId"
    }

    data class SampleVideo(
        val title: String,
        val channel: String,
        val videoId: String,
        val category: String,
        val tag: String
    ) {
        val url: String get() = getCanonicalWatchUrl(videoId)
        val thumbnailUrl: String get() = getThumbnailUrl(videoId)
    }

    val SAMPLE_VIDEOS = listOf(
        SampleVideo(
            title = "Steve Jobs 2005 Stanford Commencement Address",
            channel = "Stanford University",
            videoId = "UF8uR6Z6KLc",
            category = "Inspirational",
            tag = "Commencement"
        ),
        SampleVideo(
            title = "Inside The World's Most High-Tech Factory",
            channel = "Veritasium",
            videoId = "20SHvU2PKsM",
            category = "Technology",
            tag = "Science/Tech"
        ),
        SampleVideo(
            title = "How To Learn Anything Fast - The Feynman Technique",
            channel = "Ali Abdaal",
            videoId = "tkm0P3b6bPg",
            category = "Productivity",
            tag = "Education"
        ),
        SampleVideo(
            title = "MKBHD - 24 Hours with Apple Vision Pro",
            channel = "Marques Brownlee",
            videoId = "dtp6bRe6FLAG",
            category = "Tech Review",
            tag = "Hardware"
        )
    )

    /**
     * Parses timestamps formatted as "01:23", "1:23:45", or ranges "00:55 - 03:45"
     * into seconds from the start of the video.
     */
    fun parseTimestampToSeconds(timestampStr: String): Int {
        val clean = timestampStr.trim()
        if (clean.isEmpty()) return 0

        // If it's a range like "00:55 - 03:45", pick the start
        val firstPart = clean.split("-", "—", "to").first().trim()

        val timePattern = Pattern.compile("(\\d{1,2}):(\\d{2})(?::(\\d{2}))?")
        val matcher = timePattern.matcher(firstPart)
        if (matcher.find()) {
            val part1 = matcher.group(1)?.toIntOrNull() ?: 0
            val part2 = matcher.group(2)?.toIntOrNull() ?: 0
            val part3 = matcher.group(3)?.toIntOrNull()

            return if (part3 != null) {
                // HH:MM:SS
                part1 * 3600 + part2 * 60 + part3
            } else {
                // MM:SS
                part1 * 60 + part2
            }
        }

        // Check if raw integer seconds
        return clean.filter { it.isDigit() }.toIntOrNull() ?: 0
    }

    fun formatSeconds(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%02d:%02d", minutes, secs)
        }
    }
}
