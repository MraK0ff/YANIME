plugins {
    id("yummytv.android.library.compose")
    id("yummytv.android.hilt")
}

android {
    namespace = "su.afk.yummy.tv.feature.player.common"

    // rust-anything port: playerbufferedprogress-rs (calculateBufferedProgress).
    // The crate's java/ dir also holds a generated `PlayerPlaybackUtilsKt.java` copy of the
    // original — excluded so it cannot clash with the Kotlin-compiled class of the same name.
    sourceSets {
        named("main") {
            java.srcDir("rust/playerbufferedprogress-rs/java")
            java.exclude("**/PlayerPlaybackUtilsKt.java")
            jniLibs.srcDir("rust/playerbufferedprogress-rs/jniLibs")
        }
    }
}

tasks.withType<Test>().configureEach {
    // JVM unit tests have no Android .so: the shadow then must not call the native port.
    systemProperty("rust-anything.mode", "old")
}

dependencies {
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
