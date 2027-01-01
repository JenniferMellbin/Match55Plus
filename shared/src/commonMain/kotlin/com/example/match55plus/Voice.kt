package com.example.match55plus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

// En minut. Ändras längden måste även firestore.rules ändras.
const val MAX_VOICE_SECONDS = 60
const val MAX_VOICE_BYTES = 240000

// Längden i minuter och sekunder, till exempel 0:45
internal fun voiceLength(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

// Visas i listan med samtal i stället för ljudet
const val VOICE_LABEL = "Röstmeddelande"

// MPEG-4 med AAC-ljud
class VoiceClip(val bytes: ByteArray, val seconds: Int) {
    init {
        require(seconds in 1..MAX_VOICE_SECONDS && bytes.size in 1..MAX_VOICE_BYTES)
    }
}

// Ett röstmeddelande i samtalet. Ljudet hämtas först när någon trycker på Lyssna.
// clip finns bara när ljudet redan är på telefonen, som för exempelpersonerna.
data class VoiceNote(val id: String, val seconds: Int, val clip: VoiceClip? = null)

// Spelar in och spelar upp ljud i ett samtal
interface VoiceSession {
    val recording: Boolean
    val elapsed: Int
    val draft: VoiceClip?
    val playing: VoiceClip?
    val error: String?

    // Börjar spela in
    fun record()

    // Avslutar inspelningen
    fun stop()

    // Slänger inspelningen
    fun discard()

    // Spelar upp eller stoppar ett ljud
    fun toggle(clip: VoiceClip)
}

val LocalVoiceSession = staticCompositionLocalOf<(@Composable () -> VoiceSession)?> { null }
