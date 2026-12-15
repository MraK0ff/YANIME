plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    implementation(project(":core:rustruntime"))
    api(libs.kotlinx.coroutines.core)
    api(project(":core:model"))
    implementation(libs.javax.inject)

    testImplementation(project(":core:testing"))
    testImplementation(libs.bundles.unit.test)
}

// rust-anything ports: JVM unit tests have no Android .so, so the generated
// shadow classes must not call the native port there.
tasks.withType<Test>().configureEach {
    systemProperty("rust-anything.mode", "old")
}
