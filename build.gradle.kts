plugins {
    // Gemensamma plugins för projektets olika moduler
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false

    // Google Services för Firebase
    id("com.google.gms.google-services") version "4.6.0" apply false
}