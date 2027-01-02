import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val versionProps = Properties().apply {
    rootProject.file("version.properties").inputStream().use { load(it) }
}

android {
    namespace = "fr.lunaison"
    compileSdk = 36

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    defaultConfig {
        applicationId = "fr.lunaison"
        minSdk = 26
        targetSdk = 36
        // En publication, la CI fournit le numéro et le nom de version.
        versionCode = System.getenv("LUNAISON_VERSION_CODE")?.toIntOrNull()
            ?: versionProps.getProperty("versionCode").toInt()
        versionName = System.getenv("LUNAISON_VERSION_NAME")?.removePrefix("v")
            ?: versionProps.getProperty("versionName")
        // Sauvegarde Android activée dans le manifeste : sans elle, ni le transfert direct vers un
        // nouveau téléphone ni le réglage « copie dans le compte Google » ne fonctionnent. C'est
        // l'agent de sauvegarde qui applique le choix de la personne (copie Google désactivée par
        // défaut, jamais sans chiffrement de bout en bout).
        manifestPlaceholders["allowAutoBackup"] =
            providers.gradleProperty("pilmil.allowAutoBackup").getOrElse("true")
    }

    // La clé de signature n'est jamais dans le dépôt : elle vient des secrets de la CI.
    val keystorePath = System.getenv("LUNAISON_KEYSTORE_PATH")
    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("LUNAISON_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("LUNAISON_KEY_ALIAS")
                keyPassword = System.getenv("LUNAISON_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (keystorePath != null) signingConfig = signingConfigs.getByName("release")
            // Le moteur de chiffrement SQLCipher pèse 4 à 7 Mo par architecture. On garde ARM (téléphones) et x86_64
            // (émulateurs et appareils de revue Google Play ; l'AAB découpe par ABI pour les utilisatrices).
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64") }
        }
    }

    // Bibliothèques natives non compressées et alignées sur 16 Ko : c'est le réglage attendu pour les AAB envoyés à
    // Google Play (appareils à pages mémoire de 16 Ko). Pour un APK autonome plus léger à télécharger (l'APK de la
    // version 1.9.0 passait de 3 à 27 Mo sans compression), activer ponctuellement -Ppilmil.legacyJniPackaging=true.
    packaging {
        jniLibs {
            useLegacyPackaging = providers.gradleProperty("pilmil.legacyJniPackaging").getOrElse("false").toBoolean()
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":ui"))
    implementation("fr.pilmil.core:core-platform:0.1.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.fragment)
    testImplementation(libs.junit)
}
