plugins {
    id("com.android.library")
}

android {
    namespace = "com.ajit.dynamicisland.sdk"
    compileSdk = 37
    if (providers.gradleProperty("termuxBuild").orNull == "true") buildToolsVersion = "37.0.0"
    defaultConfig {
        minSdk = 31
        consumerProguardFiles("consumer-rules.pro")
    }
    buildFeatures { aidl = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
