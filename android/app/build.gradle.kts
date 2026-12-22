plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.qbclub.voiceforge"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.qbclub.voiceforge"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "26.2.2"
    }
}
