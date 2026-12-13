# Keep Room generated code
-keep class androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep @androidx.room.Database class * { *; }

# Keep Compose runtime
-dontwarn androidx.compose.**
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }
-keepclassmembers class * {
    @kotlin.Metadata <methods>;
}

# Keep data classes (serialization via reflection in Room)
-keep class com.daksliv.mylifeos.data.entities.** { *; }

# Keep the biometric library (dormant but harmless)
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# Keep coroutines
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Standard Android optimizations
-optimizationpasses 5
-dontpreverify
-verbose

# Preserve line numbers for crash traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
# Tink (used by androidx.security:security-crypto)
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn javax.annotation.concurrent.**
-keep class com.google.crypto.tink.** { *; }
-keep class com.google.errorprone.annotations.** { *; }
-keep class javax.annotation.** { *; }
# Tink's optional HTTP client (KeysDownloader) â€” we don't use it
-dontwarn com.google.api.client.**
-dontwarn org.joda.time.**
# Keep TaskHistory classes (referenced via reflection from NavHost)
-keep class com.daksliv.mylifeos.ui.planner.TaskHistoryScreen { *; }
-keep class com.daksliv.mylifeos.ui.planner.TaskHistoryViewModel { *; }
-keep class com.daksliv.mylifeos.ui.planner.TaskHistoryScreenKt { *; }