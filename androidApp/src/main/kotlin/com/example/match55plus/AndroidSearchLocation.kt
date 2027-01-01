package com.example.match55plus

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.delay

// Visar appen och ger den tillgång till telefonens mikrofon och plats. Den gemensamma koden vet inte hur Android gör.
internal fun ComponentActivity.setMatchContent(content: @Composable () -> Unit) {
    setContent {
        CompositionLocalProvider(
            LocalVoiceSession provides { rememberAndroidVoice(this@setMatchContent) },
            LocalLocationPicker provides { result -> AndroidLocationButton(result) },
            LocalLoginLocation provides { userId, result -> rememberLoginLocation(userId, result) }
        ) {
            content()
        }
    }
}

private const val permission = Manifest.permission.ACCESS_COARSE_LOCATION

// Knappen i Filter som hämtar platsen en gång. Androids fråga om lov visas först när man trycker.
@Composable
private fun AndroidLocationButton(onLocation: (Double, Double) -> Unit) {
    val context = LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val result by rememberUpdatedState(onLocation)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) loading = true
        else error = "Platsåtkomst saknas. Tillåt ungefärlig plats i telefonens appinställningar eller välj ort under Om mig."
    }

    if (loading) {
        OneLocationRequest { position ->
            if (position == null) error = unavailable
            else result(position.latitude, position.longitude)
            loading = false
        }
    }

    Button(
        onClick = {
            error = null
            if (context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) loading = true
            else launcher.launch(permission)
        },
        enabled = !loading,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)
    ) {
        Text(if (loading) "Hämtar plats…" else "Använd min nuvarande plats", fontSize = 17.sp)
    }
    error?.let { Text(it, color = Cream, fontSize = 16.sp, lineHeight = 22.sp) }
}

private const val unavailable = "Kunde inte hämta platsen. Kontrollera platstjänsterna och försök igen i Filter."

// Inställningen Plats vid inloggning. Är den på hämtas platsen varje gång man loggar in.
@Composable
private fun rememberLoginLocation(userId: String, onPosition: (Pair<Double, Double>?) -> Unit): LocationSetting {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("login_location", Context.MODE_PRIVATE) }

    // Har användaren tillåtit ungefärlig plats?
    fun permitted() = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    var enabled by remember(userId) { mutableStateOf(prefs.getBoolean(userId, false) && permitted()) }
    var loading by remember(userId) { mutableStateOf(enabled) }
    var message by remember(userId) { mutableStateOf<String?>(null) }

    // Slår på eller av och sparar valet på telefonen. Av tar också bort platsen ur appen.
    fun change(active: Boolean) {
        enabled = active
        loading = active
        message = null
        if (active) prefs.edit().putBoolean(userId, true).apply()
        else {
            prefs.edit().remove(userId).apply()
            onPosition(null)
        }
    }

    LaunchedEffect(userId) {
        if (!permitted() && prefs.contains(userId)) {
            change(false)
            message = "Tillåt ungefärlig plats för att använda funktionen igen."
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) change(true)
        else message = "Tillåt ungefärlig plats i telefonens appinställningar för att använda funktionen."
    }
    if (loading) {
        OneLocationRequest { position ->
            loading = false
            if (position != null) onPosition(position.latitude to position.longitude)
            else message = unavailable
        }
    }
    return LocationSetting(enabled, loading, message) { active ->
        if (active && !permitted()) launcher.launch(permission) else change(active)
    }
}

// Hämtar platsen en enda gång och ger upp efter 20 sekunder
@Composable
private fun OneLocationRequest(onResult: (android.location.Location?) -> Unit) {
    val context = LocalContext.current
    val result by rememberUpdatedState(onResult)
    val signal = remember { CancellationSignal() }

    // Lämnar svaret. Bara det första svaret räknas.
    fun finish(location: android.location.Location?) {
        if (signal.isCanceled) return
        signal.cancel()
        result(location)
    }
    DisposableEffect(context) {
        requestPosition(context, signal, ::finish)
        onDispose { signal.cancel() }
    }
    LaunchedEffect(Unit) {
        delay(20_000)
        finish(null)
    }
}

// Frågar Android efter platsen. Är den nyare än två minuter används den direkt, annars hämtas en ny.
@SuppressLint("MissingPermission")
private fun requestPosition(context: Context, signal: CancellationSignal, done: (android.location.Location?) -> Unit) {
    val manager = context.getSystemService(LocationManager::class.java)
    if (manager == null || context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
        done(null)
        return
    }
    try {
        if (!LocationManagerCompat.isLocationEnabled(manager)) {
            done(null)
            return
        }
        // Android begränsar även senast kända positioner till beviljad noggrannhet.
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= 31) {
                add(LocationManager.FUSED_PROVIDER)
                add(LocationManager.GPS_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
        }.filter { manager.isProviderEnabled(it) }
        val now = SystemClock.elapsedRealtimeNanos()
        val recent = providers.mapNotNull { provider ->
            try {
                manager.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            }
        }.filter { now - it.elapsedRealtimeNanos in 0L..120_000_000_000L }
            .maxByOrNull { it.elapsedRealtimeNanos }
        if (recent != null || providers.isEmpty()) {
            done(recent)
            return
        }
        // Utan nätverkspositionering kan den kombinerade tjänsten dröja.
        val provider = if (LocationManager.NETWORK_PROVIDER !in providers &&
            LocationManager.GPS_PROVIDER in providers) LocationManager.GPS_PROVIDER else providers.first()
        LocationManagerCompat.getCurrentLocation(manager, provider, signal, ContextCompat.getMainExecutor(context)) {
            done(it)
        }
    } catch (_: SecurityException) {
        done(null)
    } catch (_: IllegalArgumentException) {
        done(null)
    }
}
