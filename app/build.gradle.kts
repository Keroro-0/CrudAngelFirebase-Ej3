plugins {
    id("com.google.gms.google-services")
    alias(libs.plugins.android.application)

}

android {
    namespace = "com.example.crudangelfirebase"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.crudangelfirebase"
        minSdk = 35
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
    // Dependencias base que ya tenías
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // --- FIREBASE Y GOOGLE (Corregido para Kotlin DSL) ---

    // Importa el BoM (usa la versión más reciente que tenías, la 34.9.0)
    implementation(platform("com.google.firebase:firebase-bom:34.9.0"))

    // Al usar el BoM, no necesitas poner la versión en las otras librerías de Firebase
    implementation("com.google.firebase:firebase-auth")

    // Google Sign-In (esta sí lleva su propia versión)
    implementation("com.google.android.gms:play-services-auth:21.0.0")

    // Realtime Database
    implementation("com.google.firebase:firebase-database")

    // Glide para fotos
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // RecyclerView (ya suele venir en las dependencias base, pero asegúrate)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    implementation("com.github.bumptech.glide:glide:4.16.0")

    // --- ROOM (Java) ---
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
}