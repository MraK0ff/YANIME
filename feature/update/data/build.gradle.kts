plugins {
    id("yummytv.android.library")
    alias(libs.plugins.kotlinSerialization)
    id("yummytv.android.hilt")
}

android {
    namespace = "su.afk.yummy.tv.data.update"
}

dependencies {
    implementation(project(":core:featuretoggle"))
    implementation(project(":core:network"))
    implementation(project(":feature:update:domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.ktor.client.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(project(":core:testing"))
}

// rust-anything ports: shadow classes reachable from this module must not
// call the native port in JVM unit tests (no Android .so there).
tasks.withType<Test>().configureEach {
    systemProperty("rust-anything.mode", "old")
}
