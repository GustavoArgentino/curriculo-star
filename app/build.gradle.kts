plugins {
	alias(libs.plugins.android.application) apply false
	alias(libs.plugins.kotlin.android) apply false
	alias(libs.plugins.kotlin.compose) apply false
	alias(libs.plugins.kotlin.serialization) apply false
}

if (rootDir.absolutePath.any { it.code > 127 }) {
	val folderWithoutAccent = File(System.getProperty("user.home"), ".curriculo-star-build")
	allprojects {
		layout.buildDirectory.set(File(folderWithoutAccent, path.replace(':', '_').ifEmpty { "_root" }))
	}
}
