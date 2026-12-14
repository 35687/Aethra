import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val localProperties = Properties().apply {
    val localPropsFile = rootProject.file("local.properties")
    if (localPropsFile.exists()) {
        load(localPropsFile.inputStream())
    }
}

val includeVulkan = false
val termuxBuild = providers.gradleProperty("termuxBuild").orNull == "true"

android {
    namespace = "com.app.nosatmosphereeffect"
    compileSdk = 37
    if (termuxBuild) buildToolsVersion = "37.0.0"
    if (includeVulkan) ndkVersion = "30.0.16248370"

    defaultConfig {
        applicationId = "com.personal.atmoisland"
        if (termuxBuild) ndk { abiFilters += "arm64-v8a" }
        versionName = "7.5.7-aethra-home"
        versionCode = 500761
        buildConfigField("boolean", "VULKAN_INCLUDED", includeVulkan.toString())
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEY_STORE_FILE") ?: "keystores/release-key.jks")
            storeType = if (storeFile?.extension.equals("p12", ignoreCase = true)) "PKCS12" else "JKS"

            storePassword = System.getenv("KEY_STORE_PASSWORD") ?: localProperties.getProperty("KEY_STORE_PASSWORD")
            keyAlias = System.getenv("ALIAS") ?: localProperties.getProperty("ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD") ?: localProperties.getProperty("KEY_PASSWORD")

            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = true
        }
    }

    flavorDimensions += "apiLevel"
    flavorDimensions += "distribution"

    productFlavors {
        create("v31") {
            dimension = "apiLevel"
            minSdk = 31
            targetSdk = 33
            versionCode = 200761
        }

        create("v36") {
            dimension = "apiLevel"
            minSdk = 36
            targetSdk = 36
            versionCode = 500761
        }

        create("v35") {
            dimension = "apiLevel"
            minSdk = 35
            targetSdk = 36
            versionCode = 400761
        }

        create("v33") {
            dimension = "apiLevel"
            minSdk = 33
            targetSdk = 33
            versionCode = 300761
        }

        create("play") {
            dimension = "distribution"
        }

        create("fdroid") {
            dimension = "distribution"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            // Robolectric needs the merged manifest and resources (R.array.approved_module_certs, minSdk 36).
            isIncludeAndroidResources = true
            all {
                // Robolectric SDK 36 reads a JDK-internal class on JDK 21.
                it.jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED")
            }
        }
    }

    androidResources {
        noCompress += "tflite"
        noCompress += "spv"
    }

    if (includeVulkan) {
        externalNativeBuild {
            ndkBuild { path = file("src/main/cpp/Android.mk") }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-diy.3"
        }

        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (!termuxBuild) signingConfig = signingConfigs.getByName("release")
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
}

