import org.jreleaser.model.Active

plugins {
    id("java")
    id("maven-publish")
    id("org.jreleaser") version "1.18.0"
}

java {
    withJavadocJar()
    withSourcesJar()
}

// Compile for Java 17 regardless of which JDK runs the build, so the published jar works on Java 17+
tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

val stagingRepositoryPath: String = "${rootDir.getCanonicalFile()}/build/staging-deploy"
extra.apply {
    set("stagingRepositoryPath", stagingRepositoryPath)
}



group = "org.entur"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            //artifact(tasks.named<Jar>("sourcesJar"))
            //artifact(tasks.named<Jar>("javadocJar"))

            //packaging = "jar"
            groupId = project.group.toString()
            artifactId = project.name
            version = project.version.toString()

            pom {
                name.set("Polyline")
                description.set("Polyline encoder and decoder")
                url.set("https://github.com/entur/${project.name}")
                licenses {
                    license {
                        name.set("European Union Public Licence v. 1.2")
                        url.set("https://www.eupl.eu/")
                    }
                }

                developers {
                    developer {
                        id.set("someid")
                        name.set("Sigurhjörtur Snorrason")
                        email.set("sigurhjortur.snorrason@entur.no")
                    }
                }

                scm {
                    connection.set("scm:git:https://github.com/entur/${project.name}.git")
                    developerConnection.set("scm:git:https://github.com/entur/${project.name}.git")
                    url.set("https://github.com/entur/${project.name}")
                }
            }
        }
    }
    repositories {
        mavenLocal()
        maven {
            url = uri(stagingRepositoryPath)
        }
    }
}

jreleaser {
    signing {
        active.set(Active.ALWAYS)
        armored.set(true)
    }
    deploy {
        maven {
            mavenCentral {
                register("release") {
                    active.set(Active.RELEASE)
                    url = "https://central.sonatype.com/api/v1/publisher"
                    stagingRepository(stagingRepositoryPath)
                }
            }
            nexus2 {
                create("snapshot") {
                    active.set(Active.SNAPSHOT)
                    applyMavenCentralRules.set(true)
                    snapshotSupported.set(true)
                    closeRepository.set(true)
                    releaseRepository.set(true)
                    url.set("https://ossrh-staging-api.central.sonatype.com/service/local")
                    snapshotUrl.set("https://central.sonatype.com/repository/maven-snapshots/")
                    stagingRepository(stagingRepositoryPath)
                }
            }
        }
    }
    release {
        github {
            skipTag = false // Skip creating a new github tag?
            skipRelease = true // Skip creating a new github release?
        }
    }
}


dependencies {
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.13.4")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.13.4")
}

tasks.test {
    useJUnitPlatform()
}