plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.gold555a.aitest"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gold555a.aitest"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Pass only explicitly supplied Gradle properties through to `am instrument`.
        val supportedRunnerArguments = listOf(
            "class", "notClass", "package", "size", "annotation", "notAnnotation",
            "debug", "log", "coverage", "coverageFile", "clearPackageData",
            "numShards", "shardIndex", "listener", "animationsScale",
            "screenOrientation", "timeout"
        )
        supportedRunnerArguments.forEach { argument ->
            providers.gradleProperty("android.testInstrumentationRunnerArguments.$argument")
                .orNull
                ?.let { testInstrumentationRunnerArguments[argument] = it }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        debug {
            val proxyUrl = providers.gradleProperty("AI_PROXY_URL").orElse("").get()
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
            buildConfigField("String", "AI_PROXY_URL", "\"$proxyUrl\"")
        }
        release {
            isMinifyEnabled = false
            buildConfigField("String", "AI_PROXY_URL", "\"\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

kotlin { jvmToolchain(17) }

val composeBom = "androidx.compose:compose-bom:2024.12.01"

dependencies {
    implementation(platform(composeBom))
    androidTestImplementation(platform(composeBom))

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:rules:1.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
