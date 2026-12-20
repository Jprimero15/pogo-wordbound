import org.gradle.api.tasks.Copy

plugins { alias(libs.plugins.android.application) }

val natives by configurations.creating
val gdxVersion = libs.versions.libgdx.get()

android {
    namespace = "com.pogo.wordbound.android"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.pogo.wordbound"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += setOf("arm64-v8a", "armeabi-v7a", "x86_64") }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets.getByName("main").apply {
        jniLibs.srcDir(layout.buildDirectory.dir("generated/jniLibs"))
        assets.srcDirs("../assets")
    }
    packaging { jniLibs { useLegacyPackaging = false } }
}
dependencies {
    implementation(project(":core"))
    implementation(libs.gdx.android.backend)
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-arm64-v8a")
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-armeabi-v7a")
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-x86_64")
}
tasks.register<Copy>("copyAndroidNatives") {
    from(natives.map { zipTree(it) })
    include("lib/arm64-v8a/**", "lib/armeabi-v7a/**", "lib/x86_64/**")
    eachFile { path = path.removePrefix("lib/") }
    includeEmptyDirs = false
    into(layout.buildDirectory.dir("generated/jniLibs"))
}
tasks.named("preBuild").configure { dependsOn("copyAndroidNatives") }
