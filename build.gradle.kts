plugins {
    base
}

group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("mod_version").get()

allprojects {
    repositories {
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        exclusiveContent {
            forRepository {
                maven("https://api.modrinth.com/maven") {
                    name = "Modrinth"
                }
            }
            filter {
                includeGroup("maven.modrinth")
            }
        }
        mavenCentral()
    }
}

subprojects {
    group = rootProject.group
    version = rootProject.version
}
