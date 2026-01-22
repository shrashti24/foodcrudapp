plugins {
    id("com.android.application")
    id("com.google.gms.google-services") // must for Firebase
}

repositories {
    google()
    mavenCentral()
}

android {
    namespace = "com.example.foodcrudapp"
    compileSdk = 36  // ✅ FIXED

    defaultConfig {
        applicationId = "com.example.foodcrudapp"
        minSdk = 26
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
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation ("com.google.android.material:material:1.11.0")

    // Firebase BoM (keeps all Firebase libs compatible)
    implementation(platform("com.google.firebase:firebase-bom:32.2.0"))

// Realtime Database KTX (version handled by BOM)
    implementation("com.google.firebase:firebase-database-ktx")


    implementation("androidx.recyclerview:recyclerview:1.3.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

apply(plugin = "com.google.gms.google-services")
