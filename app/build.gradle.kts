import java.util.Properties

plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

android {
    namespace = "com.DevIndraMaya.myapplication"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.imcvision.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 7
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Existing Keys
        buildConfigField("String", "GROQ_KEY_1", "\"${localProperties.getProperty("GROQ_KEY_1")}\"")
        buildConfigField("String", "GROQ_KEY_2", "\"${localProperties.getProperty("GROQ_KEY_2")}\"")

        // New Keys for RapidAPI and Adzuna
        buildConfigField("String", "RAPID_API_KEY", "\"${localProperties.getProperty("RAPID_API_KEY")}\"")
        buildConfigField("String", "ADZUNA_APP_ID", "\"${localProperties.getProperty("ADZUNA_APP_ID")}\"")
        buildConfigField("String", "ADZUNA_APP_KEY", "\"${localProperties.getProperty("ADZUNA_APP_KEY")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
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

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.okhttp3:okhttp:5.3.2")
    implementation("com.google.android.material:material:1.12.0")
    implementation(platform("com.google.firebase:firebase-bom:34.8.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.android.material:material:1.11.0")
    
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
