-keep class com.ecooptimizer.sdk.EcoOptimizer { *; }
-keep class com.ecooptimizer.sdk.EcoOptimizer$* { *; }
-keep enum com.ecooptimizer.sdk.PowerState { *; }
-keep enum com.ecooptimizer.sdk.domain.model.PowerState { *; }
-keep class com.ecooptimizer.sdk.domain.model.** { *; }
-keep class com.ecooptimizer.sdk.presentation.** { *; }
-keep interface com.ecooptimizer.sdk.domain.repository.** { *; }
-keep class com.ecooptimizer.sdk.domain.usecase.** { *; }
-keep class com.ecooptimizer.sdk.di.** { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keep class kotlinx.coroutines.** {
    volatile <fields>;
}
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepattributes EnclosingMethod
-keepattributes Signature
-keepattributes Exceptions
-keepattributes InnerClasses
-keepattributes SourceFile,LineNumberTable
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keep class androidx.lifecycle.** { *; }
-keep interface androidx.lifecycle.** { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keepclassmembers class * {
    @kotlin.jvm.JvmField <fields>;
}
-keepclassmembers class * {
    public static ** Companion;
}
-keepclassmembers class * {
    public static ** INSTANCE;
}
-keepclasseswithmembernames class * {
    native <methods>;
}
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
}
-keepattributes *Annotation*

# Keep Java 9+ string concatenation factory (used by Kotlin string templates)
-keep class java.lang.invoke.StringConcatFactory { *; }
-dontwarn java.lang.invoke.StringConcatFactory
-keepclassmembers class java.lang.invoke.StringConcatFactory {
    public static java.lang.invoke.CallSite makeConcat(java.lang.invoke.MethodHandles$Lookup, java.lang.String, java.lang.invoke.MethodType);
    public static java.lang.invoke.CallSite makeConcatWithConstants(java.lang.invoke.MethodHandles$Lookup, java.lang.String, java.lang.invoke.MethodType, java.lang.String, java.lang.Object...);
}
