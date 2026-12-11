# Keep data models for Gson serialization/deserialization
-keep class com.lana.wifecare.data.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod

# Gson rules
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Tink / Security-Crypto compile-only annotations
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

