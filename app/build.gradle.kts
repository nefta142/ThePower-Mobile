plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace = "com.thepower.app"
 compileSdk = 35
 defaultConfig { applicationId = "com.thepower.app"; minSdk = 26; targetSdk = 34; versionCode = 1; versionName = "1.0" }
 buildFeatures { compose = true; viewBinding = true; buildConfig = true }
 buildTypes { debug { buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"") }; release { buildConfigField("String", "BASE_URL", "\"https://example.invalid/\"") } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("androidx.appcompat:appcompat:1.7.0")
 implementation("androidx.activity:activity-compose:1.9.3")
 implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
 implementation("androidx.recyclerview:recyclerview:1.3.2")
 implementation("com.google.android.material:material:1.12.0")
 implementation(platform("androidx.compose:compose-bom:2024.10.01"))
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.ui:ui")
 implementation("com.squareup.retrofit2:retrofit:2.11.0")
 implementation("com.squareup.retrofit2:converter-gson:2.11.0")
 implementation("com.squareup.okhttp3:okhttp:4.12.0")
 implementation("io.coil-kt:coil:2.7.0")
}
