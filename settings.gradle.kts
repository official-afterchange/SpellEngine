rootProject.name = "SpellEngineParent"

include("core")
include("teams")
include("worldguard")
include("skript")

include(":nms:shared")
include(":nms:latest")
include(":nms:v26_2")

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}
