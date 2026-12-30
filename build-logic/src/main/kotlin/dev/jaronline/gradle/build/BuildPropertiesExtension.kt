package dev.jaronline.gradle.build

import dev.jaronline.gradle.project.build.BaseBuildPropertiesExtension
import dev.jaronline.gradle.project.build.GeoVersionConstraint
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import javax.inject.Inject

abstract class BuildPropertiesExtension
	@Inject
	constructor(
		private val providers: ProviderFactory,
		versionCatalogs: VersionCatalogsExtension,
	) : BaseBuildPropertiesExtension(providers, versionCatalogs) {
		val groupId = gradleProperty("group_id")
		val githubUrl = gradleProperty("github_url")

		val projectName = gradleProperty("name")
		val projectDescription = gradleProperty("description")
		val projectInceptionYear = gradleProperty("inception_year")
		val projectVersion = gradleProperty("version")

		val sonar = gradlePropertiesPrefixedBy("sonar.")

		val githubActor = environmentVariable("GITHUB_ACTOR").orNull
		val githubToken = environmentVariable("GITHUB_TOKEN").orNull

		fun gradlePropertiesPrefixedBy(propertyNamePrefix: String): Provider<Map<String, String>> =
			providers.gradlePropertiesPrefixedBy(propertyNamePrefix)
	}
