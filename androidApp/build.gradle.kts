import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)

    // Google Services för Firebase
    id("com.google.gms.google-services")
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    // Hanterar versionerna av Firebase-biblioteken
    implementation(
        platform("com.google.firebase:firebase-bom:34.0.0")
    )

    // Firebase Authentication för användarkonton
    implementation("com.google.firebase:firebase-auth")

    // Notiser: telefonen tittar själv efter nytt i Firestore
    implementation("com.google.firebase:firebase-firestore")
    implementation("androidx.work:work-runtime:2.12.0")

    implementation(
        "androidx.credentials:credentials:1.3.0"
    )

    implementation(
        "androidx.credentials:credentials-play-services-auth:1.3.0"
    )

    implementation(
        "com.google.android.libraries.identity.googleid:googleid:1.1.1"
    )

    implementation(
        "com.facebook.android:facebook-login:19.1.0"
    )

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2"
    )
}

android {

    namespace = "com.example.match55plus"

    buildFeatures {
        buildConfig = true
        compose = true
        resValues = true
    }

    compileSdk {
        version = release(
            libs.versions.android.compileSdk.get().toInt()
        ) {
            minorApiLevel =
                libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {

        applicationId = "com.example.match55plus"

        minSdk =
            libs.versions.android.minSdk.get().toInt()

        targetSdk =
            libs.versions.android.targetSdk.get().toInt()

        versionCode = 1
        versionName = "1.0"

        // Sant bara i provversionen som delas med andra
        buildConfigField("boolean", "DEMO_ONLY", "false")

        // Sant i betaversionen, som ser ut som den släppta appen
        buildConfigField("boolean", "BETA", "false")

        // Facebook-inställningar
        val facebookAppId = providers
            .gradleProperty("match55.facebookAppId")
            .orElse("")
            .get()

        val facebookClientToken = providers
            .gradleProperty("match55.facebookClientToken")
            .orElse("")
            .get()

        resValue(
            "string",
            "facebook_app_id",
            facebookAppId
        )

        resValue(
            "string",
            "facebook_client_token",
            facebookClientToken
        )

        resValue(
            "string",
            "fb_login_protocol_scheme",
            // Utan ett id ska appen inte ta emot Facebooks vanliga länkar
            if (facebookAppId.isBlank()) "match55-facebook-off" else "fb$facebookAppId"
        )
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }

        // Provversionen utan konton. Byggs av .github/workflows/provversion.yml.
        create("demo") {
            initWith(getByName("release"))
            versionNameSuffix = "-prov"
            buildConfigField("boolean", "DEMO_ONLY", "true")
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }

        // Betaversionen med riktiga konton, för inbjudna testare. Byggs på Jennifers dator,
        // eftersom inloggningen med Google bara godkänner hennes nyckel.
        create("beta") {
            initWith(getByName("release"))
            versionNameSuffix = "-beta"
            buildConfigField("boolean", "BETA", "true")
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_11

        targetCompatibility =
            JavaVersion.VERSION_11
    }
}

