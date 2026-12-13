import com.android.build.api.dsl.ManagedVirtualDevice

plugins {
  alias(libs.plugins.openbeta.androidTest)
  alias(libs.plugins.baselineprofile)
}

android {
  namespace = "io.openbeta.android.baselineprofile"
  defaultConfig {
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  targetProjectPath = ":android"

  @Suppress("UnstableApiUsage")
  testOptions.managedDevices.allDevices {
    create<ManagedVirtualDevice>("pixel6") {
      device = "Pixel 6"
      apiLevel = requireNotNull(defaultConfig.targetSdk)
      systemImageSource = "google"
    }
  }
}

baselineProfile {
  managedDevices += "pixel6"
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
