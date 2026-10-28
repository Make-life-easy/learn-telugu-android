plugins {
    `kotlin-dsl`
}

group = "com.learntelugu.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "learntelugu.kmp.library"
            implementationClass = "com.learntelugu.buildlogic.KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = "learntelugu.kmp.compose"
            implementationClass = "com.learntelugu.buildlogic.KmpComposeConventionPlugin"
        }
        register("kmpFeature") {
            id = "learntelugu.kmp.feature"
            implementationClass = "com.learntelugu.buildlogic.KmpFeatureConventionPlugin"
        }
    }
}
