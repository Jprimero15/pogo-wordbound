# Keep libGDX Android/native entry points and FreeType bindings during R8.
-keepclasseswithmembers class * {
    native <methods>;
}
-keep class com.badlogic.gdx.backends.android.** { *; }
-keep class com.badlogic.gdx.graphics.g2d.freetype.** { *; }
-keep class com.badlogic.gdx.utils.SharedLibraryLoader { *; }

# LibGDX uses native method lookup and reflective class/resource discovery.
-keepclassmembers class com.badlogic.gdx.** {
    native <methods>;
}
