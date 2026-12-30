pluginManagement {
	repositories {
		exclusiveContent {
			forRepository { maven("https://maven.blamejared.com/") }
			filter {
				includeGroup("net.mezzdev.java-formatting")
				includeModule("net.mezzdev.gradle", "JavaFormatting")
			}
		}
		maven("https://maven.jaronline.dev/releases/") {
			name = "jaronline"
		}
		gradlePluginPortal()
	}
	includeBuild("build-logic")
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version ("1.0.0")
	id("dev.jaronline.git-hooks") version ("0.1.0")
}

rootProject.name = "git-hooks-plugin"
