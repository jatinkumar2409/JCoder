plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    kotlin("plugin.serialization") version "2.2.21"
}
val googleClientId: String = project.findProperty("GOOGLE_CLIENT_ID") as? String ?: ""
android {
    namespace = "com.example.jcoder"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.jcoder"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$googleClientId\"")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.messaging)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.compose.viewmodel)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(project(":auth:auth_domain"))
    implementation(project(":auth:auth_data"))
    implementation(project(":auth:auth_ui"))
    implementation(project(":feed:feed_domain"))
    implementation(project(":feed:feed_data"))
    implementation(project(":feed:feed_ui"))
    implementation(project(":account:account_domain"))
    implementation(project(":account:account_data"))
    implementation(project(":account:account_ui"))
    implementation(project(":core:composables"))
    implementation(project(":core:network"))
    implementation(project(":core:utils"))
    implementation(project(":post:post_ui"))
    implementation(project(":search:search_domain"))
    implementation(project(":search:search_data"))
    implementation(project(":search:search_ui"))
    implementation(project(":saved:saved_domain"))
    implementation(project(":saved:saved_data"))
    implementation(project(":saved:saved_ui"))
    implementation(project(":singlePost:singlePost_ui"))
    implementation(project(":singlePost:singlePost_domain"))
    implementation(project(":singlePost:singlePost_data"))
    implementation(project(":settings:settings_ui"))
    implementation(project(":updates:updates_ui"))
    implementation(project(":updates:updates_data"))
    implementation(project(":updates:updates_domain"))
    implementation(project(":reports:reports_ui"))
    implementation(project(":reports:reports_data"))
    implementation(project(":reports:reports_domain"))
    implementation("com.google.android.gms:play-services-identity:17.0.1")
}