import java.util.Properties

plugins {
    alias(libs.plugins.starter.android.application)
    alias(libs.plugins.kotlin.serialization)
}

// Secrets and per-machine config live in local.properties (git-ignored), e.g.
//   api.baseUrl=https://api.myservice.com/
//   api.key=abc123
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

android {
    namespace = "com.starter.template"

    defaultConfig {
        applicationId = "com.starter.template"
        versionCode = 3
        versionName = "0.3.0"

        buildConfigField("String", "API_BASE_URL", "\"${localProperties.getProperty("api.baseUrl", "https://api.example.com/")}\"")
        buildConfigField("String", "API_KEY", "\"${localProperties.getProperty("api.key", "")}\"")
        // GitHub repo used by the in-app Releases updater.
        buildConfigField("String", "GITHUB_OWNER", "\"Gascanio101\"")
        buildConfigField("String", "GITHUB_REPO", "\"lup-rentals\"")
    }

    signingConfigs {
        create("sideload") {
            storeFile = file("lup-rentals-sideload.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("sideload")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("sideload")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    // Keep every language in the base APK so the in-app ES/CA/EN switcher works offline.
    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    implementation(project(":styles"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.bundles.koin)
    testImplementation(libs.koin.test)

    implementation(libs.bundles.networking)
}
