plugins {
    alias(libs.plugins.learntelugu.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.network)
            implementation(projects.core.datastore)
            implementation(projects.core.account)
        }
    }
}
