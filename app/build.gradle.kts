plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Une valeur vide (variable GitHub non définie) est ignorée -> on retombe sur l'ID de test.
fun configuredId(propertyName: String, envName: String, fallback: String): String =
    listOf(
        providers.gradleProperty(propertyName).orNull,
        providers.environmentVariable(envName).orNull
    ).firstNotNullOfOrNull { it?.trim()?.takeIf(String::isNotEmpty) } ?: fallback

val admobAppId = configuredId(
    "ADMOB_APP_ID", "ADMOB_APP_ID",
    "ca-app-pub-3940256099942544~3347511713"
)
val admobBannerId = configuredId(
    "ADMOB_BANNER_ID", "ADMOB_BANNER_ID",
    "ca-app-pub-3940256099942544/9214589741"
)
val admobRewardedId = configuredId(
    "ADMOB_REWARDED_ID", "ADMOB_REWARDED_ID",
    "ca-app-pub-3940256099942544/5224354917"
)

require("~" in admobAppId && "/" !in admobAppId) {
    "ADMOB_APP_ID invalide : il doit contenir '~' (ex. ca-app-pub-XXXX~YYYY), reçu : $admobAppId"
}
require("/" in admobBannerId && "~" !in admobBannerId) {
    "ADMOB_BANNER_ID invalide : il doit contenir '/' (ex. ca-app-pub-XXXX/YYYY), reçu : $admobBannerId"
}
require("/" in admobRewardedId && "~" !in admobRewardedId) {
    "ADMOB_REWARDED_ID invalide : il doit contenir '/' (ex. ca-app-pub-XXXX/YYYY), reçu : $admobRewardedId"
}

android {
    namespace = "com.lefilou20studio.versmes18ans"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.lefilou20studio.versmes18ans"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_BANNER_ID", "\"$admobBannerId\"")
        buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewardedId\"")
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("com.google.android.gms:play-services-ads:24.6.0")
}
