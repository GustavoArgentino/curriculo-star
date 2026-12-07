import java.net.URI
import java.util.Properties

plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.android)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.kotlin.serialization)
}

val localProperties = Properties().apply {
	val file = rootProject.file("local.properties")
	if (file.exists()) file.inputStream().use { load(it) }
}
val serverUrl: String = (localProperties.getProperty("server.url") ?: "http://10.0.2.2:8080/")
	.let { if (it.endsWith("/")) it else "$it/" }
val serverHost: String = URI(serverUrl).host
val googleWebClientId: String = localProperties.getProperty("google.webClientId") ?: ""

android {
	namespace = "br.com.curriculostar.app"
	compileSdk = 36

	defaultConfig {
		applicationId = "br.com.curriculostar.app"
		minSdk = 26
		targetSdk = 36
		versionCode = 1
		versionName = "0.1.0"
		buildConfigField("String", "SERVER_URL", "\"$serverUrl\"")
		buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
	}

	buildTypes {
		release {
			isMinifyEnabled = false
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	buildFeatures {
		compose = true
		buildConfig = true
	}
	testOptions {
		unitTests.isReturnDefaultValues = true
	}
}

abstract class GenerateNetworkConfig : DefaultTask() {
	@get:Input abstract val hosts: ListProperty<String>
	@get:OutputDirectory abstract val output: DirectoryProperty

	@TaskAction
	fun generate() {
		val domains = hosts.get().distinct().joinToString("\n") {
			"		<domain includeSubdomains=\"false\">$it</domain>"
		}
		val file = output.get().file("xml/network_security_config.xml").asFile
		file.parentFile.mkdirs()
		file.writeText(
			"""
			|<?xml version="1.0" encoding="utf-8"?>
			|<network-security-config>
			|    <base-config cleartextTrafficPermitted="false" />
			|    <domain-config cleartextTrafficPermitted="true">
			|$domains
			|    </domain-config>
			|</network-security-config>
			|""".trimMargin()
		)
	}
}

androidComponents {
	onVariants { variant ->
		val task = tasks.register<GenerateNetworkConfig>("generateNetworkConfig${variant.name.replaceFirstChar { it.uppercase() }}") {
			hosts.set(listOf("10.0.2.2", "localhost", "127.0.0.1", serverHost))
		}
		variant.sources.res?.addGeneratedSourceDirectory(task, GenerateNetworkConfig::output)
	}
}

kotlin {
	compilerOptions {
		jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
	}
}

dependencies {
	implementation(libs.androidx.core.ktx)
	implementation(libs.androidx.activity.compose)
	implementation(libs.androidx.lifecycle.runtime.compose)
	implementation(libs.androidx.lifecycle.viewmodel.compose)
	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.androidx.compose.ui)
	implementation(libs.androidx.compose.ui.tooling.preview)
	implementation(libs.androidx.compose.material3)
	implementation(libs.androidx.compose.material.icons.extended)
	implementation(libs.androidx.navigation.compose)
	implementation(libs.retrofit)
	implementation(libs.retrofit.kotlinx.serialization)
	implementation(libs.okhttp)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.androidx.credentials)
	implementation(libs.androidx.credentials.play.services)
	implementation(libs.googleid)
	implementation(libs.androidx.datastore.preferences)
	debugImplementation(libs.androidx.compose.ui.tooling)

	testImplementation(libs.junit)
	testImplementation(libs.kotlinx.coroutines.test)
	testImplementation(libs.okhttp.mockwebserver)
}
