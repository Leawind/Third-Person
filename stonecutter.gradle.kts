plugins {
    id("dev.kikugie.stonecutter")

    id("dev.isxander.modstitch.base") version "0.8.5" apply false
    id("me.modmuss50.mod-publish-plugin") version "2.2.0" apply false
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.147" apply false
}

stonecutter active "26.4-fabric"

val buildAndCollect by tasks.registering(Sync::class) {
    group = "build"
    description = "Builds and collects all distributable jars."
    into(layout.buildDirectory.dir("libs"))
}

/** 校验更新日志的格式，规则继承自旧版 per-branch 构建脚本 */
val checkChangelog by tasks.registering {
    group = "verification"
    description = "Check changelog format."
    val changelogFile = file("changelog.md")
    inputs.file(changelogFile)
    doLast {
        val cl = changelogFile.readText()
        cl.lineSequence().forEachIndexed { i, line ->
            fun fail(reason: String): Nothing =
                throw GradleException("changelog.md:${i + 1} $reason")
            if (line.startsWith("###") && !line.matches(Regex("^### (Added|Changed|Removed|Fixed|Compatibility|Other)$"))) {
                fail("invalid section heading: $line")
            }
            // 条目首字母不能小写
            if (Regex("""^\*\s+[a-z]""").containsMatchIn(line)) fail("bullet must start uppercase: $line")
            // 配置键应当用反引号包裹
            if (Regex("""(^|[^a-z_`])[a-z]+(_[a-z]+)+""").containsMatchIn(line)) {
                fail("snake_case config key must be backquoted: $line")
            }
            // 句末不能有句号
            if (Regex("""[。.]\s*(#\d+)?$""").containsMatchIn(line)) fail("trailing period: $line")
        }
        logger.lifecycle("changelog.md format OK")
    }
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
        // Quilt parsers (YACL transitive)
        exclusiveContent {
            forRepository { maven("https://maven.quiltmc.org/repository/release") }
            filter { includeGroup("org.quiltmc.parsers") }
        }
        // Nucleoid (Mod Menu transitive)
        exclusiveContent {
            forRepository { maven("https://maven.nucleoid.xyz") }
            filter { includeGroupByRegex("eu\\.pb4(\\..*)?") }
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
