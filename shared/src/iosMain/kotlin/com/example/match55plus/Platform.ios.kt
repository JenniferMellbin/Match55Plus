package com.example.match55plus

import platform.UIKit.UIDevice

// Exempelkod från projektmallen. Berättar vilken version av iOS telefonen har.
class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

// actual är iPhones svar på expect i Platform.kt
actual fun getPlatform(): Platform = IOSPlatform()
