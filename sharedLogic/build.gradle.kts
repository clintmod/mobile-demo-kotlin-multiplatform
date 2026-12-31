plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
}

kotlin {
    jvmToolchain(17)

    android {
        namespace = "com.clintmod.mobiledemo.kmp.sharedlogic"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        withHostTest {} // runs the shared tests on Java too, not only on a simulator
    }

    listOf(
        iosArm64(), // a phone
        iosSimulatorArm64(), // the simulator, on CI and on an Apple Silicon Mac
        iosX64(), // the simulator, on an Intel Mac
    ).forEach { target ->
        target.binaries.framework {
            baseName = "SharedLogic"
            isStatic = true // becomes part of the app, so there's no second binary to sign
        }
    }

    sourceSets {
        commonMain.dependencies { implementation(libs.kotlinx.datetime) }
        commonTest.dependencies { implementation(libs.kotlin.test) }
    }
}
