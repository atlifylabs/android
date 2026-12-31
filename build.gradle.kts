plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

subprojects {
    group = "com.atlify"
    version = findProperty("atlifyVersion")?.toString() ?: "0.1.0"
}
