import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.stockfishfloating.analyzer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.stockfishfloating.analyzer"
        minSdk = 29          // Android 10
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        // Stockfish binaries are bundled only for these ABIs.
        // arm64-v8a = hampir semua HP modern, x86_64 = emulator Android Studio.
        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    signingConfigs {
        create("release") {
            // Secret GitHub yang belum dibuat masuk sebagai string kosong, jadi kosong = tidak diset.
            val ksPath = System.getenv("RELEASE_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
            if (ksPath != null && file(ksPath).isFile) {
                storeFile = file(ksPath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Kalau keystore release tidak diset, pakai debug key (hanya untuk uji lokal, bukan distribusi).
            val releaseKeystore = System.getenv("RELEASE_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
            signingConfig = if (releaseKeystore != null && file(releaseKeystore).isFile)
                signingConfigs.getByName("release") else signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    packaging {
        jniLibs {
            // Diperlukan agar binary engine di jniLibs diekstrak ke nativeLibraryDir
            // dan bisa dijalankan sebagai proses (dipakai di tahap 2).
            useLegacyPackaging = true
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
