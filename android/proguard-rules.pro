# Keep LibGDX Android backend and native entry points intact.
-keepclasseswithmembers class * {
    native <methods>;
}
-keep class com.badlogic.gdx.backends.android.** { *; }
