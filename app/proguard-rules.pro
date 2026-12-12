# Keep application data models for Gson serialization/deserialization
-keep class com.lana.wifecare.data.** { *; }
-keep class com.lana.wifecare.data.room.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod

# Gson
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers,allowobfuscation class com.lana.wifecare.data.** {
    <fields>;
    <init>(...);
}

# Room: preserve annotations and generated implementation contracts
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public *;
}
-keep,allowobfuscation @interface androidx.room.*
-keep @androidx.room.* class *
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# SQLCipher
-dontwarn net.sqlcipher.**
-dontwarn org.bouncycastle.**

# Security-Crypto compile-only annotations
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

