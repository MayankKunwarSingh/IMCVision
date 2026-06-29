import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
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
        versionCode = 11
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
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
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

    // Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    
    // PDF Handling
    implementation(libs.pdfbox)

    // Markdown Parser
    implementation(libs.markwon)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
