plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.zepinto.passthephone"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zepinto.passthephone"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "1.2.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // signed with the debug key: an APK to share among friends, not for a store
            signingConfig = signingConfigs.getByName("debug")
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
    }
}

dependencies {
    implementation(project(":games:mrwhite"))
    implementation(project(":games:mimica"))
    implementation(project(":games:between"))
    implementation(project(":games:mutiny"))
    implementation(project(":games:kraken"))
    implementation(project(":games:trauteia"))
    implementation(project(":games:mafia"))
    implementation(project(":games:quizada"))
    implementation(project(":games:aponta"))
    implementation(project(":games:peta"))
    implementation(project(":games:testa"))
    implementation(project(":games:sussurra"))

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
}
