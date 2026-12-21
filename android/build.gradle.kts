plugins { alias(libs.plugins.android.application) }

val natives = configurations.create("natives")
val gdxVersion = libs.versions.libgdx.get()
val generatedJniLibs = layout.buildDirectory.dir("generated/jniLibs")

android {
    namespace = "com.pogo.wordbound.android"
    compileSdk = 36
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
        jniLibs.srcDir(generatedJniLibs.get().asFile)
        assets.srcDir("../assets")
    }
    packaging { jniLibs { useLegacyPackaging = false } }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.gdx.android.backend)
    add("natives", "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-arm64-v8a")
    add("natives", "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-armeabi-v7a")
    add("natives", "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-x86_64")
    add("natives", "com.badlogicgames.gdx:gdx-freetype-platform:$gdxVersion:natives-arm64-v8a")
    add("natives", "com.badlogicgames.gdx:gdx-freetype-platform:$gdxVersion:natives-armeabi-v7a")
    add("natives", "com.badlogicgames.gdx:gdx-freetype-platform:$gdxVersion:natives-x86_64")
}

tasks.register("copyAndroidNatives") {
    inputs.files(natives)
    outputs.dir(generatedJniLibs)
    doLast {
        val outputRoot = generatedJniLibs.get().asFile
        natives.files.forEach { nativeJar ->
            val abi = when {
                nativeJar.name.endsWith("natives-arm64-v8a.jar") -> "arm64-v8a"
                nativeJar.name.endsWith("natives-armeabi-v7a.jar") -> "armeabi-v7a"
                nativeJar.name.endsWith("natives-x86_64.jar") -> "x86_64"
                else -> null
            }
            if (abi != null) {
                project.copy {
                    from(project.zipTree(nativeJar))
                    include("*.so")
                    into(outputRoot.resolve(abi))
                }
            }
        }
    }
}

// 2.5D character, enemy and woodland sprite sheets are fetched from their
// pinned Pixor CC0 library URLs before Android assets are merged. The built APK
// contains local copies, so gameplay never requires an Internet connection.
tasks.register<Exec>("fetchPixorGameArt") {
    commandLine("bash", rootProject.file("scripts/fetch-pixor-assets.sh").absolutePath)
}

tasks.named("preBuild").configure {
    dependsOn("copyAndroidNatives", "fetchPixorGameArt")
}
