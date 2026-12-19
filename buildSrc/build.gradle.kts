import org.gradle.util.GradleVersion

plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
}

repositories {
    gradlePluginPortal()
    google()
    mavenCentral()
}

dependencies {
    implementation("com.android.tools.build:gradle:7.2.1")
    implementation(kotlin("gradle-plugin", version = "1.5.31"))
    implementation("io.github.gradle-nexus:publish-plugin:1.1.0")
    implementation("org.jetbrains.dokka:dokka-gradle-plugin:2.3.1")

    constraints {
        implementation("org.jetbrains.kotlin:kotlin-stdlib:1.6.0")
        implementation("com.fasterxml.jackson.core:jackson-databind:2.23.1")
        runtimeOnly("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.1.0")
        runtimeOnly("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.1.0")
    }
}

group = "build"

gradlePlugin {
    plugins {
        register("airshipPublish") {
            id = "airship-publish"
            implementationClass = "AirshipPublishPlugin"
        }
        register("airshipDokka") {
            id = "airship-dokka"
            implementationClass = "AirshipDokkaPlugin"
        }
        register("airshipDoclava") {
            id = "airship-doclava"
            implementationClass = "AirshipDoclavaPlugin"
        }
        register("airshipModule") {
            id = "airship-module"
            implementationClass = "AirshipModulePlugin"
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

configurations.all {
    resolutionStrategy.eachDependency {
        val version = requested.version
        if (requested.group == "org.jetbrains.kotlin" && requested.name == "kotlin-stdlib" &&
            version != null && GradleVersion.version(version) < GradleVersion.version("1.6.0")
        ) {
            useVersion("1.6.0")
        }
    }
}
