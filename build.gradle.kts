plugins {
    application
    kotlin("jvm") version "2.5.0"
    id("org.graalvm.buildtools.native") version "1.1.21"
}

kotlin {
    jvmToolchain(25)
}

sourceSets {
    main {
        kotlin.setSrcDirs(listOf("src"))
    }
    test {
        kotlin.setSrcDirs(listOf("tests"))
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("MainKt")
}

graalvmNative {
    binaries {
        named("main") {
            imageName.set("vantools")
        }
    }
}

// Platform targets are declared explicitly so that Windows x64 and Linux x64
// stay prepared while only macOS ARM64 is active for native builds.
val nativeTargets = mapOf(
    "macos-arm64" to true,
    "windows-x64" to false,
    "linux-x64" to false,
)

val hostNativeTarget = run {
    val osName = System.getProperty("os.name").lowercase()
    val osArch = System.getProperty("os.arch").lowercase()
    val operatingSystem = when {
        osName.contains("mac") -> "macos"
        osName.contains("win") -> "windows"
        osName.contains("linux") -> "linux"
        else -> osName
    }
    val architecture = when (osArch) {
        "aarch64", "arm64" -> "arm64"
        "amd64", "x86_64" -> "x64"
        else -> osArch
    }
    "$operatingSystem-$architecture"
}

tasks.matching { task ->
    task.name == "nativeCompile" || task.name == "nativeTestCompile"
}.configureEach {
    onlyIf { nativeTargets[hostNativeTarget] == true }
}

tasks.test {
    useJUnitPlatform()
}
