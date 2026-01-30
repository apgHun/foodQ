plugins {
    // Android application plugin
    alias(libs.plugins.android.application)

    // Firebase Google Services plugin (REQUIRED for Firebase)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.foodq.app"

    // Compile SDK version
    compileSdk = 36

    defaultConfig {
        applicationId = "com.foodq.app"

        // Minimum Android version supported
        minSdk = 24

        // Target Android version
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

    // Java version compatibility
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // -------------------- ANDROID CORE --------------------
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)


    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // -------------------- FIREBASE (IMPORTANT) --------------------

    // Firebase Authentication (Login / Register)
    implementation(libs.firebase.auth)

    // Firebase Firestore (users, menus, orders)
    implementation(libs.firebase.firestore)

    // ❌ REMOVE Realtime Database (NOT USED in your project)
    // implementation("com.google.firebase:firebase-database")
    // implementation(libs.firebase.database)

    // -------------------- GOOGLE / AUTH --------------------
    // Optional: only needed if using Google Sign-In
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)

    // -------------------- UI MATERIAL --------------------
   // implementation("com.google.android.material:material:1.11.0")


    // -------------------- TESTING --------------------
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

}
