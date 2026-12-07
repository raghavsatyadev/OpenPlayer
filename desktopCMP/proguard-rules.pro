# Release ProGuard rules for the desktop app: shrink only, no optimization or obfuscation (see
# build.gradle.kts). Unlike R8 on Android, ProGuard does not read the libraries' own rules, so
# libraries that load classes by name, through ServiceLoader, by reflection or from native code
# are kept whole below.
# Optional TLS providers and platform classes that OkHttp, Retrofit and Ktor probe for at runtime.
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn org.graalvm.**
-dontwarn com.oracle.svm.**
-dontwarn android.**

# Native JNA window-caption hook, system animations, and FileKit native dialogs.
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.** { *; }
-keep class io.github.vinceglb.filekit.** { *; }

# Native callbacks (JNI) and Compose's renderer.
-keep class org.jetbrains.skiko.** { *; }
-keep class org.jetbrains.skia.** { *; }

# Optimization can drop interfaces that default methods call through (VerifyError in JobSupport).
-keep class kotlinx.coroutines.** { *; }
-keep class kotlinx.datetime.** { *; }

# kotlinx.serialization: serializers are found through the companion's serializer().
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod, RuntimeVisibleAnnotations
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    static ** Companion;
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class **$$serializer { *; }
-keep class kotlinx.serialization.** { *; }

# Gson (backup/restore) reads and writes our data classes by field name through reflection.
-keepclassmembers class io.github.raghavsatyadev.openplayer.** { <fields>; <init>(...); }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep class com.google.gson.** { *; }

# Network stack: engines, providers and call adapters are found through ServiceLoader/reflection.
-keep class io.ktor.** { *; }
-keep class okhttp3.** { *; }
-keep class retrofit2.** { *; }
-keep class okio.** { *; }
-dontwarn io.ktor.**
-dontwarn kotlinx.coroutines.**
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
-dontwarn reactor.blockhound.**

# Tag readers and dictionaries that reach their classes and resources by name.
-keep class org.jaudiotagger.** { *; }
-dontwarn org.jaudiotagger.**
-keep class com.atilika.kuromoji.** { *; }
-dontwarn com.atilika.kuromoji.**
-keep class net.sourceforge.pinyin4j.** { *; }
-dontwarn net.sourceforge.pinyin4j.**
-keep class org.yaml.snakeyaml.** { *; }
-dontwarn org.yaml.snakeyaml.**
-keep class org.json.** { *; }
-keep class co.touchlab.kermit.** { *; }
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.sound.sampled.**
-dontwarn javax.swing.filechooser.FileFilter
-dontwarn javax.lang.model.**
-dontwarn java.lang.invoke.**

# JavaSound decoders: AudioSystem finds them through META-INF/services, so shrinking must not
# drop the providers or the codec classes they reach by name.
-keep class javazoom.** { *; }
-keep class org.tritonus.** { *; }
-keep class com.jcraft.jorbis.** { *; }
-keep class com.jcraft.jogg.** { *; }
-keep class org.jflac.** { *; }
-dontwarn javazoom.**
-dontwarn org.tritonus.**
-dontwarn com.jcraft.**
-dontwarn org.jflac.**
