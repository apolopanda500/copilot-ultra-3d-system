# Preservar classes nativas do Google Filament 3D e MediaPipe GenAI na Build Release
-keep class com.google.android.filament.** { *; }
-keep class com.google.mediapipe.** { *; }
-keepclassmembers class * {
    native <methods>;
}