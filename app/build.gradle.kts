import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.net.URL


plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.abidarteam"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.abidarteam.pregnancy"
    minSdk = 24
    targetSdk = 36
    versionCode = 30
    versionName = "3.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      val keystoreFile = file(keystorePath)
      if (keystoreFile.exists() && keystoreFile.length() > 100) {
        storeFile = keystoreFile
        val envStorePassword = System.getenv("STORE_PASSWORD")
        storePassword = if (envStorePassword.isNullOrBlank()) "123456" else envStorePassword
        val envKeyAlias = System.getenv("KEY_ALIAS")
        keyAlias = if (envKeyAlias.isNullOrBlank()) "upload" else envKeyAlias
        val envKeyPassword = System.getenv("KEY_PASSWORD")
        keyPassword = if (envKeyPassword.isNullOrBlank()) "123456" else envKeyPassword
      } else {
        // Debug fallback
        storeFile = file("${rootDir}/debug.keystore")
        storePassword = "android"
        keyAlias = "androiddebugkey"
        keyPassword = "android"
      }
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = true
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      val keystoreFile = file(keystorePath)
      if (keystoreFile.exists() && keystoreFile.length() > 100) {
        signingConfig = signingConfigs.getByName("release")
      } else {
        val customDebugKeystore = file("${rootDir}/debug.keystore")
        if (customDebugKeystore.exists()) {
          signingConfig = signingConfigs.getByName("debugConfig")
        } else {
          signingConfig = signingConfigs.getByName("debug")
        }
      }
    }
    debug {
      val customDebugKeystore = file("${rootDir}/debug.keystore")
      if (customDebugKeystore.exists()) {
        signingConfig = signingConfigs.getByName("debugConfig")
      } else {
        signingConfig = signingConfigs.getByName("debug")
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  lint {
    checkReleaseBuilds = false
    abortOnError = false
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
}

googleServices {
  missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}


// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.camera.camera2)
  implementation(libs.androidx.camera.core)
  implementation(libs.androidx.camera.lifecycle)
  implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.exifinterface)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.work.runtime.ktx)
  // implementation(libs.persian.date.picker)
  implementation(libs.joda.time)
  implementation(libs.coil.compose)
  implementation(libs.bazaar.updater)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}

tasks.register("generateReleaseKeystore") {
    group = "publishing"
    description = "Generates a release keystore file 'my-upload-key.jks' in the project root."
    doLast {
        val keystoreFile = file("${rootDir}/my-upload-key.jks")
        if (keystoreFile.exists()) {
            println("Keystore already exists at: ${keystoreFile.absolutePath}")
            return@doLast
        }
        
        val javaHome = System.getProperty("java.home")
        val isWindows = System.getProperty("os.name").lowercase().contains("win")
        val keytoolExt = if (isWindows) ".exe" else ""
        val keytoolPath = file("$javaHome/bin/keytool$keytoolExt")
        
        if (!keytoolPath.exists()) {
            error("Could not find keytool at: ${keytoolPath.absolutePath}. Please ensure JDK is installed.")
        }
        
        println("Generating keystore using: ${keytoolPath.absolutePath}")
        
        val processBuilder = ProcessBuilder(
            keytoolPath.absolutePath,
            "-genkey", "-v",
            "-keystore", keystoreFile.absolutePath,
            "-keyalg", "RSA",
            "-keysize", "2048",
            "-validity", "10000",
            "-alias", "upload",
            "-storepass", "123456",
            "-keypass", "123456",
            "-dname", "CN=PregnancyApp, OU=Development, O=AISTUDIO, L=Tehran, S=Tehran, C=IR"
        )
        processBuilder.inheritIO()
        val process = processBuilder.start()
        val exitCode = process.waitFor()
        if (exitCode == 0) {
            println("Keystore generated successfully at: ${keystoreFile.absolutePath}")
        } else {
            error("Failed to generate keystore. Exit code: $exitCode")
        }
    }
}


