plugins {
  alias(libs.plugins.androidApplication) apply false
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.androidTest) apply false
  alias(libs.plugins.apollo) apply false
  alias(libs.plugins.baselineprofile) apply false
  alias(libs.plugins.compose) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.crashlytics) apply false
  alias(libs.plugins.dependencyAnalysis) apply false
  alias(libs.plugins.detekt) apply false
  alias(libs.plugins.googleServices) apply false
  alias(libs.plugins.kotlinMultiplatform) apply false
  alias(libs.plugins.kotlin.serialization) apply false
  alias(libs.plugins.ksp) apply false
  alias(libs.plugins.ktlint) apply false
  alias(libs.plugins.ktorfit) apply false
  alias(libs.plugins.room) apply false
  alias(libs.plugins.spm) apply false

  alias(libs.plugins.openbeta.root)
}
