plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinSerialization)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    implementation(project(":core:rustruntime"))
    api(libs.kotlinx.serialization.json)
    implementation(project(":core:common"))
    implementation(libs.ktor.client.core)

    testImplementation(project(":core:testing"))
}

// rust-anything ports: JVM unit tests have no Android .so, so the generated
// shadow classes must not call the native port there.
tasks.withType<Test>().configureEach {
    systemProperty("rust-anything.mode", "old")
}
