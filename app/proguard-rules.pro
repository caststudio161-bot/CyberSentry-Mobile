# CyberSentry Google Play Release R8 / ProGuard Rules
# Enables full R8 optimization, shrinking, and obfuscation while keeping reflection targets safe.

# Preserve stack trace line numbers with anonymized file names for Play Console crash symbolication
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Strip verbose and debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}

# Keep @Keep annotated classes and members (Firestore data models & DTOs)
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep Firestore document model package for reflection deserialization
-keep class com.example.data.model.** { *; }

# Firebase & Google Play Services Firestore serialization attributes
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.Exclude *;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }

# Firebase AI Logic, App Check, Crashlytics, Analytics, reCAPTCHA & Kotlin Coroutines
-dontwarn com.google.firebase.ai.**
-dontwarn com.google.firebase.appcheck.debug.**
-dontwarn com.google.firebase.crashlytics.**
-dontwarn com.google.firebase.analytics.**
-dontwarn com.google.android.recaptcha.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# CameraX & Media3 / ExoPlayer HLS
-keep class androidx.camera.** { *; }
-keep class androidx.media3.** { *; }

# Keep AndroidManifest components referenced dynamically by the OS
-keep public class com.example.MainActivity
-keep public class com.example.service.CyberSentryVpnService
-keep public class com.example.service.CyberSentryGuardService
-keep public class com.example.security.CyberSentryDeviceAdminReceiver
-keep public class com.example.widget.CyberSentryShieldWidgetProvider
