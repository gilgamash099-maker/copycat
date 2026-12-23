package com.example.data.mock

import com.example.data.model.AnalyzedVideoScript
import com.example.data.model.ScriptScene

object DemoScriptProvider {
    fun createSampleScript(videoId: String, title: String, channel: String, url: String): AnalyzedVideoScript {
        return when (videoId) {
            "UF8uR6Z6KLc" -> AnalyzedVideoScript(
                id = 0,
                youtubeUrl = url,
                videoId = videoId,
                videoTitle = "Steve Jobs 2005 Stanford Commencement Address",
                channelName = "Stanford University",
                thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
                overview = "In this historic 15-minute speech, Steve Jobs reflects on his life through three stories: connecting the dots, love and loss, and death, urging graduates to pursue what they love.",
                hookAnalysis = "Jobs immediately humbles himself by admitting he never graduated from college, instantly winning the audience's warmth and curiosity with self-deprecating honesty.",
                estimatedDuration = "14:32",
                tone = "Intimate, reflective, inspirational, profound",
                scenes = listOf(
                    ScriptScene(
                        sceneNumber = 1,
                        title = "The Humble Introduction",
                        timestamp = "00:00 - 00:54",
                        visualCue = "[Visual: Wide shot of Stanford amphitheater, graduates in caps and gowns. Cut to Steve Jobs at wooden podium in black graduation robe.]",
                        narrationDialogue = "[Steve Jobs]: 'I am honored to be with you today at your commencement from one of the finest universities in the world. Truth be told, I never graduated from college. This is the closest I've ever gotten to a college graduation. Today I want to tell you three stories from my life. That's it. No big deal. Just three stories.'",
                        audioSfx = "[Audio: Soft morning outdoor ambience, warm laughter and applause from the audience]",
                        directorNote = "Deliver casually with warm smile and natural cadence. Grounded posture."
                    ),
                    ScriptScene(
                        sceneNumber = 2,
                        title = "Story 1: Connecting the Dots & Calligraphy",
                        timestamp = "00:55 - 03:45",
                        visualCue = "[Visual: Medium close-up on Jobs. Subtle archival overlay of Reed College campus and serif typography samples.]",
                        narrationDialogue = "[Steve Jobs]: 'The first story is about connecting the dots. I dropped out of Reed College after the first 6 months, but then stayed around as a drop-in for another 18 months... Reed College at that time offered perhaps the best calligraphy instruction in the country. I learned about serif and sans serif typefaces, about varying the amount of space between different letter combinations... Ten years later, when we were designing the first Macintosh computer, it all came back to me. And we designed it all into the Mac.'",
                        audioSfx = "[Audio: Subtle acoustic ambient warmth, focused audio clarity]",
                        directorNote = "Storytelling rhythm, earnest nostalgia."
                    ),
                    ScriptScene(
                        sceneNumber = 3,
                        title = "Story 2: Love, Loss & Getting Fired from Apple",
                        timestamp = "03:46 - 08:12",
                        visualCue = "[Visual: Side angle camera profile. Jobs pauses, looking out at the crowd.]",
                        narrationDialogue = "[Steve Jobs]: 'My second story is about love and loss. I was lucky — I found what I loved to do early in life. Woz and I started Apple in my parents' garage when I was 20... Then at 30, I got fired. How can you get fired from a company you started? ... Getting fired from Apple was the best thing that could have ever happened to me. The heaviness of being successful was replaced by the lightness of being a beginner again. It freed me to enter one of the most creative periods of my life.'",
                        audioSfx = "[Audio: Silence, pin-drop quiet from crowd, rhythmic breath]",
                        directorNote = "Dramatic pause before 'getting fired'. Vulnerable and empowering shift."
                    ),
                    ScriptScene(
                        sceneNumber = 4,
                        title = "Story 3: Death as Life's Change Agent",
                        timestamp = "08:13 - 12:40",
                        visualCue = "[Visual: Tight close-up on Jobs' eyes. Soft natural sunlight striking his spectacles.]",
                        narrationDialogue = "[Steve Jobs]: 'My third story is about death. When I was 17, I read a quote that went something like: If you live each day as if it was your last, someday you'll most certainly be right... Remembering that you are going to die is the best way I know to avoid the trap of thinking you have something to lose. You are already naked. There is no reason not to follow your heart.'",
                        audioSfx = "[Audio: Low resonant natural acoustics]",
                        directorNote = "Solemn, intimate delivery, high moral gravity."
                    ),
                    ScriptScene(
                        sceneNumber = 5,
                        title = "The Climax: Stay Hungry, Stay Foolish",
                        timestamp = "12:41 - 14:32",
                        visualCue = "[Visual: Slow camera pull-out to wide stadium as Jobs delivers the final benediction. Students leaning forward in seats.]",
                        narrationDialogue = "[Steve Jobs]: 'On the back cover of their final issue was a photograph of an early morning country road, the kind you might find yourself hitchhiking on if you were so adventurous. Beneath it were the words: Stay Hungry. Stay Foolish. It was their farewell message as they signed off... And I have always wished that for myself. And now, as you graduate to begin anew, I wish that for you. Stay Hungry. Stay Foolish. Thank you all very much.'",
                        audioSfx = "[Audio: Sustained thunderous applause and standing ovation swelling across Stanford Stadium]",
                        directorNote = "End on resonant pause before stepping back from microphone."
                    )
                ),
                keyTakeaways = listOf(
                    "You cannot connect the dots looking forward; you can only connect them looking backward.",
                    "Your work is going to fill a large part of your life, and the only way to be truly satisfied is to do what you believe is great work.",
                    "Death is very likely the single best invention of Life. It clears out the old to make way for the new.",
                    "Stay Hungry. Stay Foolish."
                ),
                keywords = listOf(
                    "Connecting The Dots",
                    "Reed College",
                    "Calligraphy",
                    "Macintosh",
                    "Pixar",
                    "Love and Loss",
                    "Death as Change Agent",
                    "Stay Hungry Stay Foolish"
                ),
                callToAction = "Follow your curiosity and intuition, do not settle for a career that doesn't ignite passion.",
                rawScriptMarkdown = "# Steve Jobs 2005 Stanford Commencement Address\n\nFull script breakdown with 5 scenes and timestamps.",
                createdAt = System.currentTimeMillis(),
                analysisModel = "gemini-3.1-pro-preview"
            )
            else -> AnalyzedVideoScript(
                id = 0,
                youtubeUrl = url,
                videoId = videoId,
                videoTitle = title.ifBlank { "YouTube Video Script Breakdown" },
                channelName = channel.ifBlank { "Creator" },
                thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
                overview = "A comprehensive script breakdown of '$title' analyzing visual pacing, dialogue structure, camera setups, and audience engagement retention.",
                hookAnalysis = "High-energy opening hook designed to grab attention within 5 seconds with a high-contrast visual cue and provocative question.",
                estimatedDuration = "08:45",
                tone = "Engaging, analytical, cinematic, fast-paced",
                scenes = listOf(
                    ScriptScene(
                        sceneNumber = 1,
                        title = "The Hook & Opening Premise",
                        timestamp = "00:00 - 00:35",
                        visualCue = "[Visual: Fast-paced dynamic cuts, close-up on host addressing the lens, rapid kinetic typography text overlays]",
                        narrationDialogue = "[Host]: 'What if everything you were told about this was completely wrong? Today, we are breaking down the exact mechanics nobody talks about.'",
                        audioSfx = "[Audio: Modern punchy electronic beat drop, subtle camera shutter click FX]",
                        directorNote = "Maintain brisk eye-contact, snap transitions on beats."
                    ),
                    ScriptScene(
                        sceneNumber = 2,
                        title = "Setting Up the Conflict & Problem",
                        timestamp = "00:36 - 02:15",
                        visualCue = "[Visual: Over-the-shoulder B-roll demonstrating the frustration or challenge. Screen graphics showing side-by-side data]",
                        narrationDialogue = "[Host]: 'Most people start with the obvious approach. But look at what happens when you test it under real conditions...'",
                        audioSfx = "[Audio: Tension-building bassline, muffled synth pad]",
                        directorNote = "Shift from high energy to thoughtful inquiry."
                    ),
                    ScriptScene(
                        sceneNumber = 3,
                        title = "The Core Breakthrough / Solution",
                        timestamp = "02:16 - 05:40",
                        visualCue = "[Visual: Clean high-key studio lighting, tabletop demonstration or code/concept walkthrough. Clear zoomed callouts]",
                        narrationDialogue = "[Host]: 'Here is the secret. When you flip the process in reverse, three key things happen immediately...'",
                        audioSfx = "[Audio: Uplifting melodic synth progression, bright high-hats]",
                        directorNote = "Crisp, explanatory, authoritative."
                    ),
                    ScriptScene(
                        sceneNumber = 4,
                        title = "Practical Application & Results",
                        timestamp = "05:41 - 07:30",
                        visualCue = "[Visual: Real-world case study footage, before-and-after comparison split screen]",
                        narrationDialogue = "[Host]: 'Let's put this into practice right now. Notice how much faster and cleaner the result is when you follow these three steps.'",
                        audioSfx = "[Audio: High tempo resolution groove]",
                        directorNote = "Practical reassurance, encourage active note-taking."
                    ),
                    ScriptScene(
                        sceneNumber = 5,
                        title = "Outro, Summary & Call to Action",
                        timestamp = "07:31 - 08:45",
                        visualCue = "[Visual: Host smiles to camera, end-card graphics fade in with related video thumbnails and subscribe prompt]",
                        narrationDialogue = "[Host]: 'If you found this breakdown valuable, hit subscribe and check out the companion video linked right here on screen. Catch you in the next one!'",
                        audioSfx = "[Audio: Outro music theme fades out smoothly]",
                        directorNote = "Upbeat, warm, clear CTA gestures towards screen graphics."
                    )
                ),
                keyTakeaways = listOf(
                    "Strong visual hooks in the first 5 seconds maximize viewer retention.",
                    "Clear problem-solution framing keeps the audience engaged throughout the middle block.",
                    "Concrete examples and B-roll callouts reinforce educational clarity.",
                    "Direct outro with targeted next step drives subscriber conversion."
                ),
                keywords = listOf(
                    "Video Retention",
                    "Visual Hooks",
                    "Storytelling",
                    "Cinematic Pacing",
                    "Audience Engagement",
                    "Scene Breakdown"
                ),
                callToAction = "Subscribe to channel, leave feedback in comments, and check out linked playlist.",
                rawScriptMarkdown = "# $title\n\nDetailed script breakdown.",
                createdAt = System.currentTimeMillis(),
                analysisModel = "gemini-3.1-pro-preview"
            )
        }
    }
}
