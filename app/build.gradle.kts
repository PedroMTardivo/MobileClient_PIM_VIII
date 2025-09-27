plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.pim_viii"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.pim_viii"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation(libs.exoplayer)
    implementation(libs.androidx.core.ktx) // Provides core Kotlin extensions, and transitively androidx.annotation
    // androidx.activity:activity-ktx (for ActivityResultLauncher) is often brought in by core-ktx or activity-compose
    // If you get errors for ActivityResultLauncher, you might need an explicit: implementation(libs.androidx.activity.ktx)
    // assuming 'androidx-activity-ktx = { group = "androidx.activity", name = "activity-ktx", version.ref = "activityKtxVersion" }' is in libs.versions.toml

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose) // Using this for Compose features
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3) // This is Material 3 for Compose

    implementation(libs.androidx.constraintlayout)

    // Add these for traditional Views:
    implementation(libs.androidx.swiperefreshlayout) // For SwipeRefreshLayout
    implementation(libs.material)       // For Material Components (FAB, AlertDialog styling)
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0") // Or the latest version
// Or the latest version
    // Dependencies for NetworkService (Retrofit, OkHttp)
    // Ensure these (or your actual aliases) are here if NetworkService needs them directly in this module
    implementation(libs.squareup.retrofit.core)
    implementation(libs.squareup.okhttp.core)
    // implementation(libs.squareup.retrofit.converter.gson) // If using Gson

    // Test dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}