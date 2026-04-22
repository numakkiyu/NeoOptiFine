import org.apache.tools.ant.filters.ReplaceTokens
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.Sync
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.jvm.tasks.Jar

plugins {
    id("net.fabricmc.fabric-loom-remap")
}

val minecraftVersion = providers.gradleProperty("minecraft_version").get()
val loaderVersion = providers.gradleProperty("loader_version").get()
val fabricApiVersion = providers.gradleProperty("fabric_api_version").get()
val sodiumVersion = providers.gradleProperty("sodium_version").get()
val sodiumExtraVersion = providers.gradleProperty("sodium_extra_version").get()
val irisVersion = providers.gradleProperty("iris_version").get()
val modMenuVersion = providers.gradleProperty("modmenu_version").get()
val continuityVersion = providers.gradleProperty("continuity_version").get()
val indiumVersion = providers.gradleProperty("indium_version").get()
val citResewnVersion = providers.gradleProperty("cit_resewn_version").get()
val betterGrassifyVersion = providers.gradleProperty("bettergrassify_version").get()
val optiGuiVersion = providers.gradleProperty("optigui_version").get()
val polytoneVersion = providers.gradleProperty("polytone_version").get()
val nuitVersion = providers.gradleProperty("nuit_version").get()
val nuitInteropVersion = providers.gradleProperty("nuit_interop_version").get()
val fabricLanguageKotlinVersion = providers.gradleProperty("fabric_language_kotlin_version").get()
val modId = providers.gradleProperty("mod_id").get()
val firstTargetLine = providers.gradleProperty("first_target_line").get()
val localCapeTestName = providers.gradleProperty("neo_test_name").orNull
val localCapeTestUuid = providers.gradleProperty("neo_test_uuid").orNull
val commonResourcesDir = project(":neooptifine-common").layout.projectDirectory.dir("src/main/resources")
val sodiumExtraArtifact = configurations.detachedConfiguration(
    dependencies.create("maven.modrinth:sodium-extra:$sodiumExtraVersion")
)
val irisArtifact = configurations.detachedConfiguration(
    dependencies.create("maven.modrinth:iris:$irisVersion")
)
val betterGrassifyArtifact = configurations.detachedConfiguration(
    dependencies.create("maven.modrinth:bettergrassify:$betterGrassifyVersion")
)
val fabricLanguageKotlinArtifact = configurations.detachedConfiguration(
    dependencies.create("maven.modrinth:fabric-language-kotlin:$fabricLanguageKotlinVersion")
)
val sodiumExtraRuntimeDir = layout.buildDirectory.dir("generated/sodium-extra-runtime")
val irisRuntimeDir = layout.buildDirectory.dir("generated/iris-runtime")
val betterGrassifyRuntimeDir = layout.buildDirectory.dir("generated/bettergrassify-runtime")
val fabricLanguageKotlinRuntimeDir = layout.buildDirectory.dir("generated/fabric-language-kotlin-runtime")
val unpackSodiumExtraNestedRuntime = tasks.register<Sync>("unpackSodiumExtraNestedRuntime") {
    from(zipTree(sodiumExtraArtifact.singleFile)) {
        include("META-INF/jars/*.jar")
        eachFile {
            path = name
        }
        includeEmptyDirs = false
    }
    into(sodiumExtraRuntimeDir)
}
val unpackIrisNestedRuntime = tasks.register<Sync>("unpackIrisNestedRuntime") {
    from(zipTree(irisArtifact.singleFile)) {
        include("META-INF/jars/*.jar")
        eachFile {
            path = name
        }
        includeEmptyDirs = false
    }
    into(irisRuntimeDir)
}
val unpackBetterGrassifyNestedRuntime = tasks.register<Sync>("unpackBetterGrassifyNestedRuntime") {
    from(zipTree(betterGrassifyArtifact.singleFile)) {
        include("META-INF/jars/*.jar")
        eachFile {
            path = name
        }
        includeEmptyDirs = false
    }
    into(betterGrassifyRuntimeDir)
}
val unpackFabricLanguageKotlinNestedRuntime = tasks.register<Sync>("unpackFabricLanguageKotlinNestedRuntime") {
    from(zipTree(fabricLanguageKotlinArtifact.singleFile)) {
        include("META-INF/jars/*.jar")
        eachFile {
            path = name
        }
        includeEmptyDirs = false
    }
    into(fabricLanguageKotlinRuntimeDir)
}
val sodiumExtraNestedRuntimeClasspath = files(
    sodiumExtraRuntimeDir.map { it.file("CaffeineConfig-1.3.0+1.17.jar") },
    sodiumExtraRuntimeDir.map { it.file("crowdin-translate-1.4+1.19.3.jar") },
).builtBy(unpackSodiumExtraNestedRuntime)
val irisNestedRuntimeClasspath = files(
    irisRuntimeDir.map { it.file("jcpp-1.4.14.jar") },
    irisRuntimeDir.map { it.file("antlr4-runtime-4.13.1.jar") },
    irisRuntimeDir.map { it.file("glsl-transformer-2.0.1.jar") },
).builtBy(unpackIrisNestedRuntime)
val betterGrassifyNestedRuntimeClasspath = files(
    betterGrassifyRuntimeDir.map { it.file("jankson-1.2.3.jar") },
).builtBy(unpackBetterGrassifyNestedRuntime)
val fabricLanguageKotlinNestedRuntimeClasspath = files(
    fabricLanguageKotlinRuntimeDir.map { it.file("atomicfu-jvm-0.32.1.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlin-reflect-2.3.20.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlin-stdlib-2.3.20.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlin-stdlib-jdk7-2.3.20.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlin-stdlib-jdk8-2.3.20.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-coroutines-core-jvm-1.10.2.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-coroutines-jdk8-1.10.2.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-datetime-jvm-0.7.1.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-io-bytestring-jvm-0.9.0.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-io-core-jvm-0.9.0.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-serialization-cbor-jvm-1.10.0.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-serialization-core-jvm-1.10.0.jar") },
    fabricLanguageKotlinRuntimeDir.map { it.file("kotlinx-serialization-json-jvm-1.10.0.jar") },
).builtBy(unpackFabricLanguageKotlinNestedRuntime)

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    compileOnly("org.apache.logging.log4j:log4j-core:2.19.0")
    modLocalRuntime("maven.modrinth:sodium:$sodiumVersion")
    modLocalRuntime("maven.modrinth:sodium-extra:$sodiumExtraVersion")
    modLocalRuntime("maven.modrinth:iris:$irisVersion")
    modLocalRuntime("maven.modrinth:modmenu:$modMenuVersion")
    modLocalRuntime("maven.modrinth:continuity:$continuityVersion")
    modLocalRuntime("maven.modrinth:indium:$indiumVersion")
    modLocalRuntime("maven.modrinth:cit-resewn:$citResewnVersion")
    modLocalRuntime("maven.modrinth:bettergrassify:$betterGrassifyVersion")
    modLocalRuntime("maven.modrinth:optigui:$optiGuiVersion")
    modLocalRuntime("maven.modrinth:polytone:$polytoneVersion")
    modLocalRuntime("maven.modrinth:nuit:$nuitVersion")
    modLocalRuntime("maven.modrinth:nuit-interop:$nuitInteropVersion")
    modLocalRuntime("maven.modrinth:fabric-language-kotlin:$fabricLanguageKotlinVersion")
    modLocalRuntime("maven.modrinth:caramel-chat:KE4bevOC")
    localRuntime(sodiumExtraNestedRuntimeClasspath)
    localRuntime(irisNestedRuntimeClasspath)
    localRuntime(betterGrassifyNestedRuntimeClasspath)
    localRuntime(fabricLanguageKotlinNestedRuntimeClasspath)
    runtimeOnly(sodiumExtraNestedRuntimeClasspath)
    runtimeOnly(irisNestedRuntimeClasspath)
    runtimeOnly(betterGrassifyNestedRuntimeClasspath)
    runtimeOnly(fabricLanguageKotlinNestedRuntimeClasspath)
    include("maven.modrinth:sodium:$sodiumVersion")
    include("maven.modrinth:sodium-extra:$sodiumExtraVersion")
    include("maven.modrinth:iris:$irisVersion")
    include("maven.modrinth:continuity:$continuityVersion")
    include("maven.modrinth:indium:$indiumVersion")
    include("maven.modrinth:cit-resewn:$citResewnVersion")
    include("maven.modrinth:bettergrassify:$betterGrassifyVersion")
    include("maven.modrinth:optigui:$optiGuiVersion")
    include("maven.modrinth:polytone:$polytoneVersion")
    include("maven.modrinth:nuit:$nuitVersion")
    include("maven.modrinth:nuit-interop:$nuitInteropVersion")
    include("maven.modrinth:fabric-language-kotlin:$fabricLanguageKotlinVersion")

    implementation(project(":neooptifine-dynamiclights"))
    implementation(project(":neooptifine-common"))
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

