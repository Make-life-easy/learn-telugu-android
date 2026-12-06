plugins {
    alias(libs.plugins.learntelugu.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.account)
            implementation(projects.core.progress)
        }
    }
}
