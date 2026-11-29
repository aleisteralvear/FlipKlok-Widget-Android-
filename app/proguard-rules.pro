# Project-specific R8 / ProGuard shrinking rules for Panasonic Flip

# Preserve clean stack trace line numbers and source mapping
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin annotations, signatures, and metadata needed by Compose / Coroutines
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Android entry points and home screen AppWidgetProviders explicitly
-keep class com.example.PanasonicFlipApplication { *; }
-keep class com.example.MainActivity { *; }
-keep class com.example.widget.PanasonicFlipWidgetProvider { *; }
-keep class com.example.widget.PanasonicClockWidgetProvider { *; }
-keep class com.example.widget.PanasonicIndustrialWidgetProvider { *; }

# Keep data models and helper classes intact if referenced via state / widget pipelines
-keepclassmembers class com.example.data.** { *; }
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Keep bundled resources and font references intact during resource shrinking
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Silence optional platform/SSL provider references in OkHttp / Okio under R8 full mode
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
