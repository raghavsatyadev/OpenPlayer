# Release ProGuard rules for the desktop app (shrinking only; see build.gradle.kts).
# Optional TLS providers and platform classes that OkHttp, Retrofit and Ktor probe for at runtime.
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn org.graalvm.**
-dontwarn com.oracle.svm.**
-dontwarn android.**

# Native JNA window-caption hook and system animations.
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.** { *; }
