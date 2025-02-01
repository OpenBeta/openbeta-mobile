plugins {
  alias(libs.plugins.androidApplication) apply false
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.androidTest) apply false
  alias(libs.plugins.apollo) apply false
  alias(libs.plugins.baselineprofile) apply false
  alias(libs.plugins.compose) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.crashlytics) apply false
  alias(libs.plugins.detekt) apply false
  alias(libs.plugins.googleServices) apply false
  alias(libs.plugins.kotlinMultiplatform) apply false
  alias(libs.plugins.ktlint) apply false

  alias(libs.plugins.dependencyAnalysis)
}

dependencyAnalysis {
  structure {
    val versionCatalogName = "libs"
    val versionCatalog = project.extensions.getByType<VersionCatalogsExtension>().named(versionCatalogName)
    versionCatalog.libraryAliases.forEach { alias ->
      val library = versionCatalog.findLibrary(alias).get()
      map.put(library.get().toString(), "${versionCatalogName}.${alias}")
    }
  }
}
