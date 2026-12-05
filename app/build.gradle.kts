/**
 * Application module Gradle build script (`ENG-OS-M0`, `ENG-EXP-REBUILD`, `ENG-M3`).
 *
 * Attribution:
 * - Android Open Source Project / AndroidX Jetpack (`com.android.application:9.5.0`,
 *   `androidx.compose:compose-bom:2026.11.01`, `material3:1.5.0`, `ui:1.13.0`,
 *   `androidx.window:window:1.5.0`, `androidx.graphics:graphics-shapes:1.1.0`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack`).
 * - JetBrains Kotlin (`2.4.21`), Coroutines (`1.11.0`), and Serialization (`1.13.0`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/JetBrains/kotlin`).
 * - Chris Banes `Haze` (`dev.chrisbanes.haze:haze:2.1.0`, `dev.chrisbanes.haze:haze-glass:2.1.0`):
 *   Copyright (C) Chris Banes, Apache License 2.0 (`https://github.com/chrisbanes/haze`).
 * - Google Services Gradle Plugin (`com.google.gms:google-services:4.6.0`) and Google Firebase
 *   Android SDK (`com.google.firebase:firebase-bom:35.2.0` — `firebase-ai`,
 *   `firebase-appcheck-playintegrity`, `firebase-appcheck-debug`, `firebase-firestore`,
 *   `firebase-config`): Copyright (C) Google LLC, Apache License 2.0
 *   (`https://github.com/firebase/firebase-android-sdk`).
 */
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.isFile) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}
val configuredStorePath = keystoreProps.getProperty("storeFile")?.trim()
val resolvedReleaseStoreFile = configuredStorePath
    ?.takeIf { it.isNotEmpty() }
    ?.let { project.file(it) }
val hasValidReleaseSigning = keystorePropsFile.isFile &&
    resolvedReleaseStoreFile != null &&
    resolvedReleaseStoreFile.isFile &&
    !keystoreProps.getProperty("storePassword").isNullOrBlank() &&
    !keystoreProps.getProperty("keyAlias").isNullOrBlank() &&
    !keystoreProps.getProperty("keyPassword").isNullOrBlank()

val appName = "WithOrWithoutIt"

base {
    archivesName.set(appName)
}

android {
    namespace = "com.chronicsynergy.withorwithoutit"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.chronicsynergy.withorwithoutit"
        minSdk = 29
        targetSdk = 37
        versionCode = 2
        versionName = "0.2.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    val releaseSigningConfig = signingConfigs.create("release") {
        if (hasValidReleaseSigning && resolvedReleaseStoreFile != null) {
            storeFile = resolvedReleaseStoreFile
            storePassword = keystoreProps.getProperty("storePassword")
            keyAlias = keystoreProps.getProperty("keyAlias")
            keyPassword = keystoreProps.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            if (hasValidReleaseSigning) {
                signingConfig = releaseSigningConfig
            }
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
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
            all {
                it.jvmArgs(
                    "--add-exports=java.base/jdk.internal.access=ALL-UNNAMED",
                    "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                    "--add-opens=java.base/jdk.internal.misc=ALL-UNNAMED",
                    "--add-opens=java.base/jdk.internal.reflect=ALL-UNNAMED",
                    "--add-opens=java.base/java.lang=ALL-UNNAMED",
                    "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
                    "--add-opens=java.base/java.io=ALL-UNNAMED",
                    "--add-opens=java.base/java.net=ALL-UNNAMED",
                    "--add-opens=java.base/java.security=ALL-UNNAMED",
                    "--add-opens=java.base/java.util=ALL-UNNAMED",
                )
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/INDEX.LIST"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    testImplementation(composeBom)

    val firebaseBom = platform("com.google.firebase:firebase-bom:35.2.0")
    implementation(firebaseBom)
    testImplementation(firebaseBom)

    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.window:window:1.5.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3.adaptive:adaptive:1.3.0")
    implementation("androidx.graphics:graphics-shapes:1.1.0")

    implementation("dev.chrisbanes.haze:haze:2.1.0")
    implementation("dev.chrisbanes.haze:haze-glass:2.1.0")

    implementation("com.google.firebase:firebase-ai")
    implementation("com.google.firebase:firebase-appcheck-playintegrity")
    implementation("com.google.firebase:firebase-appcheck-debug")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-config")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("androidx.test.ext:junit:1.3.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
