import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.DetektCreateBaselineTask
import org.gradle.kotlin.dsl.support.kotlinCompilerOptions
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization)
    alias(libs.plugins.screenshot)

    id("io.gitlab.arturbosch.detekt")
    id("org.jlleitschuh.gradle.ktlint")
    id("com.br.customplugin")
}

// Chaves locais, fora do Git. Sem o arquivo (CI, clone novo) o app compila com a chave vazia.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.br.showcasejetpackcompose"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.br.showcasejetpackcompose"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "PROTOMAPS_KEY",
            "\"${localProperties.getProperty("protomaps.key", "")}\"",
        )

        // O SDK do Google Maps lê a chave do manifesto; o BuildConfig só diz à tela se ela existe.
        val googleMapsKey = localProperties.getProperty("google.maps.key", "")
        manifestPlaceholders["googleMapsKey"] = googleMapsKey
        buildConfigField("boolean", "HAS_GOOGLE_MAPS_KEY", "${googleMapsKey.isNotBlank()}")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }

        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    /*
        https://developer.android.com/training/testing/local-tests/robolectric
     */
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    experimentalProperties["android.experimental.enableScreenshotTest"] = true


}

/*
    Compose compiler reports
    https://developer.android.com/develop/ui/compose/performance/stability/diagnose#compose-compiler
 */
composeCompiler {
    reportsDestination = layout.buildDirectory.dir("compose_compiler")
    metricsDestination = layout.buildDirectory.dir("compose_compiler")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.accompanist.permissions)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.compose.adaptive)
    implementation(libs.androidx.compose.adaptive.layout)
    implementation(libs.androidx.compose.adaptive.navigation3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.sizing)
    implementation(libs.androidx.compose.runtime.saveable)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.constraintlayout.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.coil.compose)
    implementation(libs.converter.moshi)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.logging.interceptor)
    implementation(libs.material)
    implementation(libs.moshi.kotlin)
    implementation(libs.okhttp)
    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)
    implementation(libs.retrofit)
    testImplementation(libs.androidx.core)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("org.maplibre.gl:android-sdk:13.7.1")

    // JUnit
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.mockk.agent)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.ui.tooling)
    "ksp"(libs.androidx.room.compiler)
    "ksp"(libs.moshi.kotlin.codegen)

    implementation("androidx.graphics:graphics-shapes:1.1.0")


    // https://github.com/mrmans0n/compose-rules
    // https://mrmans0n.github.io/compose-rules/ktlint/
    detektPlugins("io.nlopez.compose.rules:detekt:0.5.7") // Use the latest version
    detektPlugins("dev.detekt:detekt-rules-ktlint-wrapper:2.0.0-alpha.2")
    detektPlugins("io.gitlab.arturbosch.detekt:detekt-formatting:1.23.8")


    testImplementation("org.robolectric:robolectric:4.18.1")
    // Regras de arquitetura (ARQUITETURA.md): app/src/test/kotlin/.../architecture
    testImplementation(libs.konsist)

    // https://developer.android.com/studio/preview/compose-screenshot-testing
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestImplementation(libs.androidx.ui.tooling)
}


kotlin {
    jvmToolchain(17)
}

/*
    https://detekt.dev/docs/intro
    https://github.com/detekt/detekt
 */
detekt {
    /*
        https://detekt.dev/docs/gettingstarted/gradle/#options-for-detekt-configuration-closure
     */
    toolVersion = "1.23.8"
    autoCorrect = true
    parallel = true
    source.setFrom("src/main/java", "src/main/kotlin")
    config.setFrom(file("$rootDir/config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    baseline = file("$rootDir/config/detekt/baseline.xml")
}

// Kotlin DSL
tasks.withType<Detekt>().configureEach {
    reports {
        // html.required.set(true)
        // sarif.required.set(true)
        // md.required.set(true)

        // Enable/Disable checkstyle report (default: true)
        // checkstyle.required.set(true)
        // checkstyle.outputLocation.set(file("build/reports/detekt.xml"))
        // Enable/Disable HTML report (default: true)

        html.required.set(true)
        html.outputLocation.set(file("build/reports/detekt.html"))
        // Enable/Disable SARIF report (default: false)
        sarif.required.set(true)
        sarif.outputLocation.set(file("build/reports/detekt.sarif"))
        // Enable/Disable Markdown report (default: false)
        md.required.set(true)
        md.outputLocation.set(file("build/reports/detekt.md"))
        custom {
            // The simple class name of your custom report.
            reportId = "CustomJsonReport"
            outputLocation.set(file("build/reports/detekt.json"))
        }
    }
}

tasks.register<DetektCreateBaselineTask>("detektProjectBaseline") {
    description = "Overrides current baseline."
    buildUponDefaultConfig.set(true)
    ignoreFailures.set(true)
    parallel.set(true)
    setSource(files(rootDir))
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    baseline.set(file("$rootDir/config/detekt/baseline.xml"))
    include("**/*.kt")
    include("**/*.kts")
    exclude("**/resources/**")
    exclude("**/build/**")
}

/*
    As regras de ARQUITETURA.md, seção 5: ./gradlew :app:validateArchitecture
    Reaproveita as classes e o classpath do testDebugUnitTest, mas roda só os testes de arquitetura,
    catálogo e documentação.
 */
tasks.register<Test>("validateArchitecture") {
    group = "verification"
    description = "Valida que tópicos e labs seguem as regras de ARQUITETURA.md."

    val unitTest = tasks.named<Test>("testDebugUnitTest").get()
    testClassesDirs = unitTest.testClassesDirs
    classpath = unitTest.classpath
    javaLauncher.set(unitTest.javaLauncher)

    filter {
        includeTestsMatching("*.architecture.*")
        includeTestsMatching("*.core.navigation.CatalogTest")
        includeTestsMatching("*.core.navigation.CatalogSmokeTest")
    }

    // Os testes leem estes arquivos do disco. Sem declará-los, o Gradle pode dar a task como UP-TO-DATE
    // depois de uma mudança que não altera o bytecode (um import sem uso, um README apagado).
    inputs.files("src/main/kotlin", "src/main/AndroidManifest.xml", "src/test/antipatterns", "$rootDir/docs")
        .withPropertyName("architectureSources")
        .withPathSensitivity(PathSensitivity.RELATIVE)

    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

tasks.build {

}