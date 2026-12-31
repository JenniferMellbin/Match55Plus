package com.example.match55plus

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Androids egen ruta där man väljer var filen ska sparas. Appen får bara skriva i just den filen.
@Composable
fun rememberAndroidFileSaver(onResult: (Boolean?) -> Unit): (String, String) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    var waiting by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri ->
        val content = waiting
        waiting = null
        if (uri == null) {
            currentOnResult(null)
        } else {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).use {
                            it.write(checkNotNull(content).toByteArray())
                        }
                    }.isSuccess
                }
                currentOnResult(saved)
            }
        }
    }
    return { name, content ->
        waiting = content
        if (runCatching { launcher.launch(name) }.isFailure) {
            waiting = null
            currentOnResult(false)
        }
    }
}
