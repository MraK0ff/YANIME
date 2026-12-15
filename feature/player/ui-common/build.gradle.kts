plugins {
    id("yummytv.android.library.compose")
    id("yummytv.android.hilt")
}

android {
    namespace = "su.afk.yummy.tv.feature.player.common"
}

// rust-anything ports: the generated Java runtime and shadow classes live in
// src/main/java (copied from rust/*/java, minus the *Kt.java port facades which
// would clash with the Kotlin-compiled classes); the .so files are packaged by
// the app module. JVM unit tests have no Android .so, so the shadow must not
// call the native port there.
tasks.withType<Test>().configureEach {
    systemProperty("rust-anything.mode", "old")
}

dependencies {
    implementation(project(":core:rustruntime"))
    implementation(project(":core:analytics"))
    implementation(project(":core:deeplink:api"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:preferences"))
    implementation(project(":core:utils"))
    implementation(project(":feature:player:api"))
    implementation(project(":feature:player:domain"))
    implementation(project(":feature:player:presentation"))
    implementation(project(":feature:video-download:api"))
    implementation(libs.bundles.media3.player)
    implementation(libs.media3.cast)
    implementation(libs.media3.effect)
    implementation(libs.androidx.media3.datasource.okhttp)
    implementation(libs.okhttp)
    implementation(libs.bundles.compose.screen)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.material.icons.extended)

    testImplementation(project(":core:testing"))
    testImplementation(libs.bundles.unit.test)
}
