plugins {
    id("dev.kikugie.stonecutter")

    id("dev.isxander.modstitch.base") version "0.8.4" apply false
    id("me.modmuss50.mod-publish-plugin") version "2.2.0" apply false
    id("net.fabricmc.fabric-loom") version "1.15-SNAPSHOT" apply false
}

stonecutter active "26.2-fabric"

val buildAndCollect by tasks.registering(Sync::class) {
    group = "build"
    description = "Builds and collects all distributable jars."
    into(layout.buildDirectory.dir("libs"))
}

allprojects {
    repositories {
        mavenCentral()

        // Architectury
        maven("https://maven.architectury.dev/") {
            content { includeGroupByRegex("dev\\.architectury(\\..*)?") }
        }
        // shedaniel (Cloth Config)
        maven("https://maven.shedaniel.me/")
        // YACL
        maven("https://maven.isxander.dev/releases") {
            content { includeGroupByRegex("dev\\.isxander(\\..*)?") }
        }
        // Mod Menu
        exclusiveContent {
            forRepository {
                maven("https://maven.gnomecraft.net/releases") {
                    name = "GnomeCraft (Terraformers Mirror)"
                }
            }
            filter { includeGroup("com.terraformersmc") }
        }
        maven("https://maven.neoforged.net/releases/") {
            content { includeGroupByRegex("net\\.neoforged(\\..*)?") }
        }
        maven("https://maven.minecraftforge.net/") {
            content { includeGroupByRegex("net\\.minecraftforge(\\..*)?") }
        }
        // Kotlin for Forge (YACL neoforge transitive)
        exclusiveContent {
            forRepository { maven("https://thedarkcolour.github.io/KotlinForForge/") }
            filter { includeGroup("thedarkcolour") }
        }
        maven("https://jitpack.io") {
            content { includeGroup("com.github.Leawind") }
        }
    }
}
