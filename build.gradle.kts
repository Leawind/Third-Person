import org.gradle.jvm.tasks.Jar

plugins {
    id("dev.kikugie.stonecutter")
    id("dev.isxander.modstitch.base")
    id("me.modmuss50.mod-publish-plugin")
}

// region Versions & Project Info
val mcVersion: String by project
val modGroupValue = requiredProp("mod.group")
val modIdValue = requiredProp("mod.id")
val modVersionValue = requiredProp("mod.version")
val modNameValue = requiredProp("mod.name")
val modDescriptionValue = requiredProp("mod.description")
val modAuthorValue = requiredProp("mod.author")
val modLicenseValue = requiredProp("mod.license")
val modLogoFile = requiredProp("mod.logo_file")

val isFabric = modstitch.isLoom
val isNeoforge = modstitch.isModDevGradleRegular
val isForge = modstitch.isModDevGradleLegacy
val loader = when {
    isFabric -> "fabric"
    isNeoforge -> "neoforge"
    isForge -> "forge"
    else -> error("Unknown loader")
}

// Extra version labels are declared by each version variant for publishing platforms.
val publishedMinecraftVersions = buildList {
    add(mcVersion)
    findProperty("publish.additionalMcVersions")
        ?.toString()
        ?.split(',')
        ?.map(String::trim)
        ?.filter(String::isNotEmpty)
        ?.forEach(::add)
}.distinct()

// Version-dependent build constants.
// Item predicate format changed in 1.20.5 (component-based items).
val chargedCrossbowItemPredicate = if (stonecutter.current.parsed >= "1.20.5") {
    "[!charged_projectiles=[]]"
} else {
    "{Charged:1b}"
}
// pack.mcmeta uses min_format/max_format instead of pack_format since format 64 (MC 26.1).
// Minor pack formats (introduced in 26.3, e.g. 97.1) are encoded as [major, minor] integer
// arrays per Minecraft's PackFormat.fullCodec; whole formats (e.g. 88, 104) stay plain integers.
val packFormatParts = requiredProp("resource.packFormat").split('.').map(String::toInt)
val packFormatMajor = packFormatParts[0]
val packFormatMinor = packFormatParts.getOrElse(1) { 0 }
val packFormatJsonValue =
    if (packFormatMinor != 0) "[$packFormatMajor, $packFormatMinor]" else "$packFormatMajor"
val packFormatEntries = if (packFormatMajor >= 64) {
    "\"min_format\": $packFormatJsonValue,\n        \"max_format\": $packFormatJsonValue"
} else {
    "\"pack_format\": $packFormatMajor"
}
// endregion

modstitch {
    minecraftVersion = mcVersion

    loom {
        if (isFabric) {
            fabricLoaderVersion = requiredProp("deps.fabricLoader")
            configureLoom {
                runs.named("client") {
                    runDir = project.relativePath(rootProject.file("run"))
                }
            }
        }
    }

    if (!isFabric) {
        runs {
            register("client") {
                client()
                gameDirectory.set(rootProject.layout.projectDirectory.dir("run"))
            }
        }
    }

    moddevgradle {
        if (isNeoforge) {
            neoForgeVersion = requiredProp("deps.neoforge")
        }
        if (isForge) {
            forgeVersion = requiredProp("deps.forge")
        }
    }

    metadata {
        modId = modIdValue
        modName = modNameValue
        modVersion = "$modVersionValue+$loader-$mcVersion"
        modGroup = modGroupValue
        modDescription = modDescriptionValue
        modLicense = modLicenseValue
        modAuthor = modAuthorValue

        replacementProperties.put("mc", requiredProp("meta.mcDep"))
        // The pre-1.20.5 mods.toml is shared by forge and neoforge, whose
        // loader mod ids differ.
        replacementProperties.put("loaderModId", loader)
        // NeoForge rejects the legacy `mandatory` dependency field, while
        // Forge 1.20.1 does not know the `type` field.
        replacementProperties.put(
            "dep_required",
            if (isForge) "mandatory = true" else "type = \"required\"",
        )
        replacementProperties.put(
            "dep_optional",
            if (isForge) "mandatory = false" else "type = \"optional\"",
        )
        replacementProperties.put("loaderDep", optionalProp("meta.loaderDep") ?: "*")
        replacementProperties.put("architecturyDep", optionalProp("meta.architecturyDep") ?: "*")
        replacementProperties.put("fabricLoader", optionalProp("deps.fabricLoader") ?: "*")
        replacementProperties.put("logo_file", modLogoFile)
        replacementProperties.put("url_home", requiredProp("mod.url_home"))
        replacementProperties.put("url_issue", requiredProp("mod.url_issue"))
        replacementProperties.put("url_src", requiredProp("mod.url_src"))
    }

    mixin {
        addMixinsToModManifest = true
        configs.register("leawind_third_person")
    }

    // RenderType$CompositeRenderType is package-private on some loaders before 1.21.5.
    if (stonecutter.current.parsed < "1.21.5") {
        classTweaker.set(rootProject.file("accesstransformer-pre1.21.5.cfg"))
    }
}

