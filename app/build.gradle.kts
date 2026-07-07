plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "zeev.fraiman.bookgeograph"
    compileSdk = 36

    defaultConfig {
        applicationId = "zeev.fraiman.bookgeograph"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        buildConfig = true  // Correct syntax for enabling BuildConfig
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.core.splashscreen)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation(libs.osmdroid.android)
// For maps
    implementation(libs.gson)
// JSON
    implementation(libs.okhttp)
// HTTP (HttpURLConnection is better)
// SQLite is built-in, no extra dependency needed
}