# 数据模型靠 Gson 反射按字段名解析，字段名不能被混淆，否则 JSON 键对不上
-keep class com.cookman.app.data.model.** { *; }

# Gson 通用配置
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses,EnclosingMethod
-dontwarn sun.misc.**

# 项目内 ViewModel 由 Compose / lifecycle 构造，保底保留
-keep class com.cookman.app.ui.**.*ViewModel { <init>(...); }

-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**