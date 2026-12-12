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
-dontwarn net.zetetic.database.**
-dontwarn org.bouncycastle.**
-keep class net.zetetic.database.** { *; }

# Compile-only annotation classes referenced by Google Tink
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.CheckReturnValue
-dontwarn com.google.errorprone.annotations.Immutable
-dontwarn com.google.errorprone.annotations.RestrictedApi
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.concurrent.GuardedBy

