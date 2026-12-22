# ProGuard / R8 Rules for Onluyen Vio App Optimization

# Keep Data Models and Enums used for JSON parsing and State
-keep class com.vttd.onluyenvio.data.model.** { *; }
-keep class com.vttd.onluyenvio.data.local.** { *; }
-keepclassmembers enum com.vttd.onluyenvio.data.model.** { *; }

# Keep kotlinx.serialization classes
-keepattributes *Annotation*,ElementValueAttribute,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepclassmembers class **$serializer {
    *** INSTANCE;
}

# Preserve source file and line numbers for crash debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
