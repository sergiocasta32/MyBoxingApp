import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Convierte las rutas de navegación (@Serializable) en direcciones que Navigation entiende.
    alias(libs.plugins.kotlin.serialization)
    // KSP genera código en compilación: los DAO de Room y el grafo de Hilt.
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Datos locales que no se suben a git (local.properties está en .gitignore).
val localProperties = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) localFile.inputStream().use { load(it) }
}

android {
    // Paquete del código. El applicationId, que identifica la app instalada, es independiente.
    namespace = "com.sergio.myboxingapp"
    compileSdk {
        // 37.2: las últimas versiones de Compose exigen compilar contra 37.1 o superior.
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.sergiocv.myboxingapp"
        // 26: java.time (LocalDate) y VibrationEffect sin desugaring.
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Dirección de los vídeos de técnica. Va en local.properties ("video.base.url=...")
        // para no publicarla con el código. Sin ella, la app funciona pero sin vídeos.
        buildConfigField("String", "VIDEO_BASE_URL", "\"${localProperties.getProperty("video.base.url", "")}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        // Genera BuildConfig (con VIDEO_BASE_URL).
        buildConfig = true
    }
}

ksp {
    // Room guarda aquí el esquema de cada versión de la base de datos (sirve para las migraciones).
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.core)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.media3.exoplayer)
    // Caché en disco de los vídeos (CacheDataSource, SimpleCache y su base de datos).
    implementation(libs.androidx.media3.datasource)
    implementation(libs.androidx.media3.database)
    implementation(libs.androidx.glance.appwidget)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
