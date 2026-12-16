plugins {
    kotlin("jvm") version "2.5.0"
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
