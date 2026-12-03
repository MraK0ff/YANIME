plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

val rustBuildEnabled = providers.gradleProperty("yanime.rust.build")
    .map(String::toBoolean)
    .orElse(false)

val rustJniLibs = layout.buildDirectory.dir("jniLibs")

val buildRustAndroid by tasks.registering(Exec::class) {
    onlyIf { rustBuildEnabled.get() }

    inputs.files(
        rootProject.fileTree(rootProject.projectDir) {
            include("Cargo.toml", "Cargo.lock", "src/**/*.rs")
        },
    )
    outputs.dir(rustJniLibs)

    doFirst {
        rustJniLibs.get().asFile.mkdirs()
    }

    commandLine(
        "cargo",
        "ndk",
        "-t", "arm64-v8a",
        "-t", "armeabi-v7a",
        "-t", "x86_64",
        "-o", rustJniLibs.get().asFile.absolutePath,
        "build",
        "--release",
        "--manifest-path",
        rootProject.file("Cargo.toml").absolutePath,
    )
}

tasks.register("cleanRustAndroid") {
    doLast {
        delete(rustJniLibs)
    }
}
