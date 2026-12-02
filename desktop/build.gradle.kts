import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.composeCompiler)
    id("org.jetbrains.compose") version "1.13.0"
}

val desktopPackageVersion = providers.gradleProperty("yummytv.versionName").get().let { raw ->
    val parts = raw.substringBefore("-").split(".")
    (parts + List((3 - parts.size).coerceAtLeast(0)) { "0" }).take(3).joinToString(".")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.contentNegotiation)
    implementation(libs.ktor.serialization.kotlinxJson)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)
}

compose.desktop {
    application {
        mainClass = "su.afk.yanime.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "YANIME"
            packageVersion = desktopPackageVersion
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