loom {
    mixin {
        useLegacyMixinAp = true
        defaultRefmapName.set("neooptifine.refmap.json")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

val javaVersionDisplay = java.targetCompatibility.majorVersion

tasks.withType<JavaExec>().configureEach {
    dependsOn(unpackSodiumExtraNestedRuntime)
    dependsOn(unpackIrisNestedRuntime)
    dependsOn(unpackBetterGrassifyNestedRuntime)
    dependsOn(unpackFabricLanguageKotlinNestedRuntime)
}

val patchDevLaunchConfig = tasks.register("patchDevLaunchConfig") {
    dependsOn("generateDLIConfig")

    doLast {
        val launchConfigFile = file(".gradle/loom-cache/launch.cfg")
        if (!launchConfigFile.exists()) {
            return@doLast
        }

        val customLog4jPath = file("log4j2.neooptifine.xml").absolutePath
        val marker = "log4j.configurationFile="
        val rewritten = launchConfigFile.readLines().map { line ->
            val markerIndex = line.indexOf(marker)
            if (markerIndex < 0) {
                return@map line
            }

            val prefix = line.substring(0, markerIndex)
            val currentValue = line.substring(markerIndex + marker.length)
            if (currentValue.split(',').any { it.equals(customLog4jPath, ignoreCase = true) }) {
                return@map line
            }

            prefix + marker + currentValue + "," + customLog4jPath
        }
        launchConfigFile.writeText(rewritten.joinToString(System.lineSeparator()))
    }
}

tasks.named<JavaExec>("runClient") {
    dependsOn(patchDevLaunchConfig)
    if (!localCapeTestName.isNullOrBlank()) {
        args("--username", localCapeTestName)
    }
    if (!localCapeTestUuid.isNullOrBlank()) {
        args("--uuid", normalizeUuid(localCapeTestUuid))
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("minecraftVersion", minecraftVersion)
    inputs.property("loaderVersion", loaderVersion)
    inputs.property("sodiumVersion", sodiumVersion)
    inputs.property("sodiumExtraVersion", sodiumExtraVersion)
    inputs.property("irisVersion", irisVersion)
    inputs.property("javaVersion", javaVersionDisplay)
    inputs.property("firstTargetLine", firstTargetLine)
    inputs.dir(commonResourcesDir)
    from(commonResourcesDir)

    filesMatching("assets/neooptifine/lang/*.json") {
        filter<ReplaceTokens>(
            "tokens" to mapOf(
                "minecraftVersion" to minecraftVersion,
                "javaVersion" to javaVersionDisplay,
            )
        )
    }

    filesMatching(listOf("fabric.mod.json", "neooptifine.properties")) {
        expand(
            mapOf(
                "version" to project.version,
                "minecraftVersion" to minecraftVersion,
                "loaderVersion" to loaderVersion,
                "modId" to modId,
                "sodiumVersion" to sodiumVersion,
                "sodiumExtraVersion" to sodiumExtraVersion,
                "irisVersion" to irisVersion,
                "javaVersion" to javaVersionDisplay,
                "firstTargetLine" to firstTargetLine,
            )
        )
    }
}

tasks.named<Jar>("jar") {
    val commonOutput = project(":neooptifine-common")
        .extensions
        .getByType(SourceSetContainer::class.java)
        .named("main")
        .get()
        .output
    val dynamicLightsOutput = project(":neooptifine-dynamiclights")
        .extensions
        .getByType(SourceSetContainer::class.java)
        .named("main")
        .get()
        .output

    from(commonOutput)
    from(dynamicLightsOutput)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

fun normalizeUuid(raw: String): String {
    val compact = raw.replace("-", "")
    if (compact.length != 32) {
        return raw
    }

    return buildString(36) {
        append(compact.substring(0, 8))
        append('-')
        append(compact.substring(8, 12))
        append('-')
        append(compact.substring(12, 16))
        append('-')
        append(compact.substring(16, 20))
        append('-')
        append(compact.substring(20, 32))
    }
}
