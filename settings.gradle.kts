pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.kikugie.dev/snapshots")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.7"
}

stonecutter {
    centralScript = "build.gradle.kts"
    kotlinController = true
    shared {
        fun mc(version: String, vararg loaders: String) {
            for (loader in loaders) {
                version("$version-$loader", version)
            }
        }

        mc("1.20.1", "fabric", "forge")
        // 1.20.4 deliberately ships fabric + neoforge only; LexForge 1.20.4 is
        // unsupported (ModDevGradle legacyforge tops out at LexForge 1.20.1).
        mc("1.20.4", "fabric", "neoforge")
        mc("1.21", "fabric", "neoforge")
        mc("1.21.4", "fabric", "neoforge")
        mc("1.21.9", "fabric", "neoforge")
        mc("1.21.11", "fabric", "neoforge")
        mc("26.1", "fabric", "neoforge")
        mc("26.2", "fabric", "neoforge")
        mc("26.3", "fabric", "neoforge")
        mc("26.4", "fabric", "neoforge")

        vcsVersion = "26.4-fabric"
    }
    create(rootProject)
}

rootProject.name = "leawind_third_person"
