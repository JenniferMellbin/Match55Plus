package com.example.match55plus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

// Försöker igen när något går fel, med längre och längre väntan
internal suspend fun retrying(block: suspend () -> Unit) {
    var wait = 2_000L
    while (true) {
        try {
            block()
            return
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            delay(wait)
            wait = (wait * 2).coerceAtMost(60_000)
        }
    }
}
