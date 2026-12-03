rootProject.name = "SpellEngineParent"

include("core")
include("teams")
include("worldguard")

include(":nms:shared")
include(":nms:latest")
include(":nms:v26_1_2")
include(":nms:v26_2")

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}
