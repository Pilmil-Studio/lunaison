import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Écrans et navigation, partagés entre Android et iOS (Compose Multiplatform).
// Les parties qui dépendent du système (appareil photo, PDF, rappels) restent dans androidMain.
// Bibliothèque à part pour que les captures d'écran puissent afficher les écrans sans téléphone.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

android {
    namespace = "fr.lunaison.ui"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    androidTarget { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "LunaisonUi"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:designsystem"))
            api(project(":core:data"))
            implementation(libs.jb.navigation.compose)
            implementation(libs.jb.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation("fr.pilmil.core:core-platform:0.1.0")
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.work.runtime)
            // Contrat de demande de permission de lecture Health Connect (import à la demande).
            implementation(libs.androidx.health.connect)
            // Health Connect tire l'artefact vide de ListenableFuture : guava rend la classe à CameraX.
            implementation("com.google.guava:guava:33.4.0-android")
            implementation(libs.androidx.camera.core)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
            implementation(libs.zxing.core)
        }
        iosTest.dependencies {
            implementation(kotlin("test"))
            implementation("fr.pilmil.core:core-platform:0.1.0")
        }
        androidUnitTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
