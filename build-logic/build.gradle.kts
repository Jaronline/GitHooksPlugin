plugins {
	`kotlin-dsl`
}

repositories {
	exclusiveContent {
		forRepository { maven("https://maven.blamejared.com/") }
		filter {
			includeGroup("net.mezzdev.java-formatting")
			includeModule("net.mezzdev.gradle", "JavaFormatting")
		}
	}
	mavenCentral()
	gradlePluginPortal()
	maven("https://maven.jaronline.dev/releases") {
		name = "jaronline"
	}
}

dependencies {
	implementation(libs.jaronline.build.logic)
}

dependencyLocking {
	lockAllConfigurations()
}

gradlePlugin {
	plugins {
		register("buildProperties") {
			id = "dev.jaronline.build-properties"
			implementationClass = "dev.jaronline.gradle.build.BuildPropertiesPlugin"
		}
	}
}

sourceSets {
	named("main") {
		java.setSrcDirs(listOf<String>())
		resources.setSrcDirs(listOf<String>())
	}
	named("test") {
		java.setSrcDirs(listOf<String>())
		kotlin.setSrcDirs(listOf<String>())
		resources.setSrcDirs(listOf<String>())
	}
}
