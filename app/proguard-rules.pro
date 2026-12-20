# Keep Shizuku API / AIDL binder classes
-keep class rikka.shizuku.** { *; }
-keep interface rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-keep interface moe.shizuku.** { *; }

# Keep Android shell/user service binder entry points
-keepclassmembers class * implements android.os.IInterface {
    public *;
}
-keep class * extends android.os.Binder { *; }

# Keep app data classes
-keep class nx.scale.data.** { *; }

# Keep Compose runtime essentials
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# General
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**
