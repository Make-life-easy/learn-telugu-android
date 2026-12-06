plugins {
    alias(libs.plugins.learntelugu.kmp.library)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            api(projects.core.datastore)
            implementation(projects.core.network)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.datetime)
        }
    }
}
