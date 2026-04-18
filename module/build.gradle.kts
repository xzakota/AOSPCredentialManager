plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.zygisk.java)
}

android {
    namespace = "com.xzakota.credentialmanager"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.xzakota.credentialmanager"
        minSdk = 35
        targetSdk = 36
        versionName = "V36.D26041800"
        versionCode = 26041800
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

zygisk {
    packages("com.android.settings")

    id = "com.android.credentialmanager"
    name = "AOSPCredentialManager"
    author = "xzakota"
    description = ""
    entrypoint = "Main"
    archiveName = name
    updateJson = "https://github.com/xzakota/AOSPCredentialManager/update/update.json"
}

dependencies {
    compileOnly(libs.r8.annotations)

    implementation(libs.androidvmtools){
        exclude("io.github.vova7878", "R8Annotations")

        artifact {
            type = "aar"
            classifier = "release"
        }
    }
}
