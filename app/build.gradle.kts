plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.amanda.notebook"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.amanda.notebook"
        minSdk = 26
        targetSdk = 34
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "0.1.$versionCode-" + (System.getenv("GITHUB_SHA")?.take(7) ?: "local")
    }
    val ks = System.getenv("KEYSTORE_FILE")
    if (ks != null) signingConfigs.getByName("debug") {
        storeFile = file(ks); storePassword = System.getenv("KEYSTORE_PASSWORD")
        keyAlias = "amanda"; keyPassword = System.getenv("KEYSTORE_PASSWORD")
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { testImplementation("junit:junit:4.13.2") }
