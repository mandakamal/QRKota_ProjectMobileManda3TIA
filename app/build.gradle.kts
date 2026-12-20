plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}
val qrkotaFirebaseHost = providers.gradleProperty("qrkotaFirebaseHost").orNull.orEmpty()
require(qrkotaFirebaseHost in setOf("", "10.0.2.2", "127.0.0.1")) {
    "qrkotaFirebaseHost hanya menerima 10.0.2.2 (emulator) atau 127.0.0.1 (USB adb reverse)."
}

android {
    namespace = "com.qrkota.pekanbaru"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.qrkota.pekanbaru"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        minSdk = 23
        targetSdk = 34
        buildConfigField("boolean", "FIREBASE_LOCAL", (!file("google-services.json").exists()).toString())
        buildConfigField("String", "FIREBASE_EMULATOR_HOST", "\"$qrkotaFirebaseHost\"")
        versionCode = 3
        versionName = "1.2"
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("com.google.android.material:material:1.12.0")

    // Materi pertemuan 6: splash screen dan coroutine
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    // Materi pertemuan 7: menampilkan foto pada Custom Adapter
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // Materi pertemuan 9: GridLayout, ViewPager2, DotsIndicator
    implementation("androidx.gridlayout:gridlayout:1.0.0")

    // Materi Pertemuan 10
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("com.tbuonomo:dotsindicator:5.1.0")
    //Pertemuan 11
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")


    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0") { isTransitive = false }
    implementation("com.google.zxing:core:3.3.3")
    implementation("com.google.firebase:firebase-auth:23.1.0")
    implementation("com.google.firebase:firebase-database:21.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")
    testImplementation("junit:junit:4.13.2")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}
