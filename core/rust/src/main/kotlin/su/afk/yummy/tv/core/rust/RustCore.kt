package su.afk.yummy.tv.core.rust

/**
 * Optional Android bridge to the shared Rust Core.
 *
 * The app keeps its Kotlin implementation as a fallback. This makes the
 * module safe to use in JVM tests and in builds where the Android NDK library
 * has not been built or packaged yet.
 */
object RustCore {
    private const val MISSING_LONG = Long.MIN_VALUE
    private const val MISSING_INT = -1

    private val nativeLoaded: Boolean by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        runCatching {
            System.loadLibrary("yanime_core")
            true
        }.getOrDefault(false)
    }

    val isNativeAvailable: Boolean
        get() = nativeLoaded

    /**
     * Returns the Rust result when the native library is available.
     * A null result is a valid domain result; null here never means load failure.
     */
    fun lastAiredSeconds(
        previousDateEpochSeconds: Long?,
        nextDateEpochSeconds: Long?,
        airedEpisodes: Int?,
        nowSeconds: Long,
    ): Long? {
        check(nativeLoaded) { "YANIME Rust Core native library is not available" }

        return RustCoreNative.nativeScheduleLastAiredSeconds(
            previousDateEpochSeconds ?: MISSING_LONG,
            nextDateEpochSeconds ?: MISSING_LONG,
            airedEpisodes ?: MISSING_INT,
            nowSeconds,
        ).takeUnless { it == MISSING_LONG }
    }
}

private object RustCoreNative {
    @JvmStatic
    external fun nativeScheduleLastAiredSeconds(
        previousDateEpochSeconds: Long,
        nextDateEpochSeconds: Long,
        airedEpisodes: Int,
        nowSeconds: Long,
    ): Long
}
