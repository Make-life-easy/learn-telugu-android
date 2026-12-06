import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING

plugins {
    alias(libs.plugins.learntelugu.kmp.compose)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            binaryOption("bundleId", "com.learntelugu.ComposeApp")
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            implementation(projects.core.network)
            implementation(projects.core.database)
            implementation(projects.core.datastore)
            implementation(projects.core.designsystem)
            implementation(projects.core.ui)
            implementation(projects.core.account)
            implementation(projects.core.progress)
            // Feature modules: implementation(projects.features.home)
            implementation(projects.features.splash)
            implementation(projects.features.auth)
            implementation(projects.features.onboarding)
            implementation(projects.features.profile)
            implementation(projects.features.progress)

            implementation(libs.koin.core)
            implementation(libs.koin.core.coroutines)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Environment values. Pick a flavor with -Pbuildkonfig.flavor=prod (default: dev, see gradle.properties).
buildkonfig {
    packageName = "com.learntelugu.config"
    defaultConfigs {
        buildConfigField(STRING, "ENVIRONMENT", "dev")
        // Local backend (learn-telugu-backend). Phone or emulator: run `adb reverse tcp:8080 tcp:8080` first.
        buildConfigField(STRING, "BASE_URL", "http://localhost:8080/")
    }
    defaultConfigs("prod") {
        buildConfigField(STRING, "ENVIRONMENT", "prod")
        buildConfigField(STRING, "BASE_URL", "https://api.example.com/")
    }
}
