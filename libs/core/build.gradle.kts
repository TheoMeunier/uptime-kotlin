dependencies {
    implementation(project(":libs:platform"))
    implementation(project(":libs:databases"))

    implementation(libs.quarkus.rest.jackson)
    implementation(libs.quarkus.hibernate.validator)
    implementation(libs.quarkus.mailer)
    implementation(libs.quarkus.scheduler)
    implementation(libs.quarkus.smallrye.health)
    implementation(libs.quarkus.micrometer.registry.prometheus)
    implementation(libs.quarkus.jdbc.mssql)
    implementation(libs.quarkus.jdbc.mysql)
    implementation(libs.quarkus.jdbc.mariadb)
    implementation(libs.quarkus.jdbc.oracle)
    implementation(libs.quarkus.messaging.kafka)
    implementation(libs.quarkus.mongodb.client)
    implementation(libs.minidns)
    implementation(libs.jsch)
    implementation(libs.jackson.module.kotlin)
    implementation(rootProject.libs.quarkus.arc)

    testImplementation(libs.junit)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
