plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.je.dejpeg.onnx"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(libs.onnxruntime.android)
}
