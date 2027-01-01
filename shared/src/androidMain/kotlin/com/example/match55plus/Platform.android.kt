package com.example.match55plus

import android.os.Build

// Exempelkod från projektmallen. Berättar vilken version av Android telefonen har.
class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

// actual är Androids svar på expect i Platform.kt
actual fun getPlatform(): Platform = AndroidPlatform()
