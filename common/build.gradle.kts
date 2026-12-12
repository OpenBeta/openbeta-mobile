import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import java.net.URI

private val spmPackageName = "spmMapLibre"

plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.spm)
}

dependencies {
  lintChecks(libs.compose.lint.checks)
}

kotlin {
  listOf(
    iosArm64(),
    iosSimulatorArm64(),
  ).forEach {
    it.compilations {
      val main by getting {
        cinterops.create(spmPackageName)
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
      implementation(project(":data"))
      implementation(project(":deeplink"))
      implementation(project(":features"))
      implementation(project(":file"))
      implementation(project(":location"))
      implementation(project(":navigation"))
      implementation(project(":network"))
      implementation(project(":notification"))
      implementation(project(":ui-common"))
      implementation(project(":util:coroutines"))

      api(libs.androidx.navigation.compose)
      api(libs.compose.foundation)
      api(libs.compose.runtime)
      api(libs.koin.compose)

      implementation(project.dependencies.platform(libs.coil.bom))
      implementation(project.dependencies.platform(libs.koin.bom))

      implementation(libs.androidx.lifecycle.runtime.compose)
      implementation(libs.androidx.material.navigation)
      implementation(libs.coil.compose)
      implementation(libs.coil.compose.core)
      implementation(libs.compose.components.resources)
      implementation(libs.compose.material3)
      implementation(libs.compose.ui)
      implementation(libs.kermit)
      implementation(libs.koin.core)
      implementation(libs.kotlin.stdlib)
      implementation(libs.kotlinx.coroutines.core)
    }
  }
}

swiftPackageConfig {
  create(spmPackageName) {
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

// Workaround for a spmForKmp bug where `./gradlew clean` removes the scratch/
// directory but leaves .build/ intact. On the next build, `swift build
// --scratch-path scratch` cannot find binary artifacts (e.g. the MapLibre
// XCFramework) because it looks in scratch/artifacts/ — not .build/artifacts/
// where `swift package resolve` originally downloaded them.
//
// This task restores scratch/artifacts/ from .build/artifacts/ before any
// Swift compile step runs, making post-clean builds transparent to contributors.
//
// Upstream issue: https://github.com/frankois944/spm4Kmp
val spmPluginDir = layout.buildDirectory.dir("spmKmpPlugin/$spmPackageName")

tasks.register<Copy>("prepareSpmArtifacts") {
  val buildArtifacts = spmPluginDir.map { it.dir(".build/artifacts") }
  val scratchArtifacts = spmPluginDir.map { it.dir("scratch/artifacts") }
  onlyIf {
    buildArtifacts.get().asFile.exists() && !scratchArtifacts.get().asFile.exists()
  }
  from(buildArtifacts)
  into(scratchArtifacts)
}

tasks.matching { it.name.startsWith("SwiftPackageConfigApple") }.configureEach {
  dependsOn("prepareSpmArtifacts")
}
