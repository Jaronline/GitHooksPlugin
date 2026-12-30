import dev.jaronline.gradle.formatting.baseJaronlineRules
import dev.jaronline.gradle.project.changelog.defaultReleaseNotesFile
import dev.jaronline.gradle.project.changelog.monorepoVersionPrefix
import dev.jaronline.gradle.project.changelog.semverIntroduction
import dev.jaronline.gradle.project.githubPackages
import dev.jaronline.gradle.project.jaronline
import dev.jaronline.gradle.project.versionedJaronlineManifest
import dev.jaronline.gradle.publish.gitScm
import dev.jaronline.gradle.publish.jaronlineDeveloper
import dev.jaronline.gradle.publish.mitLicense
import dev.jaronline.gradle.test.defaultTestLogging
import dev.jaronline.gradle.test.junitJupiter
import dev.jaronline.gradle.test.junitPlatform

plugins {
	id("dev.jaronline.build-properties")
	alias(libs.plugins.jaronline.project)
	alias(libs.plugins.jaronline.changelog)
	alias(libs.plugins.jaronline.formatting)
	`kotlin-dsl`
	alias(libs.plugins.dokka)
	alias(libs.plugins.maven.publish)
	alias(libs.plugins.sonar)
}

if (buildProperties.projectVersion.isPresent) {
	spotlessChangelog.forceNextVersion(buildProperties.projectVersion.get())
}

group = buildProperties.groupId.get()
version = spotlessChangelog.versionNext

testing {
	@Suppress("UnstableApiUsage")
	suites {
		val smokeTest =
			register<JvmTestSuite>("smokeTest") {
				targets {
					all {
						testTask.configure {
							dependsOn(tasks.publishToMavenLocal)
							systemProperty("publishedPluginVersion", version.toString())
						}
					}
				}
			}

		named<JvmTestSuite>("test") {
			targets {
				all {
					testTask.configure {
						shouldRunAfter(smokeTest)
					}
				}
			}
		}
	}
}

sonar {
	properties {
		for ((key, value) in buildProperties.sonar.get().toMap()) {
			property(key, value)
		}
	}
}

sourceSets {
	configureEach {
		java.setSrcDirs(listOf<String>())
		resources.setSrcDirs(listOf<String>())
	}
}

val smokeTest = sourceSets.named("smokeTest")

dependencies {
	testImplementation(junitJupiter("api", libs.versions.junit.get()))
	testRuntimeOnly(junitJupiter("engine"))
	testRuntimeOnly(junitPlatform("launcher"))
}

java {
	withSourcesJar()
	withJavadocJar()
}

tasks.jar {
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.processResources {
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

val sourcesJar =
	tasks.named<Jar>("sourcesJar") {
		exclude("**/Readme.md")
		duplicatesStrategy = DuplicatesStrategy.EXCLUDE
		archiveClassifier.set("sources")
	}

val javadocJar =
	tasks.named<Jar>("javadocJar") {
		from(tasks.dokkaGeneratePublicationHtml.flatMap { it.outputDirectory })
		duplicatesStrategy = DuplicatesStrategy.EXCLUDE
		archiveClassifier.set("javadoc")
	}

spotless {
	ratchetFrom = "origin/main"

	kotlinGradle {
		target(
			"*.gradle.kts",
			"build-logic/*.gradle.kts",
		)
		baseJaronlineRules()
	}

	kotlin {
		target("*/src/*/kotlin/**/*.kt")
		baseJaronlineRules()
	}
}

repositories {
	mavenCentral()
}

publishing {
	repositories {
		jaronline("releases") {
			credentials(PasswordCredentials::class.java)
		}

		githubPackages("Jaronline", "GitHooksPlugins") {
			credentials {
				username = buildProperties.githubActor
				password = buildProperties.githubToken
			}
		}
	}
}

mavenPublishing {
	signAllPublications()
	publishToMavenCentral()
	coordinates(group.toString(), base.archivesName.get(), version.toString())

	pom {
		name = buildProperties.projectName
		description = buildProperties.projectDescription
		inceptionYear = buildProperties.projectInceptionYear
		url = buildProperties.githubUrl.map { "https://$it/" }
		licenses {
			mitLicense {
				distribution = "repo"
			}
		}
		developers {
			jaronlineDeveloper()
		}
		gitScm(buildProperties.githubUrl)
	}
}

afterEvaluate {
	publishing {
		publications {
			named<MavenPublication>("pluginMaven") {
				setArtifacts(emptyList<Any>())
				artifact(tasks.jar)
				artifact(sourcesJar)
				artifact(javadocJar)
			}
		}
	}
}

dependencyLocking {
	lockAllConfigurations()
}

tasks.test {
	useJUnitPlatform()
	defaultTestLogging()
}

changelog {
	monorepoVersionPrefix(project)
	semverIntroduction()
	defaultReleaseNotesFile()
	repositoryUrl.set(buildProperties.githubUrl.map { "https://$it/" })
}

tasks.withType<Jar>().configureEach {
	versionedJaronlineManifest()
}

tasks.withType<JavaCompile>().configureEach {
	options.release.set(JavaVersion.toVersion(libs.versions.java.get()).majorVersion.toInt())
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get()))
	}
}

idea {
	module {
		isDownloadSources = true
		isDownloadJavadoc = false
	}
}

eclipse {
	classpath {
		isDownloadSources = true
		isDownloadJavadoc = false
	}
}

gradlePlugin {
	testSourceSets(smokeTest.get())

	plugins {
		register("gitHooks") {
			id = "dev.jaronline.git-hooks"
			implementationClass = "dev.jaronline.gradle.git.GitHooksPlugin"
		}
	}
}
