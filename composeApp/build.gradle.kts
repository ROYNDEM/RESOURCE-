import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Shared module: all screens, view models, Firebase and Room code live here and
// are compiled for Android (used by :app), iOS (used by iosApp/) and the web
// (a browser version for iPhone users, see WEB_SETUP.md).
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // iPhone (iosArm64) and the iOS Simulator on Apple-silicon Macs (iosSimulatorArm64).
    // These only compile on a Mac; on Windows Gradle skips them.
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    // Web version (Kotlin/Wasm). Runs in any modern browser, including Safari on iPhone.
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    // Extra shared source set "mobileMain" for code used by Android and iOS but not the web
    // (the Room database, which has no browser version).
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("mobile") {
                withAndroidTarget()
                withIos()
            }
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
        optIn.add("kotlin.uuid.ExperimentalUuidApi")
        optIn.add("kotlin.time.ExperimentalTime")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)

            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)

            implementation(libs.gitlive.firebase.auth)
            implementation(libs.gitlive.firebase.firestore)

            // Room annotations only; the database itself is phone-only (mobileMain).
            implementation(libs.androidx.room.common)

            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kizitonwose.calendar)
            implementation(libs.multiplatform.settings)
        }
        val mobileMain by getting {
            dependencies {
                implementation(libs.androidx.room.runtime)
                implementation(libs.androidx.sqlite.bundled)
            }
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        wasmJsMain.dependencies {
            // Google's Firebase JavaScript SDK, used by the Firebase Kotlin library on the web.
            implementation(npm("firebase", "13.5.0"))
            implementation(libs.kotlinx.browser)
        }
    }
}

android {
    namespace = "com.roy.ngong.shared"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.resources {
    packageOfResClass = "com.roy.ngong.resources"
    generateResClass = always
}

// Room generates its database code per platform.
dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}

// Keep function names in the optimized web build so error reports (e.g. the ?debug panel on
// iPhone) show where a crash happened instead of just numbers like wasm-function[2004].
tasks.withType<org.jetbrains.kotlin.gradle.targets.wasm.binaryen.BinaryenExec>().configureEach {
    binaryenArgs.add("--debuginfo")
}

// Web only: use Compose Multiplatform 1.12.2, which fixes the on-screen keyboard not opening
// in iPhone Safari (mobile-browser text input fixes in 1.12.0 / 1.12.2). Android stays on the
// version in libs.versions.toml, because Compose 1.12's Android libraries need Android Gradle
// Plugin 9.1 and compileSdk 37. Material 3 and the icons keep their own versions.
val webComposeVersion = "1.12.2"
// The Skia graphics engine (Skiko) that Compose 1.12.2 is built against. Its JavaScript/wasm
// runtime (skiko.mjs + skiko.wasm) MUST match, or the app fails to start with
// "LinkError: import function ./skiko.mjs:... must be callable".
val webSkikoVersion = "0.150.2"
configurations.matching {
    // wasmJs* = the web build; COMPOSE_SKIKO_JS_WASM_RUNTIME = the Compose plugin's own
    // configuration that packs skiko.mjs/skiko.wasm into the website.
    it.name.startsWith("wasmJs") || it.name == "COMPOSE_SKIKO_JS_WASM_RUNTIME"
}.configureEach {
    resolutionStrategy.eachDependency {
        val group = requested.group
        if (group == "org.jetbrains.skiko") {
            useVersion(webSkikoVersion)
            because("must match the Skiko that Compose $webComposeVersion uses")
        } else if (group.startsWith("org.jetbrains.compose.") &&
            group != "org.jetbrains.compose.material3" &&
            group != "org.jetbrains.compose.material" &&
            // Internal helper libraries have their own version numbers; Compose 1.12.2 pulls
            // the ones it needs.
            !group.endsWith("-internal")
        ) {
            useVersion(webComposeVersion)
            because("Compose 1.12.2 fixes the iOS Safari keyboard; web build only")
        }
    }
}
