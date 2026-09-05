<!-- app/build.gradle.kts
Il faut notamment avoir la dépendance AdMob. -->

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {

    namespace = "com.lefilou20studio.versmes18ans"

    compileSdk = 35

    defaultConfig {

        applicationId =
            "com.lefilou20studio.versmes18ans"

        minSdk = 23

        targetSdk = 35

        versionCode = 1

        versionName = "1.0"
    }
}

dependencies {

    implementation("androidx.activity:activity-ktx:1.10.1")

    implementation(
        "com.google.android.gms:play-services-ads:24.6.0"
    )
}