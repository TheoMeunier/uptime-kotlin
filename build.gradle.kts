plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.allopen)
    alias(libs.plugins.quarkus) apply false
    id("org.kordamp.gradle.jandex") version "2.3.0" apply false
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0" apply false
}

group = "tmenier.fr"
version = "1.0.0-SNAPSHOT"

subprojects {
    apply(plugin = "kotlin")
    apply(plugin = "org.jetbrains.kotlin.plugin.allopen")
    apply(plugin = "org.kordamp.gradle.jandex")
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jlleitschuh.gradle.ktlint")

    dependencies {
        implementation(rootProject.libs.quarkus.kotlin)
        implementation(enforcedPlatform(rootProject.libs.quarkus.bom))
        implementation(rootProject.libs.kotlin.logging)
    }

    kotlin {
        // Compiles for Java 25 with a JDK 25 toolchain. gradle/gradle-daemon-jvm.properties
        // makes the Gradle daemon itself (and so quarkusDev) run on a JDK 25 too.
        jvmToolchain(25)
        compilerOptions {
            javaParameters = true
        }
    }


}

configure(subprojects.filter { it.path.startsWith(":backend") }) {
    apply(plugin = "io.quarkus")

    configurations.configureEach {
        listOf("oracle", "mssql", "mysql").forEach { database ->
            exclude(group = "io.quarkus", module = "quarkus-flyway-$database")
            exclude(group = "io.quarkus", module = "quarkus-flyway-$database-deployment")
        }
    }

    tasks.named("quarkusDependenciesBuild") {
        dependsOn(tasks.named("jandex"))
    }
}

allprojects {
    group = "tmenier.fr"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }

    allOpen {
        annotation("jakarta.ws.rs.Path")
        annotation("jakarta.enterprise.context.ApplicationScoped")
        annotation("jakarta.persistence.Entity")
        annotation("io.quarkus.test.junit.QuarkusTest")
        annotation("jakarta.transaction.Transactional")
        annotation("io.quarkus.scheduler.Scheduled")
    }
}
