plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.loja_de_jogos_digitais"
    compileSdk = 35 // Alterado de 37 para 35

    defaultConfig {
        applicationId = "com.example.loja_de_jogos_digitais"
        minSdk = 21
        targetSdk = 35 // Alterado de 37 para 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.cardview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
