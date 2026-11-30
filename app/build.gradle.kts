plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}

android {
    namespace = "ai.jadestar.pocket"
    compileSdk = 35

    defaultConfig {
        applicationId = "ai.jadestar.pocket"
        minSdk = 26
        targetSdk = 35
        versionCode = 4
        versionName = "0.3.1-p0.3.1"
    }
    buildFeatures { compose = true }
    packaging {
        jniLibs { useLegacyPackaging = true }  // extract to nativeLibraryDir so ec binary is exec-able
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildTypes {
        debug { isMinifyEnabled = false }
        release { isMinifyEnabled = true; proguardFiles("proguard-rules.pro") }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("com.arthenica:ffmpeg-kit-video:6.0-2")
}
