import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    `java-library`
}

val minecraftVersion = providers.gradleProperty("minecraft_version").get()

dependencies {
    api(project(":neooptifine-dynamiclights"))
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

val javaVersionDisplay = java.targetCompatibility.majorVersion

tasks.processResources {
    inputs.property("minecraftVersion", minecraftVersion)
    inputs.property("javaVersion", javaVersionDisplay)

    filesMatching("assets/neooptifine/lang/*.json") {
        filter<ReplaceTokens>(
            "tokens" to mapOf(
                "minecraftVersion" to minecraftVersion,
                "javaVersion" to javaVersionDisplay,
            )
        )
    }

    filesMatching("neooptifine.properties") {
        expand(
            mapOf(
                "minecraftVersion" to minecraftVersion,
                "javaVersion" to javaVersionDisplay,
            )
        )
    }
}
