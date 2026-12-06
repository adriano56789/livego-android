# XMagic / Tencent Effect
-keep class com.tencent.xmagic.** { *; }
-keep class com.tencent.effect.** { *; }
-keep class com.tencent.raft.** { *; }
-keep class com.gyailib.** { *; }
-keep class com.tencent.beauty.** { *; }
-keep class com.tencent.youtu.** { *; }
-dontwarn com.tencent.xmagic.**
-dontwarn com.tencent.effect.**
-dontwarn org.webrtc.**
-keep class org.webrtc.** { *; }

# Gson — modelos de dados não podem ser ofuscados
-keep class com.livego.app.data.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod
-dontwarn com.google.gson.**
-dontwarn com.google.errorprone.**
-dontwarn io.socket.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn com.tencent.qcloud.**
-dontwarn com.tencent.raft.**
-dontwarn com.tencent.liteav.**
-dontwarn com.tencent.bugly.**
-dontwarn com.tencent.bugly.**
-dontwarn com.bytedance.**
-dontwarn com.ss.**
-dontwarn com.pangle.**
-dontwarn com.tiktok.**

# AutoValue/javapoet (annotation processor vazado no classpath de alguma lib)
# — classes javax.lang.model só existem em compile-time, nunca em runtime.
-dontwarn javax.lang.model.**
-dontwarn autovalue.shaded.**
-dontwarn com.google.auto.value.**
