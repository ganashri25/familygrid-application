# FamilyGrid ProGuard Rules

# Keep Room entities & DAOs
-keep class com.familygrid.app.data.local.** { *; }

# Keep Retrofit DTOs & API service interfaces
-keep class com.familygrid.app.data.remote.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
