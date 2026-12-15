plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:common"))
    implementation(project(":feature:details:domain"))
    implementation(project(":feature:home:domain"))
    implementation(project(":feature:player:domain"))
    implementation(project(":feature:video-download:domain"))

    implementation(libs.javax.inject)

    testImplementation(project(":core:testing"))
    testImplementation(libs.bundles.unit.test)
}

// rust-anything ports: shadow classes reachable from this module must not
// call the native port in JVM unit tests (no Android .so there).
tasks.withType<Test>().configureEach {
    systemProperty("rust-anything.mode", "old")
}
