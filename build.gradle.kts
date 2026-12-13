// Top-level build file — konfigurasi plugin lintas modul.
// AGP 9.x menyediakan dukungan Kotlin bawaan sehingga plugin org.jetbrains.kotlin.android tidak diperlukan.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
