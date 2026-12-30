plugins {
    alias(libs.plugins.androidApplication) // brings Kotlin with it
    alias(libs.plugins.composeCompiler)
}

// The pipeline sets these. Passwords never go in a file.
fun pipeline(name: String) = providers.environmentVariable(name).orNull

android {
    namespace = "com.clintmod.mobiledemo.kmp"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.clintmod.mobiledemo.kmp"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // The tag is the version, so there's no version to raise here.
        versionName = pipeline("VERSION") ?: "0.0.0"
        versionCode = pipeline("BUILD_NUMBER")?.toInt() ?: 1
        buildConfigField("String", "GIT_SHA", "\"${pipeline("GIT_SHA").orEmpty()}\"")
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    val keystorePath = pipeline("KEYSTORE_PATH")
    if (keystorePath != null) {
        signingConfigs.create("upload") {
            storeFile = file(keystorePath)
            storePassword = pipeline("KEYSTORE_PASSWORD")
            keyAlias = pipeline("KEY_ALIAS")
            keyPassword = pipeline("KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("upload") // unsigned on a laptop
        }
    }

    lint {
        warningsAsErrors = true
        checkDependencies = true // the shared module too
        // These start failing when Google ships something new. Dependabot reports that instead.
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":sharedLogic"))
    implementation(platform(libs.androidx.compose.bom)) // sets the version of every Compose library
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
}
