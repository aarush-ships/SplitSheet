-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*, InnerClasses

-keep,includedescriptorclasses class com.splitsheet.app.**$$serializer { *; }
-keepclassmembers class com.splitsheet.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.splitsheet.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-dontwarn kotlinx.coroutines.debug.**
