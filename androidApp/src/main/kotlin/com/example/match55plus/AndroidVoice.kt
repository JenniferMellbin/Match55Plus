package com.example.match55plus

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.MediaDataSource
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.io.File
import java.io.RandomAccessFile
import kotlinx.coroutines.delay

// Frågar om mikrofonen och stoppar ljudet när man lämnar appen eller samtalet
@Composable
internal fun rememberAndroidVoice(activity: ComponentActivity): VoiceSession {
    val session = remember(activity) { AndroidVoice(activity) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) session.start() else session.denied()
    }
    DisposableEffect(session) {
        session.request = { permission.launch(Manifest.permission.RECORD_AUDIO) }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) session.pause()
        }
        activity.lifecycle.addObserver(observer)
        onDispose {
            activity.lifecycle.removeObserver(observer)
            session.request = null
            session.discard()
        }
    }
    LaunchedEffect(session, session.recording) {
        while (session.recording) {
            delay(150)
            session.tick()
        }
    }
    return session
}

// Spelar in med telefonens mikrofon. Ljudet finns bara i minnet tills det skickas.
private class AndroidVoice(private val activity: ComponentActivity) : VoiceSession {
    var request: (() -> Unit)? = null
    private var recorder: MediaRecorder? = null
    private var output: RandomAccessFile? = null
    private var player: MediaPlayer? = null
    private var started = 0L
    override var recording by mutableStateOf(false)
    override var elapsed by mutableIntStateOf(0)
    override var draft by mutableStateOf<VoiceClip?>(null)
    override var playing by mutableStateOf<VoiceClip?>(null)
    override var error by mutableStateOf<String?>(null)

    // Börjar spela in, eller frågar först om appen får använda mikrofonen
    override fun record() {
        if (recording || draft != null) return
        if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
        else request?.invoke()
    }

    // Visas när användaren har sagt nej till mikrofonen
    fun denied() {
        error = "Mikrofonen behöver tillåtas i telefonens appinställningar. Du kan fortfarande skriva."
    }

    // Startar mikrofonen och ställer in ljudets kvalitet och längsta tid
    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    fun start() {
        if (request == null || recording || draft != null || !activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        discard()
        try {
            // Ta bort filnamnet direkt. Bara den öppna filbeskrivaren håller ljudet kvar.
            val file = File.createTempFile("voice-", ".m4a", activity.cacheDir)
            val handle = try { RandomAccessFile(file, "rw") } finally { file.delete() }
            output = handle
            check(!file.exists())
            val mic = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(activity) else MediaRecorder()
            recorder = mic
            mic.setAudioSource(MediaRecorder.AudioSource.MIC)
            mic.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mic.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mic.setAudioChannels(1)
            mic.setAudioSamplingRate(16000)
            mic.setAudioEncodingBitRate(24000)
            mic.setOutputFile(handle.fd)
            mic.setMaxDuration(MAX_VOICE_SECONDS * 1000)
            mic.setOnInfoListener { source, code, _ ->
                if (source === recorder && code == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) stop()
            }
            mic.setOnErrorListener { source, _, _ ->
                if (source === recorder) {
                    discard()
                    error = "Inspelningen avbröts. Försök igen."
                }
            }
            mic.prepare()
            mic.start()
            started = SystemClock.elapsedRealtime()
            elapsed = 0
            recording = true
        } catch (_: Exception) {
            discard()
            error = "Kunde inte starta mikrofonen. Stäng andra appar som använder den och försök igen."
        }
    }

    // Räknar sekunderna medan man pratar och stoppar när tiden är slut
    fun tick() {
        if (!recording) return
        elapsed = ((SystemClock.elapsedRealtime() - started) / 1000).toInt()
        if (elapsed >= MAX_VOICE_SECONDS) stop()
    }

    // Avslutar inspelningen och gör den klar att lyssna på eller skicka
    override fun stop() {
        val mic = recorder ?: return
        val duration = SystemClock.elapsedRealtime() - started
        try {
            mic.stop()
            val handle = checkNotNull(output)
            require(handle.length() in 1L..MAX_VOICE_BYTES.toLong())
            handle.seek(0)
            val bytes = ByteArray(handle.length().toInt())
            handle.readFully(bytes)
            draft = VoiceClip(bytes, ((duration + 999) / 1000).toInt().coerceIn(1, MAX_VOICE_SECONDS))
        } catch (_: Exception) {
            error = "Kunde inte spara inspelningen. Prova att tala i minst en sekund."
        } finally {
            releaseMic()
        }
    }

    // Släpper mikrofonen så att andra appar kan använda den
    private fun releaseMic() {
        val old = recorder
        recorder = null
        recording = false
        runCatching { old?.release() }
        runCatching { output?.close() }
        output = null
    }

    // Körs när man lämnar appen. Inspelningen sparas som ett utkast och ljudet tystnar.
    fun pause() {
        if (recording) stop()
        stopPlayback()
    }

    // Slänger inspelningen och börjar om från början
    override fun discard() {
        releaseMic()
        stopPlayback()
        draft = null
        error = null
    }

    // Stoppar ljudet som spelas upp
    private fun stopPlayback() {
        val old = player
        player = null
        playing = null
        old?.release()
    }

    // Spelar upp ett röstmeddelande, eller stoppar det om det redan spelas
    override fun toggle(clip: VoiceClip) {
        if (recording) return
        val wasPlaying = playing === clip
        stopPlayback()
        error = null
        if (wasPlaying) return

        // Visar ett besked när ljudet inte går att spela
        fun failed() {
            stopPlayback()
            error = "Ljudet kunde inte spelas upp."
        }
        try {
            val audio = MediaPlayer()
            player = audio
            playing = clip
            audio.setOnCompletionListener { if (it === player) stopPlayback() }
            audio.setOnErrorListener { source, _, _ ->
                if (source === player) failed()
                true
            }
            audio.setOnPreparedListener {
                if (it === player) {
                    runCatching {
                        require(it.duration in 1..(MAX_VOICE_SECONDS + 1) * 1000)
                        it.start()
                    }.onFailure { failed() }
                }
            }
            audio.setDataSource(object : MediaDataSource() {
                // Berättar hur stort ljudet är, så att spelaren vet när det är slut
                override fun getSize() = clip.bytes.size.toLong()

                // Inget att stänga, eftersom ljudet ligger i minnet och inte i en fil
                override fun close() = Unit

                // Ger spelaren nästa bit av ljudet
                override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
                    if (position !in 0L until getSize()) return -1
                    val count = minOf(size, clip.bytes.size - position.toInt())
                    clip.bytes.copyInto(buffer, offset, position.toInt(), position.toInt() + count)
                    return count
                }
            })
            audio.prepareAsync()
        } catch (_: Exception) { failed() }
    }
}
