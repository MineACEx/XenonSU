@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        // The COUI fork is not on any remote. It is published to mavenLocal on the machine
        // that builds it, and that is where CI fell over: the runner has no mavenLocal, so
        // every coui-* artifact failed to resolve. libs/m2repo is a checked-in Maven
        // repository holding exactly those artifacts, so a clean checkout can build.
        maven { url = uri("libs/m2repo") }
        // Still first for local work: a fresh publish overrides the checked-in copy.
        mavenLocal()
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "KernelSU"
include(":app")
