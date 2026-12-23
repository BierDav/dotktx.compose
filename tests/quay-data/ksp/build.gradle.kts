// Room's code for Quay's database (artifacts/snapshot), as tests/room-tests makes its own: gradlew kspKotlinLinuxX64
plugins {
    kotlin("multiplatform") version "2.5.0"
    id("com.google.devtools.ksp") version "2.3.16"
    id("androidx.room3") version "3.0.3"
}
val data = file("../../../artifacts/snapshot/client/core/data")
layout.buildDirectory = file("../../../artifacts/quay-ksp")
kotlin {
    linuxX64()
    sourceSets.commonMain {
        kotlin.srcDirs("$data/src/commonMain/kotlin/quay/data/db", "$data/src/commonMain/kotlin/quay/data/model")
        dependencies {
            implementation("androidx.room3:room3-runtime:3.0.3")
            implementation("androidx.room3:room3-paging:3.0.3")
            implementation("androidx.sqlite:sqlite-async:2.7.1")
            implementation("androidx.paging:paging-common:3.5.3")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
        }
    }
}
room3 { schemaDirectory("$data/schemas") }
dependencies { add("kspLinuxX64", "androidx.room3:room3-compiler:3.0.3") }
