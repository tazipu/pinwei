# Retrofit / OkHttp / Gson
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Retrofit 3 keeps its own consumer rules, but dynamic proxies need this
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# Coil
-dontwarn okhttp3.**
-dontwarn okio.**