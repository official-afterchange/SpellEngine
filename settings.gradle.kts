rootProject.name = "SpellEngineParent"

include("core")
include("teams")
include("worldguard")

include(":nms:shared")
include(":nms:latest")

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}
