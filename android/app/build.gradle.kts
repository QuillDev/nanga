plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "moe.quill.nanga"
    compileSdk = 37

    defaultConfig {
        applicationId = "moe.quill.nanga"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += "arm64-v8a" }
    }

    // Extensions run in a program that has to be a real file.
    packaging { jniLibs { useLegacyPackaging = true } }

    sourceSets["main"].apply {
        java.directories.add("../../nako-native/platform/android/view/src")
        jniLibs.directories.add("../blood/build/lib")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity)
}
