val secrets: String? = System.getenv("GOOGLE_SERVICES_JSON")
val generatedNativeBuildTools = layout.buildDirectory.dir("generated/sketchwareNativeBuildTools/jniLibs")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.hilt)
}

fun gitOutput(vararg args: String): String {
    return try {
        providers.exec {
            commandLine("git", *args)
            isIgnoreExitValue = true
        }.standardOutput.asText.get().trim().ifBlank { "unknown" }
    } catch (_: Exception) {
        "unknown"
    }
}

android {
    compileSdk = 36
    namespace = "pro.sketchware"

    defaultConfig {
        applicationId = "pro.sketchware"
        targetSdk = 36
        minSdk = 26
        versionCode = 150
        versionName = "v7.0.0"

        buildConfigField("String", "GIT_HASH", "\"${gitOutput("rev-parse", "HEAD")}\"")
        buildConfigField("String", "SKETCHUB_API_KEY", "\"${System.getenv("SKETCHUB_API_KEY")}\"")
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("../testkey.keystore")
            storePassword = "testkey"
            keyAlias = "testkey"
            keyPassword = "testkey"
        }

        val releaseKeystorePath = System.getenv("RELEASE_KEYSTORE_PATH")
        val releaseKeystorePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
        val releaseKeyAlias = System.getenv("RELEASE_KEY_ALIAS")
        val releaseKeyPassword = System.getenv("RELEASE_KEY_PASSWORD")

        if (!releaseKeystorePath.isNullOrBlank() &&
            !releaseKeystorePassword.isNullOrBlank() &&
            !releaseKeyAlias.isNullOrBlank() &&
            !releaseKeyPassword.isNullOrBlank()
        ) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("release")?.let {
                signingConfig = it
            }
            firebaseCrashlytics {
                mappingFileUploadEnabled = !secrets.isNullOrBlank()
            }
        }
    }

    packaging {
        jniLibs {
            // Sketchware executes bundled build tools such as libaapt2.so from
            // applicationInfo.nativeLibraryDir while compiling user projects.
            useLegacyPackaging = true
        }

        resources {
            excludes += setOf("license/*", "META-INF/DEPENDENCIES")
            pickFirsts += "api_database/*"
        }
    }

    sourceSets {
        getByName("main") {
            jniLibs.srcDir(generatedNativeBuildTools)
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    androidResources {
        additionalParameters += listOf("--stable-ids", "$rootDir/public-stable-ids.txt")
    }

    buildFeatures {
        viewBinding = true
        compose = true
        buildConfig = true
    }
}

configurations.named("implementation") {
    exclude(group = "javax.inject", module = "javax.inject")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-scripting-compiler-embeddable")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-scripting-common")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-scripting-jvm")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-script-runtime")
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))

    implementation(libs.bundles.ui)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.bundles.architecture)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.hilt.compiler)
    ksp(libs.androidx.room.compiler)

    implementation(libs.bundles.image)

    implementation(platform(libs.sora.editor))
    implementation(libs.bundles.editor.and.lang)

    implementation(libs.bundles.coil)

    implementation(libs.protobuf.java)
    implementation(libs.sdklib) {
        exclude(group = "com.intellij", module = "annotations")
        exclude(group = "net.sf.kxml", module = "kxml2")
    }

    implementation(libs.bundles.shrinker)
    implementation(libs.zipalign.java)

    implementation(libs.gson)
    implementation(libs.scpkix.jdk15on)

    implementation(libs.markwon)

    implementation(libs.bundles.networking)

    implementation(libs.ecj)
    implementation(libs.stax.api)

    implementation(libs.nb.javac.android)
    implementation(libs.woodstox.core)
    compileOnly(libs.kotlin.compiler)

    implementation(libs.dependencyresolver)
    implementation(libs.filepicker)

    implementation(libs.libsu)
    implementation(libs.insetter)

    implementation(libs.javaparser.symbol.solver) {
        exclude(group = "com.google.guava", module = "guava")
    }

    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)

    coreLibraryDesugaring(libs.desugar.jdk.libs.nio)

    testImplementation(libs.junit)
}

tasks.register("createMockGoogleServices") {
    doLast {
        val googleServicesContent = if (!secrets.isNullOrBlank()) {
            secrets
        } else {
            """
                {
                  "project_info": {
                    "project_number": "123456789000",
                    "firebase_url": "https://mock-project-default-rtdb.firebaseio.com",
                    "project_id": "mock-project",
                    "storage_bucket": "mock-project.appspot.com"
                  },
                  "client": [
                    {
                      "client_info": {
                        "mobilesdk_app_id": "1:123456789000:android:mockappid123456",
                        "android_client_info": {
                          "package_name": "${android.defaultConfig.applicationId}"
                        }
                      },
                      "oauth_client": [],
                      "api_key": [
                        {
                          "current_key": "mock_AIzaSyBQJCUXVKUjD38-u5pWkqMtesIfFvxAcvs"
                        }
                      ],
                      "services": {
                        "appinvite_service": {
                          "other_platform_oauth_client": []
                        }
                      }
                    }
                  ],
                  "configuration_version": "1"
                }
            """.trimIndent()
        }

        listOf("debug", "release").forEach { variant ->
            val googleServicesFile = file("src/$variant/google-services.json")
            if (!googleServicesFile.exists() || !secrets.isNullOrBlank()) {
                googleServicesFile.parentFile.mkdirs()
                googleServicesFile.writeText(googleServicesContent)
            }
        }
    }
}

tasks.register<Sync>("prepareNativeBuildTools") {
    from("src/main/assets/aapt/aapt2-arm64-v8a") {
        into("arm64-v8a")
        rename { "libaapt2.so" }
    }
    from("src/main/assets/aapt/aapt2-armeabi-v7a") {
        into("armeabi-v7a")
        rename { "libaapt2.so" }
    }
    from("src/main/assets/aapt/aapt2-x86") {
        into("x86")
        rename { "libaapt2.so" }
    }
    from("src/main/assets/aapt/aapt2-x86_64") {
        into("x86_64")
        rename { "libaapt2.so" }
    }
    into(generatedNativeBuildTools)
}

tasks.named("preBuild") {
    dependsOn("createMockGoogleServices")
    dependsOn("prepareNativeBuildTools")
}

tasks.matching { it.name == "uploadCrashlyticsMappingFileRelease" }.configureEach {
    enabled = !secrets.isNullOrBlank()
}
