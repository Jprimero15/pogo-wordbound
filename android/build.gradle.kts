plugins { alias(libs.plugins.android.application) }

val natives = configurations.create("natives")
val gdxVersion = libs.versions.libgdx.get()
val generatedJniLibs = layout.buildDirectory.dir("generated/jniLibs")
val stableDebugKeystore = rootProject.file("config/pogo-wordbound-debug.keystore")
val appVersionCode = providers.gradleProperty("app.versionCode").get().toInt()
val appVersionName = providers.gradleProperty("app.versionName").get()
val releaseStoreFile = System.getenv("RELEASE_STORE_FILE")
val releaseStorePassword = System.getenv("RELEASE_STORE_PASSWORD")
val releaseKeyAlias = System.getenv("RELEASE_KEY_ALIAS")
val releaseKeyPassword = System.getenv("RELEASE_KEY_PASSWORD")
val releaseSigningValues = listOf(
    releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
)
val hasReleaseSigningValues = releaseSigningValues.any { !it.isNullOrBlank() }
val hasCompleteReleaseSigning = releaseSigningValues.all { !it.isNullOrBlank() }
if (hasReleaseSigningValues && !hasCompleteReleaseSigning) {
    throw GradleException(
        "Release signing requires RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, " +
            "RELEASE_KEY_ALIAS, and RELEASE_KEY_PASSWORD together."
    )
}

android {
    namespace = "com.pogo.wordbound.android"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.pogo.wordbound"
        minSdk = 24
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
        ndk { abiFilters += setOf("arm64-v8a", "armeabi-v7a", "x86_64") }
    }
    signingConfigs {
        // Public, repository-pinned debug identity. Never reuse for release signing.
        create("stableDebug") {
            storeFile = stableDebugKeystore
            storeType = "PKCS12"
            storePassword = "android"
            keyAlias = "pogo-debug"
            keyPassword = "android"
        }
        if (hasCompleteReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storeType = System.getenv("RELEASE_STORE_TYPE") ?: "PKCS12"
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            signingConfig = signingConfigs.getByName("stableDebug")
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // A missing release keystore leaves CI builds unsigned; never fall back to debug.
            if (hasCompleteReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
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

// Production art is vendored in ../assets/images and packaged through the
// Android source set above. Normal builds have no asset-download task or
// external network dependency.
tasks.named("preBuild").configure {
    dependsOn("copyAndroidNatives")
}
