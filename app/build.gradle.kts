import java.util.Properties
import java.io.FileInputStream
plugins {
    alias(libs.plugins.android.application)
}

android {
    buildFeatures {
        buildConfig = true
    }//BuildConfig generation can be disabled by default. but for a custombuildConfigField, it must explicitly be enable .

    val localProperties = Properties().apply {
        load(FileInputStream(rootProject.file("local.properties")))
    }

    namespace = "com.example.Tech_Tube"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    /* "Creating  a BuildConfig field named API_KEY for YOUTUBE api call
    and assign it the value stored in local.properties under API_KEY"*/

    defaultConfig {
        buildConfigField(
            "String",
            "API_KEY",
            "\"${localProperties["API_KEY"]}\""
        )
        /* "Creating  a BuildConfig field named GROQ_API_KEY for GROQ api call
    and assign it the value stored in local.properties under GROQ_API_KEY"*/

        defaultConfig {
            buildConfigField(
                "String",
                "GROQ_API_KEY",
                "\"${localProperties["GROQ_API_KEY"]}\""
            )

            applicationId = "com.example.Tech_Tube"
            minSdk = 24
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
}
dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.appcompat:appcompat:1.6.1")

        // Retrofit
        implementation("com.squareup.retrofit2:retrofit:2.9.0")
        implementation("com.squareup.retrofit2:converter-gson:2.9.0")

        // RecyclerView
        implementation("androidx.recyclerview:recyclerview:1.3.2")

        // Glide
        implementation("com.github.bumptech.glide:glide:4.16.0")
        annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

        // OkHttp
        implementation("com.squareup.okhttp3:okhttp:4.12.0")
 
}
