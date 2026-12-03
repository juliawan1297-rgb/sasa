plugins {
    id("com.android.application")
}

android {
    namespace = "id.tasya.kehamilan"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.tasya.kehamilan"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Ditandatangani dengan kunci debug agar APK langsung bisa dipasang di HP sendiri.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
