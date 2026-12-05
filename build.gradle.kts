/**
 * Root Gradle build configuration (`ENG-OS-M0`, `ENG-M3`).
 *
 * Attribution:
 * - Android Gradle Plugin (`com.android.application:9.5.0`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0.
 * - JetBrains Kotlin Compose & Serialization Plugins (`2.4.21`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0.
 * - Google Services Gradle Plugin (`com.google.gms:google-services:4.6.0`):
 *   Copyright (C) Google LLC, Apache License 2.0
 *   (`https://github.com/google/play-services-plugins`).
 */
plugins {
    id("com.android.application") version "9.5.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.gms.google-services") version "4.6.0" apply false
}
