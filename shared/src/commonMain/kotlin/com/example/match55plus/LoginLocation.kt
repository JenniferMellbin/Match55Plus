package com.example.match55plus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

// Bara på/av sparas per konto på telefonen. Koordinater går aldrig till MemberActivity.
class LocationSetting(
    val enabled: Boolean,
    val loading: Boolean,
    val message: String?,
    val change: (Boolean) -> Unit
)

typealias LoginLocation = @Composable (userId: String, onPosition: (Pair<Double, Double>?) -> Unit) -> LocationSetting
val LocalLoginLocation = staticCompositionLocalOf<LoginLocation?> { null }
internal val LocalLocationSetting = staticCompositionLocalOf<LocationSetting?> { null }
