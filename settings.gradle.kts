pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "uptime-kotlin"

// libs modules
include(
    ":libs:platform",
    ":libs:databases",
    ":libs:core",
)

// backend modules
include(
    ":backend:api",
    ":backend:worker",
)
