import com.android.build.api.dsl.ManagedVirtualDevice
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.openbeta.androidTest)
  alias(libs.plugins.baselineprofile)
}

android {
  namespace = "io.openbeta.android.baselineprofile"
  kotlin {
    compilerOptions {
      jvmTarget = JvmTarget.JVM_21
    }
  }
  defaultConfig {
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  targetProjectPath = ":android"

  @Suppress("UnstableApiUsage")
  testOptions.managedDevices.allDevices {
    create<ManagedVirtualDevice>("pixel6Api34") {
      device = "Pixel 6"
      apiLevel = 34
      systemImageSource = "google"
    }
  }
}

baselineProfile {
  managedDevices += "pixel6Api34"
  useConnectedDevices = false
}

dependencies {
  implementation(libs.androidx.benchmark.macro)
  implementation(libs.androidx.benchmark.macro.junit4)
  implementation(libs.androidx.junit)
  implementation(libs.androidx.test.monitor)
  implementation(libs.androidx.test.runner)
  implementation(libs.junit4)
}

@Suppress("UnstableApiUsage")
androidComponents {
  onVariants { v ->
    val artifactsLoader = v.artifacts.getBuiltArtifactsLoader()
    v.instrumentationRunnerArguments.put(
      "targetAppId",
      v.testedApks.map { artifactsLoader.load(it)?.applicationId ?: "" },
    )
  }
}
