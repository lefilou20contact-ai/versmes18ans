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

val admobTestPrefix = "ca-app-pub-3940256099942544"

val admobAppId = configuredId(
    "ADMOB_APP_ID", "ADMOB_APP_ID",
    "$admobTestPrefix~3347511713"
)
val admobBannerId = configuredId(
    "ADMOB_BANNER_ID", "ADMOB_BANNER_ID",
    "$admobTestPrefix/9214589741"
)
val admobRewardedId = configuredId(
    "ADMOB_REWARDED_ID", "ADMOB_REWARDED_ID",
    "$admobTestPrefix/5224354917"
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

// Build destiné au Play Store : on refuse les IDs de test AdMob et l'absence de clé de signature.
val isReleaseBuild = gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }
val keystoreFile = providers.environmentVariable("KEYSTORE_FILE").orNull?.trim()?.takeIf(String::isNotEmpty)

if (isReleaseBuild) {
    require(
        listOf(admobAppId, admobBannerId, admobRewardedId).none { it.startsWith(admobTestPrefix) }
    ) {
        "Build release refusé : des IDs AdMob de TEST sont utilisés. " +
            "Renseigne les variables GitHub ADMOB_APP_ID, ADMOB_BANNER_ID et ADMOB_REWARDED_ID avec tes vrais IDs."
    }
    require(keystoreFile != null) {
        "Build release refusé : clé de signature absente (secrets KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD)."
    }
}

android {
    namespace = "com.lefilou20studio.versmes18ans"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lefilou20studio.versmes18ans"
        minSdk = 24
        targetSdk = 36
        // Sur GitHub Actions, le numéro de build s'incrémente tout seul (Google Play exige un versionCode plus grand à chaque envoi).
        versionCode = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull() ?: 1
        versionName = "1.0.0"

        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_BANNER_ID", "\"$admobBannerId\"")
        buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewardedId\"")
    }

    signingConfigs {
        create("release") {
            if (keystoreFile != null) {
                storeFile = file(keystoreFile)
                storePassword = providers.environmentVariable("KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            // R8 : optimisation, réduction et obscurcissement du code (exigence Play DEX au 15 février 2027).
            // Le mapping de désobscurcissement est inclus automatiquement dans l'AAB (AGP >= 4.1).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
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
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
}
