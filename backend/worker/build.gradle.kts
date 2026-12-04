dependencies {
    implementation(project(":libs:platform"))
    implementation(project(":libs:common"))
    implementation(project(":libs:databases"))
    implementation(project(":libs:scheduler"))
    implementation(project(":libs:notifications"))

    implementation(libs.jackson.module.kotlin)
    implementation(libs.quarkus.scheduler)
    implementation(libs.quarkus.smallrye.health)
    implementation(libs.quarkus.micrometer.registry.prometheus)
}
