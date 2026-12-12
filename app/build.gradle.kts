import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Android app shell. The screens, view models, Firebase and Room code live in the
// shared :composeApp module; this module only holds MainActivity (with the
// Android-specific Google Sign-In), the manifest, launcher icons and google-services.json.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.roy.ngong"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.roy.ngong"
        minSdk = 24
        targetSdk = 35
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // All shared screens and logic
    implementation(project(":composeApp"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)

    // Firebase: Auth and Firestore come through :composeApp (GitLive SDK).
    // Analytics only needs to be on the Android side.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Google Sign-In (Android-only flow, see MainActivity)
    implementation(libs.play.services.auth)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
