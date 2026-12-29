package dev.jaronline.gradle.git

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class PluginImplementationSmokeTest {
	@TempDir
	lateinit var projectDir: File

	private val settingsFile by lazy { projectDir.resolve("settings.gradle.kts") }
	private val buildFile by lazy { projectDir.resolve("build.gradle.kts") }

	@Test
	fun `test plugin implementationClass exists`() {
		settingsFile.writeText(
			"""
			plugins {
				id("dev.jaronline.git-hooks")
			}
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
			.withPluginClasspath()
			.withArguments("smokeCheck")
			.build()

		assertEquals(TaskOutcome.SUCCESS, result.task(":smokeCheck")?.outcome)
	}
}