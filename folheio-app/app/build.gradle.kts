plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.exemplo.aplicativo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.exemplo.aplicativo"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // Endereço da API Folheio (Spring Boot).
        // Emulador: http://10.0.2.2:8080 | Celular: ./gradlew assembleDebug -PfolheioApiUrl=http://IP_DO_PC:8080
        val enderecoApi = providers.gradleProperty("folheioApiUrl").orElse("http://10.0.2.2:8080").get()
        buildConfigField("String", "API_URL", "\"${enderecoApi.trimEnd('/')}/\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
