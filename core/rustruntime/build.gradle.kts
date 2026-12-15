plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// Общий Java-runtime для rust-anything портов: RustAnythingError/Json/Wire.
// Один экземпляр на весь граф зависимостей — иначе одинаковые FQN из
// src/main/java разных модулей дают duplicate class при сборке dex.
