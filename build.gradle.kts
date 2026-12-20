plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.glassfp.ultra"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.glassfp.ultra"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    kotlinOptions { jvmTarget = "17" }
}
