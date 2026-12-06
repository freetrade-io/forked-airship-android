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
    implementation(kotlin("gradle-plugin", version = "1.6.0"))
    implementation("io.github.gradle-nexus:publish-plugin:1.1.0")
    implementation("org.jetbrains.dokka:dokka-gradle-plugin:2.3.0")

    constraints {
        implementation("com.fasterxml.jackson.core:jackson-core:2.22.3") {
            because("CVE-2026-89407: jackson-core 2.22.2 is vulnerable")
        }
        runtimeOnly("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.1.0") {
            because("AIKIDO-2026-550292: kotlin-stdlib-jdk7 <= 2.0.21 is vulnerable")
        }
        runtimeOnly("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.1.0") {
            because("AIKIDO-2026-550292: kotlin-stdlib-jdk8 <= 2.0.21 is vulnerable")
        }
    }
}

configurations.configureEach {
    resolutionStrategy.eachDependency {
        // CVE-2022-24329: kotlin-stdlib < 1.6.0 is vulnerable (Gradle's kotlin-dsl still requests 1.5.31)
        if (requested.group == "org.jetbrains.kotlin" &&
            requested.name in listOf("kotlin-stdlib", "kotlin-stdlib-jdk7", "kotlin-stdlib-jdk8") &&
            requested.version?.matches(Regex("1\\.[0-5]\\..*")) == true
        ) {
            useVersion("1.6.0")
        }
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
