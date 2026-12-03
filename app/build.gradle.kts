plugins {
    id("com.android.application")
    id("com.google.devtools.ksp")
}

android {
    namespace = "pl.edu.agh.todos"
    compileSdk = 37

    defaultConfig {
        applicationId = "pl.edu.agh.todos"
        minSdk = 24
        targetSdk = 37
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

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Podstawy AndroidX, XML i Fragmenty (Wykład 3 + Demo_3)
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.fragment:fragment-ktx:1.9.1")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    // ViewModel, Lifecycle (repeatOnLifecycle) i Korutyny (Wykład 3)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    // Sieć: Retrofit + Gson + OkHttp Logging Interceptor (Skrypt 1 + Demo_2)
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Lokalna baza Room z KSP (Skrypt 2)
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    // Praca w tle: WorkManager (Skrypt 3)
    implementation("androidx.work:work-runtime:2.12.0")

    // Lokalne testy jednostkowe na JVM (Wykład 3, slajd 51)
    testImplementation("junit:junit:4.13.2")
}
