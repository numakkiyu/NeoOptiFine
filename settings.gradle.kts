pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        mavenCentral()
        gradlePluginPortal()
    }

    plugins {
        val loomVersion = providers.gradleProperty("loom_version").get()
        id("net.fabricmc.fabric-loom-remap") version loomVersion
    }
}

rootProject.name = "NeoOptiFine"

include(
    ":neooptifine-dynamiclights",
    ":neooptifine-common",
    ":neooptifine-fabric",
    ":neooptifine-testkit",
)
