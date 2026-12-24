package mz.pridebet.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class NativeMenuTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private fun menu() {
        rule.waitUntil(15_000) { rule.onAllNodesWithTag("main-menu").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("main-menu").performClick()
    }
    private fun aviator() { menu(); rule.onNodeWithTag("menu-aviator").performClick() }
    private fun clock() { menu(); rule.onNodeWithTag("menu-clock").performClick() }
    private fun screenshot(name: String) {
        rule.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        val directory = File(instrumentation.targetContext.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
    @Test fun menuShowsBothRequestedOptions() {
        menu()
        rule.onNodeWithText("1 - Aviator").assertIsDisplayed()
        rule.onNodeWithText("2 - Horário Flutuante").assertIsDisplayed()
        screenshot("01-menu")
    }
    @Test fun aviatorHasNoInventedLiveData() {
        aviator()
        rule.onNodeWithTag("game-unavailable").assertIsDisplayed()
        rule.onNodeWithTag("no-multiplier").assertTextEquals("—")
        rule.onNodeWithText("Sem feed de rondas").assertIsDisplayed()
        screenshot("02-aviator")
    }
    @Test fun bettingControlsStayDisabled() {
        aviator()
        rule.onNodeWithTag("bet-1").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithTag("cashout-1").assertIsNotEnabled()
        rule.onNodeWithTag("bet-2").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithTag("cashout-2").assertIsNotEnabled()
    }
    @Test fun loggedOutAccountCannotInitializeGame() {
        aviator()
        rule.onNodeWithTag("initialize-game").performScrollTo().assertTextContains("Ir para login")
        rule.onNodeWithTag("initialize-game").performClick()
        rule.onNodeWithTag("aviator-screen").assertDoesNotExist()
    }
    @Test fun clockIsFloatingAndPersistsAcrossScreens() {
        clock()
        rule.onNodeWithTag("floating-clock").assertIsDisplayed()
        aviator()
        rule.onNodeWithTag("floating-clock").assertIsDisplayed()
        rule.onNodeWithTag("floating-clock").performTouchInput { swipe(center, center + androidx.compose.ui.geometry.Offset(-70f, 160f)) }
        rule.onNodeWithTag("floating-clock").assertIsDisplayed()
        screenshot("03-floating-clock")
    }
    @Test fun clockCanBeClosed() {
        clock()
        rule.onNodeWithTag("close-clock").performClick()
        rule.onNodeWithTag("floating-clock").assertDoesNotExist()
    }
    @Test fun menuCanDisableClock() {
        clock(); clock()
        rule.onNodeWithTag("floating-clock").assertDoesNotExist()
    }
    @Test fun nativeBackReturnsToAccount() {
        aviator()
        rule.onNodeWithContentDescription("Voltar à conta").performClick()
        rule.onNodeWithTag("aviator-screen").assertDoesNotExist()
        rule.onNodeWithTag("main-menu").assertIsDisplayed()
    }
}
