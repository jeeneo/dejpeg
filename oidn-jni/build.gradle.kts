plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.je.dejpeg.oidn"
    ndkVersion = "29.0.14206865"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 26
        ndk {
            abiFilters += "arm64-v8a"
        }
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
