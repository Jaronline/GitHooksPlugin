package dev.jaronline.gradle.git

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class PublishedPluginSmokeTest {
	@TempDir
	lateinit var projectDir: File

	private val settingsFile by lazy { projectDir.resolve("settings.gradle.kts") }
	private val buildFile by lazy { projectDir.resolve("build.gradle.kts") }

	@Test
	fun `test resolves plugin marker and transitive dependencies from mavenLocal`() {
		val pluginVersion = System.getProperty("publishedPluginVersion")
			?: error("Missing publishedPluginVersion system property")

		settingsFile.writeText(
			"""
			pluginManagement {
				repositories {
					mavenLocal()
				}
			}
			
			dependencyResolutionManagement {
				repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
				repositories {
					mavenLocal()
				}
			}
			
			plugins {
				id("dev.jaronline.git-hooks") version "$pluginVersion"
			}
			
			rootProject.name = "consumer-smoke-test"
			""".trimIndent()
		)

		buildFile.writeText(
			"""
			tasks.register("smokeCheck") {
				doLast {
					println("Plugin applied successfully")
				}
			}
			""".trimIndent()
		)

		val result = GradleRunner.create()
			.withProjectDir(projectDir)
			.withArguments("smokeCheck", "--refresh-dependencies")
			.build()

		assertEquals(TaskOutcome.SUCCESS, result.task(":smokeCheck")?.outcome)
	}
}