plugins {
    kotlin("jvm") version "1.7.0"
    application
}

repositories { mavenCentral() }

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

application { mainClass.set("migration.MainKt") }
