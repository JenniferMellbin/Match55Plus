package com.example.match55plus

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

// Slår på och av notiser. Android frågar själv om lov första gången.
@Composable
fun rememberAndroidNotices(): NoticeSwitch {
    val context = LocalContext.current.applicationContext
    val settings = remember { NoticeSettings(context) }
    var enabled by remember { mutableStateOf(settings.enabled && settings.isAllowed()) }
    var denied by remember { mutableStateOf(false) }

    // Sparar valet och uppdaterar knappen
    fun change(value: Boolean) {
        settings.change(value)
        enabled = value
        denied = false
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) change(true) else denied = true
    }
    return NoticeSwitch(enabled, denied) { wanted ->
        if (wanted && Build.VERSION.SDK_INT >= 33 && !settings.isAllowed()) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            change(wanted)
        }
    }
}
