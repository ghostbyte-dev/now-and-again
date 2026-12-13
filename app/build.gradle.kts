import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.kotlinx.datetime)
            implementation(libs.multiplatform.settings)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.lifecycle.runtime.ktx)
            implementation(libs.androidx.glance.appwidget)
            implementation(libs.androidx.glance.material3)
            implementation(libs.androidx.work.runtime.ktx)
            implementation(libs.androidx.room.ktx)
        }

        iosMain.dependencies {
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

compose.resources {
    packageOfResClass = "dev.ghostbyte.nowandagain.generated.resources"
}

android {
    namespace = "dev.ghostbyte.nowandagain"
    compileSdk = 37
    compileSdkMinor = 2

    sourceSets["main"].manifest.srcFile("src/main/AndroidManifest.xml")
    sourceSets["main"].res.srcDirs("src/main/res")

    defaultConfig {
        applicationId = "dev.ghostbyte.nowandagain"
        minSdk = 29
        targetSdk = 37
        versionCode = providers.gradleProperty("VERSION_CODE").get().toInt()
        versionName = providers.gradleProperty("VERSION_NAME").get()
    }

    androidResources { localeFilters += listOf("en", "de") }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    add("kspCommonMainMetadata", libs.androidx.room.compiler)
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

val syncIosVersion = tasks.register("syncIosVersion") {
    val rootDir = project.rootDir
    val propertiesFile = File(rootDir, "gradle.properties")
    val configFile = File(rootDir, "iosApp/Configuration/Config.xcconfig")

    inputs.file(propertiesFile)
    outputs.file(configFile)

    doLast {
        if (!propertiesFile.exists() || !configFile.exists()) return@doLast
        val props = Properties()
        propertiesFile.inputStream().use { props.load(it) }

        val versionCode = props.getProperty("VERSION_CODE") ?: "1"
        val versionName = props.getProperty("VERSION_NAME") ?: "1.0"

        var content = configFile.readText()
        content = content.replace(Regex("CURRENT_PROJECT_VERSION=.*"), "CURRENT_PROJECT_VERSION=$versionCode")
        content = content.replace(Regex("MARKETING_VERSION=.*"), "MARKETING_VERSION=$versionName")
        configFile.writeText(content)
    }
}

tasks.matching { it.name.contains("embedAndSignAppleFramework") || it.name.startsWith("compileKotlinIos") }.configureEach {
    dependsOn(syncIosVersion)
}
