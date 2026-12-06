import java.util.Locale
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.spotless)
    alias(libs.plugins.kover)
    alias(libs.plugins.kotlin.serialization)
}

// `version.properties` is the single source of truth for the release version (SPEC D64). The
// release workflow validates the pushed tag against it before building.
val versionProperties =
    Properties().apply {
        val file = rootProject.file("version.properties")
        require(file.isFile) { "version.properties is missing at $file" }
        file.inputStream().use { load(it) }
    }

val appVersionName: String =
    versionProperties.getProperty("VERSION_NAME")
        ?: error("VERSION_NAME is missing from version.properties")

val appVersionCode: Int =
    versionProperties.getProperty("VERSION_CODE")?.toIntOrNull()
        ?: error("VERSION_CODE must be an integer in version.properties")

android {
    namespace = "dev.georgejr.fitme"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "dev.georgejr.fitme"
        minSdk = 26
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing is supplied by the environment (SPEC D61): the keystore never enters the
    // repository. Local builds without these variables produce an unsigned release APK instead of
    // failing, so `make verify` and `make release` stay usable on a fresh checkout. When
    // FITME_KEYSTORE_PATH is set, the other three are required: a half-configured keystore must
    // fail here, not later inside the signing task.
    //
    // `providers.environmentVariable` reads the client's environment, unlike `System.getenv`,
    // which can return the long-lived Gradle daemon's environment.
    signingConfigs {
        val keystorePath = providers.environmentVariable("FITME_KEYSTORE_PATH").orNull
        if (!keystorePath.isNullOrBlank()) {
            val keystoreSecret = providers.environmentVariable("FITME_KEYSTORE_PASSWORD").orNull
            val alias = providers.environmentVariable("FITME_KEY_ALIAS").orNull
            val keySecret = providers.environmentVariable("FITME_KEY_PASSWORD").orNull
            check(!keystoreSecret.isNullOrBlank() && !alias.isNullOrBlank() && !keySecret.isNullOrBlank()) {
                "FITME_KEYSTORE_PATH is set, so FITME_KEYSTORE_PASSWORD, FITME_KEY_ALIAS and " +
                    "FITME_KEY_PASSWORD are required too."
            }
            create("release") {
                storeFile = rootProject.file(keystorePath)
                storePassword = keystoreSecret
                keyAlias = alias
                keyPassword = keySecret
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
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

// Generated code is not part of the coverage gate; the layers below are hand-written.
kover {
    reports {
        filters {
            excludes {
                classes(
                    "androidx.*",
                    "android.*",
                    "kotlin.*",
                    "kotlinx.*",
                    "*_Impl*",
                    "*_ImplKt",
                    "*_Factory",
                    "*_MembersInjector",
                    "*Module_*",
                    "Hilt_*",
                    "Compose*",
                )
            }
        }
    }
}

// Line-coverage gate per layer (D-03). Kover 0.9.11 only verifies one global threshold through the
// project DSL, so the per-layer rules are enforced here from the XML report Kover generates.
val coverageRules: Map<String, Int> =
    mapOf(
        "dev.georgejr.fitme.domain." to 90,
        "dev.georgejr.fitme.data." to 80,
    )

private fun org.w3c.dom.Element.lineCounter(): Pair<Int, Int> {
    var covered = 0
    var missed = 0
    val nodes = childNodes
    for (i in 0 until nodes.length) {
        val node = nodes.item(i)
        if (node is org.w3c.dom.Element && node.tagName == "counter" && node.getAttribute("type") == "LINE") {
            covered += node.getAttribute("covered").toInt()
            missed += node.getAttribute("missed").toInt()
        }
    }
    return covered to missed
}

tasks.register("verifyCoverage") {
    group = "verification"
    description = "Fails when a layer is below its line-coverage threshold."
    dependsOn("koverXmlReport")

    val report = layout.buildDirectory.file("reports/kover/report.xml")
    doLast {
        val xml = report.get().asFile
        check(xml.isFile) { "Coverage report not found at $xml" }

        val document =
            javax.xml.parsers.DocumentBuilderFactory
                .newInstance()
                .newDocumentBuilder()
                .parse(xml)

        val failures = mutableListOf<String>()
        val classes = document.getElementsByTagName("class")
        coverageRules.forEach { (prefix, minimum) ->
            var covered = 0
            var missed = 0
            for (i in 0 until classes.length) {
                val element = classes.item(i) as org.w3c.dom.Element
                val name = element.getAttribute("name").replace('/', '.')
                if (!name.startsWith(prefix) || "_Impl" in name) continue
                val (layerCovered, layerMissed) = element.lineCounter()
                covered += layerCovered
                missed += layerMissed
            }
            val total = covered + missed
            val percent = if (total == 0) 100.0 else 100.0 * covered / total
            if (percent < minimum) {
                failures +=
                    String.format(
                        Locale.ROOT,
                        "%s: %.2f%% (required %d%%, %d/%d lines)",
                        prefix,
                        percent,
                        minimum,
                        covered,
                        total,
                    )
            }
        }

        if (failures.isNotEmpty()) {
            throw GradleException("Coverage gate failed:\n" + failures.joinToString("\n"))
        }
    }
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
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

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
