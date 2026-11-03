plugins {
    alias(libs.plugins.learntelugu.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            api(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.coil.svg)
            api(libs.paging.compose)
        }
        androidMain.dependencies {
            implementation(libs.coil.gif)
        }
    }
}

compose.resources {
    packageOfResClass = "com.learntelugu.core.designsystem.resources"
}
