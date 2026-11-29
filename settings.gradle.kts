import java.io.File
import java.util.Properties

val oidnBuild = gradle.startParameter.taskNames.any { "oidn" in it.lowercase() }
val onnxBuild = gradle.startParameter.taskNames.any { "onnx" in it.lowercase() }

run {
    if (!oidnBuild) return;
    val localPropsFile = rootDir.resolve("local.properties")
    val localProps = Properties()
    if (localPropsFile.exists()) {
        localPropsFile.inputStream().use { stream -> localProps.load(stream) }
    }
    val cmakeBinPath = System.getenv("CMAKE_BIN")
        ?: ProcessBuilder("sh", "-c", "command -v cmake")
            .redirectErrorStream(true)
            .start()
            .let { proc ->
                val out = proc.inputStream.bufferedReader().readText().trim()
                proc.waitFor()
                out.ifEmpty { null }
            }
    if (cmakeBinPath != null) {
        val cmakeHome = File(cmakeBinPath).canonicalFile.parentFile.parentFile.absolutePath
        if (localProps.getProperty("cmake.dir") != cmakeHome) {
            localProps.setProperty("cmake.dir", cmakeHome)
            localPropsFile.outputStream().use { stream -> localProps.store(stream, null) }
            println("Added cmake.dir=$cmakeHome into local.properties")
        }
    }
    else {
        println("CMake not found in PATH")
    }
}

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        kotlin("jvm") version "2.3.10"
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DeJPEG"
include(":app")
if (onnxBuild) include(":onnx")
if (oidnBuild) include(":oidn-jni")
include(":build-tools:lint-rules")
