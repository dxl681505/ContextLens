# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android SDK tools ProGuard rules.

-keepattributes SourceFile,LineNumberTable
-keep class com.example.contextlens.data.** { *; }
-keep class com.example.contextlens.network.** { *; }
-keep class com.example.contextlens.utils.** { *; }
