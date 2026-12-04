dependencies {
    implementation(project(":libs:platform"))
    implementation(project(":libs:databases"))
    implementation(project(":libs:core"))

    implementation(libs.jackson.module.kotlin)
    implementation(libs.quarkus.scheduler)
    implementation(libs.quarkus.smallrye.health)
    implementation(libs.quarkus.micrometer.registry.prometheus)
}
