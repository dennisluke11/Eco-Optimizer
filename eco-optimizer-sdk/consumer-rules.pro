-keep class com.ecooptimizer.sdk.EcoOptimizer { *; }
-keep class com.ecooptimizer.sdk.EcoOptimizer$* { *; }
-keep enum com.ecooptimizer.sdk.PowerState { *; }
-keep public class com.ecooptimizer.sdk.EcoOptimizer {
    public <methods>;
    public <fields>;
}
-keepclassmembers class com.ecooptimizer.sdk.EcoOptimizer$Companion {
    public <methods>;
}
-keepclassmembers class * {
    @com.ecooptimizer.sdk.* <methods>;
}
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepattributes Signature
-keepattributes InnerClasses
-keepclassmembers enum com.ecooptimizer.sdk.PowerState {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
