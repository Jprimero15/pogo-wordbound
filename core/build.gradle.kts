plugins { alias(libs.plugins.android.library) }

android {
    namespace = "com.pogo.wordbound.core"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isIncludeAndroidResources = false }
}
dependencies {
    api(libs.gdx.core)
    api(libs.gdx.freetype)
    testImplementation(libs.junit)
}
