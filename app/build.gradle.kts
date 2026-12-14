plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.hospitalpatient"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.hospitalpatient"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }

    val persistentDebugKeystore = file("signing/hospital-patient.jks")
    if (persistentDebugKeystore.exists()) {
        signingConfigs {
            create("persistentDebug") {
                storeFile = persistentDebugKeystore
                storePassword = System.getenv("HOSPITAL_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("HOSPITAL_KEY_ALIAS")
                keyPassword = System.getenv("HOSPITAL_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            if (persistentDebugKeystore.exists()) {
                signingConfig = signingConfigs.getByName("persistentDebug")
            }
            manifestPlaceholders["usesCleartextTraffic"] = "true"
        }
        release {
            manifestPlaceholders["usesCleartextTraffic"] = "false"
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
