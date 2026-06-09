 val jwtVersion = "0.13.0"
val bucket4jVersion = "8.10.1"

plugins {
    java
    id("org.springframework.boot") version "3.5.5"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.graalvm.buildtools.native") version "0.10.6"
    id("org.sonarqube") version "7.0.1.6134" // Controleer voor de zekerheid de laatste versie
    id("jacoco")
}

group = "nl.jensvanrozendaal"
version = "0.0.1-SNAPSHOT"
description = "SharedListsAPIMVP"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}


dependencies {
    // spring JPA
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    // Spring h2
    implementation("com.h2database:h2")
    // Spring data rest
    implementation("org.springframework.boot:spring-boot-starter-data-rest")
    // Bucket4j for rate limiting
    implementation("com.bucket4j:bucket4j-core:$bucket4jVersion")
    // JWT dependencies:
    implementation("io.jsonwebtoken:jjwt-api:$jwtVersion")
    implementation("org.springframework.boot:spring-boot-starter-web-services")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:$jwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:$jwtVersion")
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql")
    testRuntimeOnly("com.h2database:h2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    compileOnly("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    annotationProcessor("org.projectlombok:lombok")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

sonar {
    properties {
        property("sonar.projectKey", "I558771_sharedlists_386d8b4d-545e-473b-8af7-e36d81e04549")
        property("sonar.projectName", "SharedLists")
        property("sonar.qualitygate.wait", true)
    }
}

tasks.jacocoTestReport {
    reports {
        xml.required.set(true)
    }
}


// Zorg dat jacoco draait na de tests
tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
}