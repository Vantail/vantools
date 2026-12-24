plugins {
    java
    application
    kotlin("jvm") version "2.5.0"
}

repositories {
    mavenCentral()
}

application {
    mainClass = "MainKt"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

kotlin {
    jvmToolchain(25)

    sourceSets.named("main") {
        kotlin.setSrcDirs(listOf("src"))
    }
    sourceSets.named("test") {
        kotlin.setSrcDirs(listOf("tests"))
    }
}

sourceSets {
    named("main") {
        java.setSrcDirs(listOf("src"))
    }
    named("test") {
        java.setSrcDirs(listOf("tests"))
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.14.5"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
