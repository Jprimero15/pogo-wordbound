import java.util.Base64

plugins { alias(libs.plugins.android.application) }

val natives = configurations.create("natives")
val gdxVersion = libs.versions.libgdx.get()
val generatedJniLibs = layout.buildDirectory.dir("generated/jniLibs")
val generatedGameArt = layout.buildDirectory.dir("generated/gameArtAssets")
val gameArtArchiveBase64 = layout.projectDirectory.file("../artwork/game-art-assets.zip.b64")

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
        assets.srcDir(generatedGameArt.get().asFile)
    }
    packaging { jniLibs { useLegacyPackaging = false } }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.gdx.android.backend)
    add("natives", "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-arm64-v8a")
    add("natives", "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-armeabi-v7a")
    add("natives", "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-x86_64")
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

tasks.register("extractGameArtAssets") {
    if (gameArtArchiveBase64.asFile.exists()) inputs.file(gameArtArchiveBase64)
    outputs.dir(generatedGameArt)
    doLast {
        val outputRoot = generatedGameArt.get().asFile
        outputRoot.deleteRecursively()
        outputRoot.mkdirs()

        // The art bundle is optional during source development; GameAssets creates
        // safe 2D fallback textures when production files are not installed.
        if (!gameArtArchiveBase64.asFile.exists() || gameArtArchiveBase64.asFile.length() < 80_000L) {
            logger.lifecycle("Optional game-art bundle not installed; using runtime fallback sprites.")
            return@doLast
        }

        val encodedArchive = gameArtArchiveBase64.asFile.readText().trim()
        val archiveFile = layout.buildDirectory.file("tmp/game-art-assets.zip").get().asFile
        archiveFile.parentFile.mkdirs()
        archiveFile.writeBytes(Base64.getDecoder().decode(encodedArchive))
        project.copy {
            from(project.zipTree(archiveFile))
            into(outputRoot)
        }
    }
}

tasks.named("preBuild").configure { dependsOn("copyAndroidNatives", "extractGameArtAssets") }
