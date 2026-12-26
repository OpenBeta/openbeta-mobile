import io.github.frankois944.spmForKmp.swiftPackageConfig
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import java.net.URI

private val spmPackageName = "spmMapLibre"

plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.openbeta.compose)
  alias(libs.plugins.spm)
}

kotlin {
  listOf(
    iosArm64(),
    iosSimulatorArm64(),
  ).forEach {
    it.swiftPackageConfig(cinteropName = spmPackageName) {
      dependency {
        remotePackageVersion(
          url = URI("https://github.com/maplibre/maplibre-gl-native-distribution.git"),
          products = {
            add(
              names = arrayOf("MapLibre"),
              exportToKotlin = true,
            )
          },
          packageName = "maplibre-gl-native-distribution",
          version = "6.17.1",
        )
      }
    }
  }

  targets.withType<KotlinNativeTarget>().configureEach {
    binaries.framework {
      baseName = "Common"
      freeCompilerArgs += listOf("-Xbinary=bundleId=io.openbeta.common")

      // Always build as a static framework. The dynamic variant causes
      // installation failures on device: embedAndSignAppleFrameworkForXcode
      // copies the framework into OpenBeta.app/Frameworks/ regardless of
      // linkage type, and the device installer (installd) rejects an ar
      // archive where it expects a Mach-O dynamic library.
      // Android is unaffected — this flag only applies to Kotlin Native
      // targets; Android produces an AAR with no concept of static/dynamic.
      isStatic = true
    }
  }
  sourceSets {
    commonMain.dependencies {
      implementation(projects.data)
      implementation(projects.deeplink)
      implementation(projects.features)
      implementation(projects.file)
      implementation(projects.location)
      implementation(projects.navigation)
      implementation(projects.network)
      implementation(projects.notification)
      implementation(projects.uiCommon)
      implementation(projects.util.coroutines)

      api(libs.compose.foundation)
      api(libs.compose.runtime)
      api(libs.compose.runtime.saveable)
      api(libs.koin.compose)

      implementation(libs.androidx.savedstate)
      implementation(libs.coil.compose)
      implementation(libs.coil.compose.core)
      implementation(libs.compose.components.resources)
      implementation(libs.compose.material3)
      implementation(libs.compose.ui)
      implementation(libs.jetbrains.lifecycle.runtime.compose)
      implementation(libs.jetbrains.navigation3.ui)
      implementation(libs.koin.core)
      implementation(libs.kotlin.result)
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.serialization)
    }
    commonTest.dependencies {
      implementation(projects.features.testFixtures)
      implementation(projects.util.common)

      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.turbine)
    }
    iosMain.dependencies {
      implementation(libs.kermit.crashlytics)
    }
  }
}
