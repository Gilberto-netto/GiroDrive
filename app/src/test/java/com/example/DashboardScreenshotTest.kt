package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.DashboardScreen
import com.example.data.RideRepository
import com.example.data.AppDatabase
import com.example.ui.GiroViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.github.takahirom.roborazzi.captureRoboImage

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h800dp-xxhdpi")
class DashboardScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun dashboard_screenshot() {
    val context = RuntimeEnvironment.getApplication()
    val database = AppDatabase.getDatabase(context)
    val repository = RideRepository(database.rideDao())
    val viewModel = GiroViewModel(repository)
    composeTestRule.setContent { MyApplicationTheme { DashboardScreen(viewModel = viewModel, onNavigateToAnalyze = {}, onNavigateToSettings = {}) } }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/dashboard.png")
  }
}
