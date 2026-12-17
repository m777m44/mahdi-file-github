plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.mahdi.uploader"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.mahdi.uploader"
        minSdk = 26
        targetSdk = 34
        versionCode = 31
        versionName = "5.0.0"

        // 3.1.0: ضغط الحجم — حصر الموارد على العربية فقط (يقصّ ~70 لغة من المكتبات)
        resourceConfigurations.addAll(listOf("ar"))
    }

    // 3.1.0: ضغط الحجم — لا بيانات تبعيات Google Play داخل APK
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources.excludes.addAll(
            listOf(
                "META-INF/*.version",       // بيانات إصدارات المكتبات
                "DebugProbesKt.bin",        // أدوات تصحيح coroutines
                "kotlin-tooling-metadata.json",
                "META-INF/com/android/build/gradle/*",
            )
        )
    }

    // Release signing material must be supplied outside the repository.
    val signingFile = System.getenv("UPLOADER_KEYSTORE")
    val signingPassword = System.getenv("UPLOADER_KEYSTORE_PASSWORD")
    val signingAlias = System.getenv("UPLOADER_KEY_ALIAS")
    val signingKeyPassword = System.getenv("UPLOADER_KEY_PASSWORD")
    val releaseSigningAvailable = listOf(signingFile, signingPassword, signingAlias, signingKeyPassword)
        .all { !it.isNullOrBlank() }
    signingConfigs {
        if (releaseSigningAvailable) create("uploader") {
            storeFile = file(signingFile!!)
            storePassword = signingPassword
            keyAlias = signingAlias
            keyPassword = signingKeyPassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (releaseSigningAvailable) signingConfigs.getByName("uploader") else null
        }
        debug {
            // Android's standard debug key; never publish this as a release.
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    // 5.0.0: القفل البيومتري (بصمة/وجه)
    implementation("androidx.biometric:biometric:1.1.0")
    // 5.0.0: اختبارات وحدة JVM
    testImplementation("junit:junit:4.13.2")
}
