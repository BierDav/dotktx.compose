// Runs Room's code generator over the tests' databases: gradle kspKotlinLinuxX64
// Room doesn't know .NET. What it generates for Kotlin/Native has no reflection and is plain Kotlin, which DotKt compiles.
// Nothing native is built, so this runs on every OS.
plugins {
    kotlin("multiplatform") version "2.5.0"
    id("com.google.devtools.ksp") version "2.3.16"
    id("androidx.room3") version "3.0.3"
}
layout.buildDirectory = file("../../artifacts/room-tests-ksp")
kotlin {
    linuxX64()
    sourceSets.commonMain {
        kotlin.srcDirs("upstream", "features")
        dependencies {
            implementation("androidx.room3:room3-runtime:3.0.3")
            implementation("androidx.room3:room3-paging:3.0.3")
            implementation("androidx.sqlite:sqlite-async:2.7.1")
            implementation("androidx.paging:paging-common:3.5.3")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
        }
    }
}
room3 { schemaDirectory("$projectDir/schemas") }
dependencies { add("kspLinuxX64", "androidx.room3:room3-compiler:3.0.3") }
