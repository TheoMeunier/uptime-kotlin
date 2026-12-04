dependencies {
    implementation(project(":libs:platform"))
    implementation(project(":libs:databases"))
    implementation(project(":libs:core"))

    // Quarkus core
    implementation(libs.quarkus.rest.jackson)
    implementation(libs.quarkus.hibernate.validator)

    // Monitoring
    implementation(libs.quarkus.smallrye.health)
    implementation(libs.quarkus.micrometer.registry.prometheus)

    // Auth
    implementation(libs.quarkus.smallrye.jwt)
    implementation(libs.quarkus.smallrye.jwt.build)

    // Tests
    testImplementation(libs.quarkus.junit5)
    testImplementation(libs.rest.assured)
    testImplementation(libs.archunit)
}

val testSourceSet = the<SourceSetContainer>()["test"]

tasks.test {
    exclude("fr/tmenier/architecture/**")
}

val architectureTest by tasks.registering(Test::class) {
    description = "Checks the architecture rules with ArchUnit."
    group = "verification"
    testClassesDirs = testSourceSet.output.classesDirs
    classpath = testSourceSet.runtimeClasspath
    include("fr/tmenier/architecture/**")
    useJUnitPlatform()
}

tasks.check {
    dependsOn(architectureTest)
}
