package dev.jaronline.gradle.git

import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class GitHooksPlugin : Plugin<Settings> {
	private val logger: Logger = LoggerFactory.getLogger(this::class.java)

	override fun apply(settings: Settings): Unit = settings.run {
		runCatching {
			logger.info("Configuring git hooks")

			providers
				.exec {
					commandLine("git", "config", "--local", "core.hooksPath", ".githooks")
				}.result
				.get()

			logger.info("Git hooks configured")
		}.onFailure {
			logger.error("Could not auto-configure Git hooks: ${it.message}")
		}
	}
}