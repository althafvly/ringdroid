// Top-level build file where you can add configuration options common to all subprojects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.detekt) apply false
}

val ktlintOverrides = mapOf("max_line_length" to 100)

spotless {
    format("xml") {
        target("app/src/**/*.xml")
        trimTrailingWhitespace()
        leadingTabsToSpaces()
        endWithNewline()
    }
    kotlin {
        target("app/src/**/*.kt")
        ktlint().editorConfigOverride(ktlintOverrides)
    }
    kotlinGradle {
        target("*.gradle.kts", "**/build.gradle.kts")
        targetExclude("**/build/**")
        ktlint().editorConfigOverride(ktlintOverrides)
    }
}
