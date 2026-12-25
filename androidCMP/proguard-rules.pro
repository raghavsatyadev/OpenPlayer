
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keepattributes Signature, InnerClasses, EnclosingMethod, AnnotationDefault, *Annotation*

-keep class com.kyant.taglib.** { *; }

-keep class org.jaudiotagger.tag.** { *; }
# The WMA (ASF) reader creates its chunk readers with Class.newInstance().
-keep class * implements org.jaudiotagger.audio.asf.io.ChunkReader { <init>(); }
-dontwarn org.jaudiotagger.**

-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.sound.sampled.**
-dontwarn javax.swing.filechooser.FileFilter
-dontwarn javax.lang.model.**

-keep class androidx.media3.decoder.ffmpeg.** { *; }
-keep class androidx.media3.exoplayer.ffmpeg.** { *; }

-keep class androidx.media3.decoder.midi.** { *; }
-keep class com.jsyn.** { *; }
-keep class com.softsynth.** { *; }
-dontwarn com.jsyn.**
-dontwarn com.softsynth.**

# Gson (backup/restore, preferences) reads and writes these by field name through reflection, and
# builds them through the constructor so Kotlin defaults apply. Fields (enum constants included)
# and constructors are all it needs: methods and class names can be shrunk/renamed. Room and
# kotlinx.serialization generate their own code, and their consumer rules cover what they reflect.
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.model.** { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.preferences.PreferenceBackupEntry { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.backup.model.** { <fields>; <init>(...); }
# The module handlers also declare the small per-module entry classes Gson reads.
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.backup.module.** { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.database.FavoritesEntity { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.database.SongEngagementEntity { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.database.LyricsEntity { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.database.SearchHistoryEntity { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.database.TransitionRuleEntity { <fields>; <init>(...); }
-keepclassmembers class io.github.raghavsatyadev.openplayer.data.database.AudioBookmarkEntity { <fields>; <init>(...); }

-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

-keep class io.ktor.server.engine.** { *; }
-keep class io.ktor.server.cio.** { *; }
-dontwarn io.ktor.**
-dontwarn kotlinx.coroutines.**
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
-dontwarn reactor.blockhound.**

-keep class com.atilika.kuromoji.** { *; }
-dontwarn com.atilika.kuromoji.**

-keep class net.sourceforge.pinyin4j.** { *; }
-dontwarn net.sourceforge.pinyin4j.**

-keep class * extends androidx.glance.appwidget.action.ActionCallback { <init>(); }

-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
