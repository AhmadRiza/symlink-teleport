pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // Lets Gradle auto-provision the JDK 21 toolchain the IntelliJ Platform Gradle Plugin
    // requires, instead of failing when no matching JDK is already installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "symlink-teleport"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