// Beta builds (the develop release workflow passes -PbetaBuild=<run number>):
// named "<version>-beta.<n>", with a version code one below that version's
// stable code, so the stable release always installs over its betas and the
// betas still install over the stable before it. Done here, not in the
// versionName / versionCode lines above, which F-Droid reads as plain numbers.
val betaBuild = providers.gradleProperty("betaBuild").orNull
if (betaBuild != null) {
    androidComponents {
        onVariants { variant ->
            variant.outputs.forEach { output ->
                val name = output.versionName.get()
                val code = output.versionCode.get()
                output.versionName.set("$name-beta.$betaBuild")
                output.versionCode.set(code - 1)
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":module-sdk"))
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.palette.ktx)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
    testImplementation("androidx.test:core-ktx:1.6.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("org.robolectric:robolectric:4.17")

    "playImplementation"("com.google.android.gms:play-services-base:18.10.0")
    "playImplementation"("com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1")

    "fdroidImplementation"(libs.litert.api)
    "fdroidImplementation"(libs.litert.fdroid)

    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.activity.compose)
    debugImplementation(libs.androidx.ui.tooling)

    "v36Implementation"("androidx.core:core-ktx:1.19.0")
    "v36Implementation"("androidx.lifecycle:lifecycle-service:2.11.0")
    "v36Implementation"("androidx.appcompat:appcompat:1.7.1")
    "v36Implementation"("com.google.android.material:material:1.14.0")

    "v31Implementation"("androidx.core:core-ktx:1.12.0")
    "v31Implementation"("androidx.lifecycle:lifecycle-service:2.6.2")
    "v31Implementation"("androidx.appcompat:appcompat:1.6.1")
    "v31Implementation"("com.google.android.material:material:1.14.0")

    "v35Implementation"("androidx.core:core-ktx:1.15.0")
    "v35Implementation"("androidx.lifecycle:lifecycle-service:2.8.7")
    "v35Implementation"("androidx.appcompat:appcompat:1.7.0")
    "v35Implementation"("com.google.android.material:material:1.14.0")

    "v33Implementation"("androidx.core:core-ktx:1.12.0")
    "v33Implementation"("androidx.lifecycle:lifecycle-service:2.6.2")
    "v33Implementation"("androidx.appcompat:appcompat:1.6.1")
    "v33Implementation"("com.google.android.material:material:1.14.0")
}
// ========================================================================
// CUSTOM VULKAN SHADER COMPILATION TASK
// ========================================================================
tasks.register("compileVulkanShaders") {
    group = "build"
    description = "Compiles Vulkan GLSL shaders to SPIR-V using the NDK's glslc"

    val shaderSrcDir = file("src/main/shaders")
    val shaderOutputDir = file("src/main/assets/shaders/vulkan")

    val inputFiles = fileTree(shaderSrcDir) {
        include("**/*.frag", "**/*.vert")
    }

    outputs.upToDateWhen { false }

    doLast {
        println("--- VULKAN SHADER COMPILER ---")
        val filesToCompile = inputFiles.files
        println("Found ${filesToCompile.size} Vulkan shaders in shaders.")

        if (filesToCompile.isEmpty()) {
            println("WARNING: No .frag or .vert files were found in src/main/shaders.")
            return@doLast
        }

        val sdkDirStr = localProperties.getProperty("sdk.dir")
            ?: System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
            ?: throw GradleException("Could not locate Android SDK.")

        val sdkDir = File(sdkDirStr)
        val ndkDir = File(sdkDir, "ndk")

        val termuxGlslc = System.getenv("PREFIX")?.let { File(it, "bin/glslc") }
        val glslc = termuxGlslc?.takeIf { termuxBuild && it.canExecute() }
            ?: ndkDir.walkTopDown().firstOrNull { it.name == "glslc" || it.name == "glslc.exe" }
            ?: File("/usr/bin/glslc").takeIf { it.exists() }
            ?: throw GradleException("glslc compiler not found in NDK path: $ndkDir")

        glslc.setExecutable(true)
        shaderOutputDir.mkdirs()

        filesToCompile.forEach { shaderFile ->
            val effectName = shaderFile.parentFile.name
            val outFile = File(shaderOutputDir, "$effectName/${shaderFile.name}.spv")

            outFile.parentFile.mkdirs()
            println("Compiling: ${shaderFile.name} into vulkan/$effectName/ -> .spv")

            val process = ProcessBuilder(
                glslc.absolutePath,
                shaderFile.absolutePath,
                "-o",
                outFile.absolutePath
            ).redirectErrorStream(true).start()

            val output = process.inputStream.bufferedReader().readText()
            if (process.waitFor() != 0) {
                throw GradleException("Shader compilation failed for ${shaderFile.name}:\n$output")
            }
        }
        println("--- SHADER COMPILATION COMPLETE ---")
    }
}

tasks.named("preBuild") {
    if (includeVulkan) dependsOn("compileVulkanShaders")
}
// Upstream JVM tests verify SPIR-V fixtures even in the GLES-only build.
// Generate those fixtures with Termux shaderc; no native runtime is enabled.
tasks.withType<Test>().configureEach {
    dependsOn("compileVulkanShaders")
    // Robolectric's Android native runtime has no Linux/aarch64 build. Keep
    // running all JVM-only tests in Termux and skip only these
    // Robolectric suites on ARM64 Linux; they remain enabled on supported hosts.
    if (System.getProperty("os.name").lowercase().contains("linux") &&
        System.getProperty("os.arch") == "aarch64") {
        filter {
            excludeTestsMatching("com.ajit.dynamicisland.core.IslandOrderTest")
            excludeTestsMatching("com.ajit.dynamicisland.core.ai.CatchUpTest")
            excludeTestsMatching("com.ajit.dynamicisland.core.modules.ModuleRegistryLoopTest")
            excludeTestsMatching("com.aethra.shell.AethraForwardTest")
            excludeTestsMatching("com.aethra.launcher.HomeAndroidTest")
        }
    }
}
