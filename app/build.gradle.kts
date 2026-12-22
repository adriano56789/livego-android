plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.livego.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.livego.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 62
        versionName = "2.0.22"

        ndk {
            // arm64-v8a: celulares | x86_64: emuladores BlueStacks/Android Studio
            abiFilters += listOf("arm64-v8a", "x86_64")
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
    }

    signingConfigs {
        create("release") {
            // SECURITY: Keystore passwords MUST be provided via environment variables.
            // Never hardcode passwords in the build file as they can be extracted from the APK.
            val ksPath = System.getenv("LIVEGO_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                val ksFile = file(ksPath)
                if (ksFile.exists()) {
                    storeFile = ksFile
                    storePassword = System.getenv("LIVEGO_KEYSTORE_PASSWORD")
                        ?: throw GradleException("LIVEGO_KEYSTORE_PASSWORD environment variable must be set for release builds")
                    keyAlias = System.getenv("LIVEGO_KEY_ALIAS") ?: "livego-release"
                    keyPassword = System.getenv("LIVEGO_KEY_PASSWORD")
                        ?: throw GradleException("LIVEGO_KEY_PASSWORD environment variable must be set for release builds")
                }
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val ksPath = System.getenv("LIVEGO_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                val ksFile = file(ksPath)
                if (ksFile.exists()) {
                    signingConfig = signingConfigs.getByName("release")
                }
            }
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    lint {
        // lintVital do AGP 8.5.2 crasha com "25.0.3" neste ambiente — desativa
        // só o lint de release (debug continua checando).
        checkReleaseBuilds = false
        abortOnError = false
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            // Assets do SDK Tencent Effect (beleza paga) — não usados; painel
            // de beleza próprio virá no futuro. Corta ~90MB do APK.
            excludes += listOf(
                "assets/MotionRes/**",
                "assets/Light3DPlugin/**",
                "assets/LightSegmentPlugin/**",
                "assets/LightCore/**",
                "assets/LightHandPlugin/**",
                "assets/LightBodyPlugin/**",
            )
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
    implementation("androidx.activity:activity-compose:1.10.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.4")

    // Rede
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("io.socket:socket.io-client:2.1.0")

    // Imagens
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Animações gratuitas de presentes (Lottie)
    implementation("com.airbnb.android:lottie-compose:6.4.0")

    // Molduras de avatar SVG (mesmos arquivos do front-end web)
    implementation("com.caverock:androidsvg:1.4")

    // Vídeo (player nativo p/ fotos/vídeos do perfil, PiP, floating player)
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("androidx.media3:media3-datasource-okhttp:1.5.1")

    // WebRTC (playback WHEP / publish WHIP do SRS)
    implementation("io.github.webrtc-sdk:android:150.7871.01")

    // HaishinKit (publish WHIP via StreamSession — só haishinkit + rtc)
    implementation("com.github.HaishinKit.HaishinKit~kt:haishinkit:0.21.2")
    implementation("com.github.HaishinKit.HaishinKit~kt:rtc:0.21.2")
    implementation("com.github.HaishinKit.HaishinKit~kt:rnnoise:0.21.2")

    // Criptografia de dados do dispositivo (M9)
    implementation("androidx.security:security-crypto:1.1.0-beta01")

    implementation("com.google.code.gson:gson:2.13.1")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.github.bumptech.glide:gifdecoder:4.16.0")
    implementation("com.github.bumptech.glide:disklrucache:4.16.0")

    // Views legadas usadas pelo painel de beleza / câmera GL
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.camera:camera-core:1.4.1")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")

    // SDKs locais (XMagic/efeitos) — AARs copiados para app/libs
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar", "*.jar"))))

    // Visão computacional (services/documentScanner, faceApi, ageVerification)
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mediapipe:tasks-vision:0.10.14")

    // Push notifications (services/webPushService — equivalente ao Web Push)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-messaging")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
