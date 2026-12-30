plugins {
    kotlin("jvm") version "2.3.20"
    `java-library`
    `maven-publish`
}

group = "org.vib"
version = "1.0.0-SNAPSHOT"

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}


repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.vib:toolbox:1.4-SNAPSHOT")
    implementation("org.vib:logs-processing:1.3.1-SNAPSHOT")
    implementation("org.slf4j:slf4j-api:2.0.13")

}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(11)
}

java {
    withJavadocJar()
    withSourcesJar()
}
