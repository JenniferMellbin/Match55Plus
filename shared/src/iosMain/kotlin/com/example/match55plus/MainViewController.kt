package com.example.match55plus

import androidx.compose.ui.window.ComposeUIViewController
import kotlin.experimental.ExperimentalNativeApi
import platform.Foundation.NSProcessInfo

// Startar appens gemensamma skärmar på iPhone
fun MainViewController() = ComposeUIViewController {
    when (val page = screenshotPage()) {
        // Inloggningen är inte kopplad på iPhone än, så där öppnas provversionen
        null -> DemoApp()
        else -> TestModeApp(startScreen = page)
    }
}

// Sidan som GitHub vill ta en skärmbild av, eller null när appen används som vanligt.
// Fungerar bara i testversioner, aldrig i appen som släpps.
@OptIn(ExperimentalNativeApi::class)
private fun screenshotPage(): AppScreen? {
    if (!kotlin.native.Platform.isDebugBinary) return null
    val name = NSProcessInfo.processInfo.environment["MATCH55_DEMO"] as? String
    return AppScreen.entries.find { it.name == name }
}
