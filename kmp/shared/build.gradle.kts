import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    /* no app ships from the JVM target: it runs the rule tests in seconds, with no phone */
    jvm {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
    android {
        namespace = "com.prosperincode.tarn.shared"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.serialization.json)
        }
    }
}

/* the tests read the same files as the web game's own tests */
val data = rootDir.resolve("../data")
val sounds = rootDir.resolve("../sounds")
tasks.withType<Test>().configureEach {
    inputs.dir(data).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir(sounds).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("tarn.data", data.path)
    systemProperty("tarn.sounds", sounds.path)
}
