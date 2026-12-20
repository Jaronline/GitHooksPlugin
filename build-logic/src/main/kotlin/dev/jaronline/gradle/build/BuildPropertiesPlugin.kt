package dev.jaronline.gradle.build

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.the

class BuildPropertiesPlugin : Plugin<Project> {
	override fun apply(project: Project): Unit = project.run {
		val versionCatalogs = the<VersionCatalogsExtension>()
		project.extensions.create<BuildPropertiesExtension>("buildProperties", versionCatalogs)
	}
}
