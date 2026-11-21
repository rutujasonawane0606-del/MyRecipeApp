# Recipe Studio ProGuard / R8 Rules

# Kotlin Serialization
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Data Transfer Objects (DTO)
-keep class com.example.myrecipeapp.data.remote.dto.** { *; }
-keep class com.example.myrecipeapp.data.local.** { *; }

# Ktor HTTP Client
-keep class io.ktor.** { *; }

# Firebase Firestore
-keepattributes Signature
-keepclassmembers class * {
    @com.google.firebase.firestore.* <fields>;
    @com.google.firebase.firestore.* <methods>;
}
