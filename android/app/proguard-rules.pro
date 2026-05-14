# Add project specific ProGuard rules here.
-keepattributes *Annotation*

# Kotlin Serialization
-keepclassmembers class com.sentra.app.model.** {
    *;
}
-keep class com.sentra.app.model.** { *; }

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Hilt
-keep class dagger.hilt.** { *; }