// modstitch's ModDevGradle pins NeoForm Runtime 2.0.18, whose decompiler cannot
// recompile MC 26.3 sources (HolderSet anonymous-class visibility error in the
// recompile step). NFRT 2.0.31 handles it. Configured by name because the
// extension only exists on MDG-backed (non-fabric) nodes.
if (!isFabric) {
    extensions.configure<Any>("neoFormRuntime") {
        withGroovyBuilder { setProperty("version", "2.0.31") }
    }
}

stonecutter {
    constants {
        put("fabric", isFabric)
        put("neoforge", isNeoforge)
        put("forge", isForge)
    }

    // The shared source is written in 26.2 terms. Restore pre-26.2 names on older nodes.
    // Replacements are plain string swaps, so patterns must stay distinctive.
    replacements.string(current.parsed < "26.2") {
        // GameRenderer.getMainCamera() became the record-style mainCamera()
        replace("gameRenderer.mainCamera()", "gameRenderer.getMainCamera()")
        // Minecraft.screen/setScreen moved under Minecraft.gui in 26.2
        replace("mc.gui.screen()", "mc.screen")
        replace("mc.gui.setScreen(", "mc.setScreen(")
        // Gui was renamed to Hud in 26.2
        replace("net.minecraft.client.gui.Hud", "net.minecraft.client.gui.Gui")
        replace("Hud.class", "Gui.class")
        // LevelRenderer moved to net.minecraft.client.renderer.extract.LevelExtractor,
        // and Minecraft.levelRenderer became levelExtractor
        replace(
            "net.minecraft.client.renderer.extract.LevelExtractor",
            "net.minecraft.client.renderer.LevelRenderer",
        )
        replace("value = LevelExtractor.class", "value = LevelRenderer.class")
        replace("minecraft.levelExtractor.allChanged()", "minecraft.levelRenderer.allChanged()")
    }

    // Pre-26.1 render pipeline differences.
    replacements.string(current.parsed < "26.1") {
        // LevelRenderer#allChanged was needsUpdate before 26.1
        replace("minecraft.levelRenderer.allChanged()", "minecraft.levelRenderer.needsUpdate()")
        // Gui#extractCrosshair was renderCrosshair before 26.1
        replace("extractCrosshair", "renderCrosshair")
        // LevelRenderState and CameraRenderState moved into the state.level package in 26.1
        replace(
            "net.minecraft.client.renderer.state.level.",
            "net.minecraft.client.renderer.state.",
        )
    }

    // Pre-1.21.11 naming: ResourceLocation and getter-style camera accessors.
    // NOTE: stonecutter replacements are BIDIRECTIONAL - on non-matching nodes the `to`
    // form is rewritten back to the `from` form, so patterns must only ever match the
    // intended call sites. Camera rotation patterns are receiver-scoped because Entity
    // keeps getXRot/getYRot in every supported version.
    replacements.string(current.parsed < "1.21.11") {
        replace("net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation")
        replace("Identifier.fromNamespaceAndPath(", "ResourceLocation.fromNamespaceAndPath(")
        replace("Identifier", "ResourceLocation")
        // Camera vectors lost their get prefix in 1.21.11
        replace(".forwardVector()", ".getLookVector()")
        replace(".leftVector()", ".getLeftVector()")
        replace(".upVector()", ".getUpVector()")
        replace("tempCamera.yRot()", "tempCamera.getYRot()")
        replace("tempCamera.xRot()", "tempCamera.getXRot()")
        replace("camera.yRot()", "camera.getYRot()")
        replace("camera.xRot()", "camera.getXRot()")
        // Util moved from net.minecraft.Util to net.minecraft.util.Util in 1.21.11
        replace("net.minecraft.util.Util", "net.minecraft.Util")
        // RenderTypes mixin targets RenderType before 1.21.11
        replace("@Mixin(value = RenderTypes.class", "@Mixin(value = RenderType.class")
    }

    // Minecraft 1.21.5 privatized Minecraft#cameraEntity and gave Camera record-style
    // position accessors; TimeUtil also replaced Util#NANOS_PER_MILLI.
    replacements.string(current.parsed < "1.21.5") {
        replace(".getCameraEntity()", ".cameraEntity")
        replace("camera.position()", "camera.getPosition()")
        replace("tempCamera.position()", "tempCamera.getPosition()")
        replace("getRawCamera().position()", "getRawCamera().getPosition()")
        replace("mainCamera.position()", "mainCamera.getPosition()")
        // Keys use full import statements: two pairs may not share an endpoint
        // (stonecutter merges replacements as bidirectional equivalences).
        replace("import net.minecraft.util.TimeUtil;", "import net.minecraft.Util;")
        replace("TimeUtil.NANOSECONDS_PER_MILLISECOND", "Util.NANOS_PER_MILLI")
    }

    // Minecraft 1.21.2 renames: ItemUseAnimation was UseAnim, ARGB was FastColor.ARGB32.
    replacements.string(current.parsed < "1.21.2") {
        replace(
            "net.minecraft.world.item.ItemUseAnimation",
            "net.minecraft.world.item.UseAnim",
        )
        // Dot-suffixed form only: a bare swap would corrupt getUseAnimation()
        // on non-matching nodes (reverse direction).
        replace("ItemUseAnimation.", "UseAnim.")
        replace("import net.minecraft.util.ARGB;", "import net.minecraft.util.FastColor;")
        replace("ARGB.alpha(", "FastColor.ARGB32.alpha(")
        replace("ARGB.color(", "FastColor.ARGB32.color(")
        replace("ARGB.as8BitChannel(", "FastColor.as8BitChannel(")
        // TextureStateShard took booleans before TriState existed (1.21.2)
        replace("resourceLocation, TriState.FALSE, false", "resourceLocation, false, false")
    }
}

