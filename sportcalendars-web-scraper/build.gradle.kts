import org.gradle.jvm.tasks.Jar

plugins {
    id("java")
    id("application")
    id("com.gradleup.shadow") version "9.6.1"
}

application {
    mainClass.set("org.doral.sportcalendars.webscraper.runner.WebScraperApp")
}

group = "org.doral"
version = "1.0-SNAPSHOT"

// run.sh expects the unversioned fat jar name produced by the old Ktor plugin.
tasks.named<Jar>("shadowJar") {
    archiveVersion.set("")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("info.picocli:picocli:4.7.7")
    implementation("org.htmlunit:htmlunit:5.10.0")
    implementation("org.mnode.ical4j:ical4j:4.5.0")
    implementation("org.apache.commons:commons-collections4:4.6.0")
    implementation("org.slf4j:slf4j-api:2.0.20")
    implementation("com.google.guava:guava:33.8.0-jre")
    runtimeOnly("ch.qos.logback:logback-core:1.6.10")
    runtimeOnly("ch.qos.logback:logback-classic:1.6.10")

    constraints {
        implementation("commons-beanutils:commons-beanutils:1.11.0") {
            because("Fixes CVE-2025-48734 in the transitive commons-validator dependency")
        }
    }

    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.25.0")
}

tasks.test {
    useJUnitPlatform()
}