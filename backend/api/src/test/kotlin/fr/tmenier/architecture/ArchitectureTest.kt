package fr.tmenier.architecture

import com.fasterxml.jackson.databind.ObjectMapper
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.freeze.FreezingArchRule.freeze
import jakarta.persistence.Entity
import jakarta.ws.rs.WebApplicationException
import org.junit.jupiter.api.Test
import java.net.http.HttpClient
import java.time.Instant

class ArchitectureTest {
    @Test
    fun `platform depends on no other part of the project`() =
        noClasses()
            .that()
            .resideInAPackage("$PLATFORM..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("$ROOT.databases..", "$ROOT.core..", "$ROOT.api..", "$ROOT.worker..")
            .checkProject()

    @Test
    fun `http clients are built by the platform factory`() =
        outsidePlatform()
            .should()
            .callMethod(HttpClient::class.java, "newBuilder")
            .because("HttpClientFactory centralises timeouts, redirects and TLS settings")
            .checkProject()

    @Test
    fun `json mappers come from the platform`() =
        outsidePlatform()
            .should()
            .callConstructor(ObjectMapper::class.java)
            .because("Json.mapper and the Quarkus ObjectMapper keep one Jackson configuration")
            .checkProject()

    @Test
    fun `http errors go through the platform exceptions`() =
        outsidePlatform()
            .should()
            .dependOnClassesThat()
            .areAssignableTo(WebApplicationException::class.java)
            .because("ApiException and its mappers keep one error format for the API")
            .checkProject()

    @Test
    fun `current time comes from the injected clock`() =
        freeze(
            outsidePlatform()
                .should()
                .callMethod(Instant::class.java, "now")
                .because("an injected java.time.Clock keeps time testable"),
        ).checkProject()

    @Test
    fun `resources go through actions instead of persistence`() =
        freeze(
            noClasses()
                .that()
                .resideInAPackage("..resources..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("..repositories..", "..entities..", "..persistence.."),
        ).checkProject()

    @Test
    fun `resources are suffixed with Resource`() = freeze(topLevelIn("..resources..").should().haveSimpleNameEndingWith("Resource")).checkProject()

    @Test
    fun `actions are suffixed with Action`() = freeze(topLevelIn("..actions..").should().haveSimpleNameEndingWith("Action")).checkProject()

    @Test
    fun `entities are suffixed with Entity`() =
        freeze(
            classes()
                .that()
                .areAnnotatedWith(Entity::class.java)
                .should()
                .haveSimpleNameEndingWith("Entity"),
        ).checkProject()

    @Test
    fun `no type is suffixed with Enum`() = freeze(noClasses().should().haveSimpleNameEndingWith("Enum")).checkProject()

    private fun outsidePlatform() =
        noClasses()
            .that()
            .resideOutsideOfPackage("$PLATFORM..")

    private fun topLevelIn(packageIdentifier: String) =
        classes()
            .that()
            .resideInAPackage(packageIdentifier)
            .and()
            .areTopLevelClasses()
            .and()
            .haveSimpleNameNotEndingWith("Kt")

    private fun ArchRule.checkProject() = check(projectClasses)

    private companion object {
        const val ROOT = "fr.tmenier"
        const val PLATFORM = "$ROOT.platform"

        val projectClasses: JavaClasses =
            ClassFileImporter()
                .withImportOption(ImportOption.DoNotIncludeTests())
                .importPackages(ROOT)
    }
}
