plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.valstudio.tv"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.valstudio.tv"
        minSdk = 23
        targetSdk = 35
        versionCode = 26
        versionName = "1.0.25"
    }

    // Release signing comes from environment variables (CI) or gradle.properties (local).
    // Without them the release build is left unsigned instead of failing.
    val keystorePath = System.getenv("VALSTUDIO_KEYSTORE_PATH") ?: providers.gradleProperty("VALSTUDIO_KEYSTORE_PATH").orNull
    signingConfigs {
        if (keystorePath != null && file(keystorePath).exists()) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("VALSTUDIO_KEYSTORE_PASSWORD") ?: providers.gradleProperty("VALSTUDIO_KEYSTORE_PASSWORD").orNull
                keyAlias = System.getenv("VALSTUDIO_KEY_ALIAS") ?: providers.gradleProperty("VALSTUDIO_KEY_ALIAS").orNull
                keyPassword = System.getenv("VALSTUDIO_KEY_PASSWORD") ?: providers.gradleProperty("VALSTUDIO_KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("release")?.let { signingConfig = it }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
}
