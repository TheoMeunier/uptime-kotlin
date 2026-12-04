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
    ":libs:common",
    ":libs:notifications",
    ":libs:scheduler",
    ":libs:databases",
)

// backend modules
include(
    ":backend:api",
    ":backend:worker",
)
