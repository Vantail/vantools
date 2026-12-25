plugins {
    java
    application
    id("org.graalvm.buildtools.native") version "1.1.21"
}

repositories {
    mavenCentral()
}

application {
    mainClass = "main"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

graalvmNative {
    binaries {
        named("main") {
            imageName = "van"
        }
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

val checkMacOS = tasks.register("checkMacOS") {
    description = "Checks that the current operating system is macOS."
    doLast {
        if (!System.getProperty("os.name").lowercase().contains("mac")) {
            throw GradleException("buildMac requires macOS.")
        }
    }
}

tasks.register("buildMac") {
    group = "build"
    description = "Builds the native macOS binary with GraalVM Native Image."
    dependsOn(checkMacOS, tasks.named("nativeCompile"))
}

tasks.named("nativeCompile") {
    mustRunAfter(checkMacOS)
}