// region Dependencies
// Forge's transitive `net.minecraftforge:unsafe` dependency uses the dynamic version `2.11.+`.
if (isForge || (isNeoforge && stonecutter.current.parsed < "1.21")) {
    configurations.configureEach {
        resolutionStrategy {
            force("org.apache.logging.log4j:log4j-api:2.24.3")
            force("org.apache.logging.log4j:log4j-core:2.24.3")
        }
    }
}

dependencies {
    // Architectury API (required): unifies loader-specific event/registration APIs.
    modstitchModImplementation("dev.architectury:architectury-$loader:${requiredProp("deps.architectury")}")

    // Fabric API (required on fabric)
    if (isFabric) {
        modstitchModImplementation("net.fabricmc.fabric-api:fabric-api:${requiredProp("deps.fabricApi")}")
    }

    // MixinExtras: fabric/neoforge bundle it at runtime, forge does not.
    val mixinExtrasVersion = requiredProp("deps.mixinextras")
    when {
        isFabric -> {
            modstitchModImplementation("io.github.llamalad7:mixinextras-fabric:$mixinExtrasVersion")
            annotationProcessor("io.github.llamalad7:mixinextras-fabric:$mixinExtrasVersion")
        }
        isNeoforge -> {
            implementation("io.github.llamalad7:mixinextras-neoforge:$mixinExtrasVersion")
            annotationProcessor("io.github.llamalad7:mixinextras-neoforge:$mixinExtrasVersion")
        }
        else -> {
            compileOnly("io.github.llamalad7:mixinextras-common:$mixinExtrasVersion")
            annotationProcessor("io.github.llamalad7:mixinextras-common:$mixinExtrasVersion")
        }
    }

    // Cloth Config API (optional at runtime)
    val clothConfigDep = "me.shedaniel.cloth:cloth-config-$loader:${requiredProp("deps.clothConfig")}"
    if (isFabric) {
        modstitchModImplementation(clothConfigDep) {
            exclude(group = "net.fabricmc.fabric-api")
            exclude(module = "modmenu")
        }
    } else {
        modstitchModImplementation(clothConfigDep)
    }

    // YACL (optional at runtime, present in development for the config screen builder).
    // Node properties pin a loader-appropriate artifact; forge 1.20.1 uses the real
    // -forge jar since intermediary-mapped -fabric jars cannot link against MDG mojmap.
    // KFF is excluded: YACL is a plain javafml mod with a bundled stdlib, and the
    // KotlinForForge version YACL pins declares the LANGPROVIDER mod type that
    // NeoForge 21+ no longer accepts.
    modstitchModImplementation("dev.isxander:yet-another-config-lib:${requiredProp("deps.yacl")}") {
        exclude(group = "thedarkcolour")
    }

    // ModMenu (optional, fabric only; artifact suffix is part of deps.yacl-style full version)
    optionalProp("deps.modmenu")?.let {
        modstitchModImplementation("com.terraformersmc:modmenu:$it")
    }

    // Test (pure JVM unit tests, no Minecraft involved)
    val junitVersion = requiredProp("deps.junit")
    testImplementation("org.junit.jupiter:junit-jupiter-api:$junitVersion")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:$junitVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:$junitVersion")
}
// endregion

