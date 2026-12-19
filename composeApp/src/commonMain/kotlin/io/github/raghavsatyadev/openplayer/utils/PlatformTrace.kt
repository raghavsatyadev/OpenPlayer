package io.github.raghavsatyadev.openplayer.utils

/** System tracing and the monotonic clock, backed by android.os.Trace and SystemClock. */
expect object PlatformTrace {
    fun beginSection(name: String)
    fun endSection()
    /** Milliseconds since an arbitrary fixed point (boot on Android); only differences are meaningful. */
    fun elapsedRealtimeMs(): Long
}
