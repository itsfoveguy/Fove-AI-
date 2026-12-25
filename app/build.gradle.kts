plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.itsfoveguy.foveai"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.itsfoveguy.foveai"
        minSdk = 29
        targetSdk = 29
        versionCode = 1
        versionName = "0.1.0"
    }
}
