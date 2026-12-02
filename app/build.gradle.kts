import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
}

val localProperties = Properties().apply {
    val propsFile = file("../local.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}
val releaseStoreFile: String? = localProperties.getProperty("keystore.path")
val releaseStorePassword: String? = localProperties.getProperty("keystore.password")
val releaseKeyAlias: String? = localProperties.getProperty("keystore.alias")
val releaseKeyPassword: String? = localProperties.getProperty("keystore.keyPassword")
val hasReleaseSigning = listOf(
    releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
).all { !it.isNullOrBlank() } && releaseStoreFile?.let { file(it).exists() } == true

val onnxBuild = gradle.startParameter.taskNames.any { "onnx" in it.lowercase() }
val oidnBuild = gradle.startParameter.taskNames.any { "oidn" in it.lowercase() }

val abi = "arm64-v8a"
val signingState = if (hasReleaseSigning) "" else "-unsigned"
val fileName = "${rootProject.name.lowercase()}-$abi$signingState"

android {
    namespace = "com.je.dejpeg"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        applicationId = "com.je.dejpeg"
        minSdk = 26
        targetSdk = 37
        versionCode = 504
        versionName = "5.0.4"
        ndk {
            abiFilters += abi
        }
        buildConfigField("boolean", "OIDN_ENABLED", "false")
        buildConfigField("boolean", "ONNX_ENABLED", "false")
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(requireNotNull(releaseStoreFile))
                storePassword = requireNotNull(releaseStorePassword)
                keyAlias = requireNotNull(releaseKeyAlias)
                keyPassword = requireNotNull(releaseKeyPassword)
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = ".debug"
        }
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
        if (oidnBuild) {
            create("oidnDebug") {
                initWith(getByName("debug"))
                matchingFallbacks += "debug"
                buildConfigField("boolean", "OIDN_ENABLED", "true")
            }
            create("oidnRelease") {
                initWith(getByName("release"))
                matchingFallbacks += "release"
                buildConfigField("boolean", "OIDN_ENABLED", "true")
            }
        }
        if (onnxBuild) {
            create("onnxDebug") {
                initWith(getByName("debug"))
                matchingFallbacks += "debug"
                buildConfigField("boolean", "ONNX_ENABLED", "true")
            }
            create("onnxRelease") {
                initWith(getByName("release"))
                matchingFallbacks += "release"
                buildConfigField("boolean", "ONNX_ENABLED", "true")
            }
        }
    }
    sourceSets {
        if (onnxBuild) {
            getByName("onnxDebug") {
                java.srcDir("src/onnx/java")
                kotlin.srcDir("src/onnx/java")
            }
            getByName("onnxRelease") {
                java.srcDir("src/onnx/java")
                kotlin.srcDir("src/onnx/java")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources.excludes += listOf(
            "DebugProbesKt.bin", "kotlin-tooling-metadata.json"
        )
    }
    lint {
        disable += "IconXmlAndPng"
    }
    androidResources {
        generateLocaleConfig = true
    }
    dependenciesInfo {
        // Disables dependency metadata when building APKs (for IzzyOnDroid/F-Droid)
        includeInApk = false
        includeInBundle = false
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            (output as? com.android.build.api.variant.impl.VariantOutputImpl)?.outputFileName?.set("$fileName.apk")
        }
    }
}

dependencies {
    lintChecks(project(":build-tools:lint-rules"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.backdrop)
    implementation(libs.litert.core) {
        exclude(group = "com.google.android.play", module = "ai-delivery")
    }
    implementation(libs.litert.gpu) {
        exclude(group = "com.google.android.play", module = "ai-delivery")
    }
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    if (onnxBuild) {
        add("onnxDebugImplementation", project(":onnx"))
        add("onnxReleaseImplementation", project(":onnx"))
    }
    if (oidnBuild) {
        add("oidnDebugImplementation", project(":oidn-jni"))
        add("oidnReleaseImplementation", project(":oidn-jni"))
    }
}
