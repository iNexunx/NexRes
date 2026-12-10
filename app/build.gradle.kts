import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.nexun.nexres"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.nexun.nexres"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables { useSupportLibrary = true }
    }

    val storeFileProp = System.getenv("KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
        ?: (project.findProperty("KEYSTORE_PATH") as? String)?.takeIf { it.isNotBlank() }
    val storePasswordProp = System.getenv("KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: (project.findProperty("KEYSTORE_PASSWORD") as? String)?.takeIf { it.isNotBlank() }
    val keyAliasProp = System.getenv("KEY_ALIAS")?.takeIf { it.isNotBlank() }
        ?: (project.findProperty("KEY_ALIAS") as? String)?.takeIf { it.isNotBlank() }
    val keyPasswordProp = System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: (project.findProperty("KEY_PASSWORD") as? String)?.takeIf { it.isNotBlank() }

    signingConfigs {
        if (storeFileProp != null && storePasswordProp != null && keyAliasProp != null && keyPasswordProp != null) {
            create("release") {
                storeFile = rootProject.file(storeFileProp)
                storeType = "PKCS12"
                storePassword = storePasswordProp
                keyAlias = keyAliasProp
                keyPassword = keyPasswordProp
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    debugImplementation(libs.androidx.ui.tooling)
}
