plugins {
    id("java")
    id("maven-publish")
}

group = "dev.jsinco.discord"
version = "1.9"

repositories {
    mavenCentral()
    maven("https://storehouse.okaeri.eu/repository/maven-public/")
}

dependencies {
    compileOnly("net.dv8tion:JDA:6.7.0")
    compileOnly("club.minnced:discord-webhooks:0.8.4") {
        exclude("org.slf4j", "slf4j-api")
    }
    // Logger
    compileOnly("org.apache.logging.log4j:log4j-core:2.24.1")
    compileOnly("org.apache.logging.log4j:log4j-slf4j2-impl:2.24.1")
    compileOnly("org.apache.logging.log4j:log4j-api:2.24.1")

    // Jetbrains Annotations
    implementation("org.jetbrains:annotations:25.0.0")

    // Google guava/gson
    implementation("com.google.guava:guava:33.3.1-jre")
    implementation("com.google.code.gson:gson:2.10.1")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")

    implementation("eu.okaeri:okaeri-configs-yaml-snakeyaml:5.0.5")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(17)
    withSourcesJar()
}

publishing {
    repositories {
        maven {
            name = "jsinco-repo"
            url = uri("https://repo.jsinco.dev/releases")
            credentials(PasswordCredentials::class) {
                username = providers.environmentVariable("REPO_USERNAME").orNull
                password = providers.environmentVariable("REPO_SECRET").orNull
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }

    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}

tasks.withType<PublishToMavenRepository>().configureEach {
    doFirst {
        check(!System.getenv("REPO_USERNAME").isNullOrBlank() && !System.getenv("REPO_SECRET").isNullOrBlank()) {
            "Publishing requires REPO_USERNAME and REPO_SECRET."
        }
    }
}
