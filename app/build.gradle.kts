plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.spotless)
}

android {
    namespace = "dev.georgejr.fitme"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "dev.georgejr.fitme"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    sourceSets.getByName("debug").assets.directories.add(
        layout.buildDirectory
            .dir("generated/roomSchemas")
            .get()
            .asFile.absolutePath,
    )

    lint {
        abortOnError = true
        warningsAsErrors = false
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

spotless {
    kotlin {
        target("src/**/*.kt")
        ktlint(libs.versions.ktlint.get()).editorConfigOverride(
            mapOf("ktlint_function_naming_ignore_when_annotated_with" to "Composable"),
        )
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.turbine)
    testImplementation(libs.robolectric)
    testImplementation(libs.mockk)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}

/**
 * Robolectric reads assets from the merged debug assets, so the exported Room schemas are copied
 * into the debug variant by AGP. The release APK never ships them.
 */
abstract class CopyRoomSchemasTask : DefaultTask() {
    @get:InputDirectory
    abstract val schemas: DirectoryProperty

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun copy() {
        val target = output.get().asFile
        target.deleteRecursively()
        schemas.get().asFile.copyRecursively(target, overwrite = true)
    }
}

val copyRoomSchemasToDebugAssets =
    tasks.register<CopyRoomSchemasTask>("copyRoomSchemasToDebugAssets") {
        schemas.set(layout.projectDirectory.dir("schemas"))
        output.set(layout.buildDirectory.dir("generated/roomSchemas"))
    }

// AGP 9.4.1 does not wire generated assets into every lint task, so declare it explicitly.
tasks.matching { it.name.contains("lint", ignoreCase = true) }.configureEach {
    dependsOn(copyRoomSchemasToDebugAssets)
}

androidComponents {
    onVariants { variant ->
        if (variant.buildType == "debug") {
            variant.sources.assets?.addGeneratedSourceDirectory(
                copyRoomSchemasToDebugAssets,
                CopyRoomSchemasTask::output,
            )
        }
    }
}
