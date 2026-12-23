package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.ScriptScene
import com.example.ui.components.SceneCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val sampleScene = ScriptScene(
      sceneNumber = 1,
      title = "The Cold Open Hook",
      timestamp = "00:00 - 00:35",
      visualCue = "[Visual: Close up on speaker with dynamic kinetic typography]",
      narrationDialogue = "[Host]: 'What if everything you knew about this was wrong?'",
      audioSfx = "Upbeat electronic bass swell",
      directorNote = "High vocal energy"
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        SceneCard(scene = sampleScene)
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

