// AGP 9 compiles Android Kotlin itself; declaring the Kotlin plugins here pins its version.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
