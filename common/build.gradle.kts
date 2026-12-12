import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import java.net.URI

private val spmPackageName = "spmMapLibre"

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.spm)
  id(libs.plugins.androidLint.get().pluginId)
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

      export(project(":data"))
      export(project(":data:auth"))
      export(project(":data:auth:local"))
      export(project(":data:auth:remote"))
      export(project(":data:local"))
      export(project(":data:remote"))
      export(project(":deeplink"))
      export(project(":features"))
      export(project(":file"))
      export(project(":location"))
      export(project(":navigation"))
      export(project(":notification"))
      export(project(":ui-common"))
      export(project(":util"))
      export(project(":util:common"))
      export(project(":util:coroutines"))
      export(project(":util:network"))
    }
  }
  sourceSets {
    commonMain.dependencies {
      api(project(":data"))
      api(project(":deeplink"))
      api(project(":features"))
      api(project(":navigation"))
      api(project(":network"))
      api(project(":notification"))
      api(project(":ui-common"))
      api(project(":util:coroutines"))

      api(project.dependencies.platform(libs.coil.bom))
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.androidx.material.navigation)
      api(libs.androidx.navigation.compose)
      api(libs.coil.compose.core)
      api(libs.compose.foundation)
      api(libs.compose.runtime)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.kotlin.stdlib)

      implementation(project(":file"))
      implementation(project(":location"))

      implementation(libs.androidx.lifecycle.runtime.compose)
      implementation(libs.coil.compose)
      implementation(libs.compose.components.resources)
      implementation(libs.compose.material3)
      implementation(libs.compose.ui)
      implementation(libs.kermit)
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
