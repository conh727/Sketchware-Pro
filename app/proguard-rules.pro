# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Legacy Sketchware code uses reflection and serialized maps heavily.
-keep class a.a.a.** { *; }
-keep class com.besome.sketch.beans.** { *; }
-keepclassmembers class com.besome.sketch.beans.** { *; }
-keep class mod.agus.jcoderz.beans.** { *; }
-keep class mod.hey.studios.beans.** { *; }

# Room, Hilt, and Gson metadata used at runtime.
-keep class pro.sketchware.data.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Keep generated binding classes referenced by older Java code.
-keep class **.databinding.*Binding { *; }
-keep class **.BR { *; }

# Optional desktop/JDK/compiler APIs referenced by embedded build tools.
-dontwarn a.a.a.IB
-dontwarn a.a.a.kB
-dontwarn a.a.a.lB
-dontwarn a.a.a.tB
-dontwarn aQute.bnd.annotation.spi.ServiceProvider
-dontwarn com.android.aapt.Resources$**
-dontwarn com.google.auto.service.AutoService
-dontwarn com.google.auto.value.AutoValue$CopyAnnotations
-dontwarn com.google.common.collect.MoreCollectors
-dontwarn com.google.protobuf.util.JsonFormat**
-dontwarn java.awt.**
-dontwarn java.beans.**
-dontwarn java.lang.management.**
-dontwarn javac.internal.**
-dontwarn javax.management.**
-dontwarn javax.swing.**
-dontwarn kotlin.annotations.jvm.**
-dontwarn org.jetbrains.annotations.ApiStatus$Obsolete
-dontwarn org.jose4j.**
-dontwarn sun.misc.**
-dontwarn sun.reflect.annotation.**
-dontwarn sun.security.**

# Embedded compiler/build-tool bytecode is not always safe for R8 optimization,
# but still benefits from shrinking and resource shrinking.
-dontoptimize
-keep class org.joni.** { *; }
