plugins {
    kotlin("jvm") version "2.4.20"
    id("org.jetbrains.dokka") version "2.2.0"
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
    jacoco
    application
}

group = "ie.setu"
version = "7.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("tools.jackson.core:jackson-databind:3.1.4")
    implementation("tools.jackson.module:jackson-module-kotlin:3.1.4")
    implementation("tools.jackson.dataformat:jackson-dataformat-xml:3.1.4")
}

kotlin {
    jvmToolchain(25)
}

ktlint {
    version.set("1.8.0")
}

tasks.test {
    useJUnitPlatform()
    // report is always generated after tests run
    finalizedBy(tasks.jacocoTestReport)
}

application {
    mainClass.set("MainKt")
}

tasks.run.configure {
    standardInput = System.`in`
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }

    // Fat jar: include all runtime dependencies
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath
            .get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
}

tasks.jacocoTestCoverageVerification {
    // Coverage gate: the model and service packages must stay at 80% line coverage or better
    violationRules {
        rule {
            element = "PACKAGE"
            includes = listOf("model", "service")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs the tests, ktlint and the coverage gate."
    dependsOn("ktlintCheck", "test", "jacocoTestCoverageVerification")
}
