import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    id("org.jetbrains.compose") version "1.13.0"
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
}

compose.desktop {
    application {
        mainClass = "su.afk.yanime.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "YANIME"
            packageVersion = providers.gradleProperty("yummytv.versionName").get().substringBefore("-")
            description = "YANIME anime client"
            vendor = "YANIME"
            modules(
                "java.desktop",
                "java.logging",
                "java.net.http",
                "java.prefs",
                "java.sql",
                "jdk.unsupported",
            )
        }
    }
}