// region Tasks
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(modstitch.javaVersion)
    options.compilerArgs.add("-parameters")
}

tasks.test {
    useJUnitPlatform()
}

java {
    withSourcesJar()
}

tasks.withType<Jar>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}
tasks.withType<ProcessResources>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    inputs.property("chargedCrossbowItemPredicate", chargedCrossbowItemPredicate)
    inputs.property("packFormatEntries", packFormatEntries)
    filesMatching("assets/minecraft/item_patterns/hold_to_aim/vanilla.json") {
        filter { line: String ->
            line.replace("@charged_crossbow_item_predicate@", chargedCrossbowItemPredicate)
        }
    }
    filesMatching("pack.mcmeta") {
        filter { line: String ->
            line.replace("@mod_name@", modNameValue)
                .replace("@pack_format_entries@", packFormatEntries)
        }
    }
}

// Forge MDK does not consume the loom-style refmap.
if (isForge) {
    tasks.named<ProcessResources>("processResources") {
        exclude("leawind_third_person.refmap.json")
    }
}

val sourcesJar = tasks.named<Jar>("sourcesJar")
rootProject.tasks.named<Sync>("buildAndCollect") {
    dependsOn(modstitch.finalJarTask, sourcesJar)
    from(modstitch.finalJarTask.flatMap { it.archiveFile })
    from(sourcesJar.flatMap { it.archiveFile })
}
// endregion

// region Publishing
val changelogFile = rootProject.file(requiredProp("publish.changelog_file"))
val changelogText = if (changelogFile.exists()) changelogFile.readText() else ""

afterEvaluate {
    publishMods {
        dryRun.set(System.getenv("DRY_RUN") != "false")
        displayName.set("$modVersionValue for $mcVersion $loader")
        file = modstitch.finalJarTask.flatMap { it.archiveFile }
        additionalFiles.from(tasks.named("sourcesJar"))
        changelog.set(changelogText)

        type = if (modVersionValue.contains("beta", true)) {
            BETA
        } else if (modVersionValue.contains("alpha", true)) {
            ALPHA
        } else {
            STABLE
        }

        modLoaders.add(loader)
        modrinth {
            accessToken = System.getenv("MODRINTH_TOKEN")
            projectId = requiredProp("publish.modrinth_id")
            minecraftVersions.addAll(publishedMinecraftVersions)
            environment = CLIENT_ONLY

            requires("architectury-api")
            if (isFabric) {
                requires("fabric-api")
                optional { slug.set("modmenu") }
            }
            optional { slug.set("cloth-config") }
            optional { slug.set("yacl") }
        }
        curseforge {
            accessToken = System.getenv("CURSEFORGE_TOKEN")
            projectId = requiredProp("publish.curseforge_id")
            minecraftVersions.addAll(publishedMinecraftVersions)
            client = true
            server = false

            requires("architectury-api")
            if (isFabric) {
                requires("fabric-api")
                optional { slug.set("modmenu") }
            }
            optional { slug.set("cloth-config") }
            optional { slug.set("yacl") }
        }
    }
}
// endregion

// region Helpers
fun requiredProp(property: String): String =
    findProperty(property)?.toString()?.takeIf { it.isNotBlank() }
        ?: error("Required Gradle property '$property' is missing or blank")

fun optionalProp(property: String): String? =
    findProperty(property)?.toString()?.takeIf { it.isNotBlank() }
// endregion
