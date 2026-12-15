plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// Чистые Kotlin-хелперы без Android: их могут брать JVM-domain модули.
// Пакеты — core.common.*, core:utils ре-экспортирует модуль через api.
dependencies {
    implementation(project(":core:rustruntime"))
    api(libs.kotlinx.coroutines.core)
}

// rust-anything ports: JVM unit tests have no Android .so, so the generated
// shadow classes must not call the native port there.
tasks.withType<Test>().configureEach {
    systemProperty("rust-anything.mode", "old")
}
