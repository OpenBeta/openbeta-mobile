package io.openbeta.convention

import com.autonomousapps.DependencyAnalysisExtension
import com.autonomousapps.DependencyAnalysisSubExtension
import com.autonomousapps.extension.DependenciesHandler
import com.autonomousapps.extension.IssueHandler
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

private fun Project.applyDependencyAnalysisPlugin() {
  pluginManager.apply(libs.findPlugin("dependencyAnalysis").get().get().pluginId)
}

internal fun Project.configureDependencyAnalysis() {
  applyDependencyAnalysisPlugin()

  extensions.configure<DependencyAnalysisSubExtension> {
    issues {
      onAny {
        severity("fail")
      }
    }
  }
}

internal fun Project.configureRootDependencyAnalysis() {
  check(this == rootProject) { "Root dependency analysis must be applied to the root project" }

  applyDependencyAnalysisPlugin()

  extensions.configure<DependencyAnalysisExtension> {
    issues { configureIssues() }
    structure { configureStructure(this@configureRootDependencyAnalysis) }
  }
}

private fun IssueHandler.configureIssues() {
  all {
    onIncorrectConfiguration {
      // DAGP suggests moving this Android-only artifact from androidMain to commonMain,
      // which isn't possible since it has no common variant.
      exclude("io.insert-koin:koin-android")
    }
    onUsedTransitiveDependencies {
      // Nullness annotations surfaced through androidx APIs; never referenced directly.
      exclude("org.jspecify:jspecify")
    }
  }
  project(":common") {
    onIncorrectConfiguration {
      // :common is the iOS umbrella framework. Kotlin/Native `export(...)` requires these to
      // be `api` dependencies, which DAGP (JVM/Android only) has no way of knowing.
      exclude(
        ":data",
        ":deeplink",
        ":features",
        ":navigation",
        ":network",
        ":notification",
        ":ui-common",
        ":util:coroutines",
      )
    }
  }
}

private fun DependenciesHandler.configureStructure(project: Project) {
  mapVersionCatalogAliases(project)
  configureKmpBundles()
}

/** Makes DAGP advice reference `libs.*` accessors instead of raw coordinates. */
private fun DependenciesHandler.mapVersionCatalogAliases(project: Project) = with(project.libs) {
  libraryAliases.forEach { alias ->
    val library = findLibrary(alias).get()
    map.put(library.get().toString(), "${name}.$alias")
  }
}

/**
 * DAGP only analyzes the JVM/Android targets of KMP modules. On Android, multiplatform
 * artifacts resolve to their platform-specific (or androidx) counterparts, which DAGP then
 * reports as "used transitively" while flagging the declared KMP artifact as unused.
 * These bundles teach DAGP that the KMP coordinate and its Android resolution are the same
 * dependency, so the advice stays valid for commonMain.
 */
private fun DependenciesHandler.configureKmpBundles() {
  bundle("compose-runtime") {
    primary("org.jetbrains.compose.runtime:runtime")
    include("(org\\.jetbrains|androidx)\\.compose\\.runtime:.*")
  }
  bundle("compose-ui") {
    primary("org.jetbrains.compose.ui:ui")
    include("(org\\.jetbrains|androidx)\\.compose\\.ui:.*")
  }
  bundle("compose-foundation") {
    primary("org.jetbrains.compose.foundation:foundation")
    include("(org\\.jetbrains|androidx)\\.compose\\.(foundation|animation):.*")
  }
  bundle("compose-material3") {
    primary("org.jetbrains.compose.material3:material3")
    include("(org\\.jetbrains|androidx)\\.compose\\.material3:.*")
  }
  bundle("compose-material-navigation") {
    primary("org.jetbrains.compose.material:material-navigation")
    include("(org\\.jetbrains|androidx)\\.compose\\.material:material-navigation.*")
  }
  bundle("androidx-core") {
    // Since 1.17 core-ktx is an empty shim and the extensions live in core.
    primary("androidx.core:core")
    include("androidx\\.core:core(-ktx)?")
  }
  bundle("lifecycle") {
    include("(org\\.jetbrains\\.)?androidx\\.lifecycle:.*")
  }
  bundle("navigation") {
    primary("org.jetbrains.androidx.navigation:navigation-compose")
    include("(org\\.jetbrains\\.)?androidx\\.navigation:.*")
  }
  bundle("kermit") {
    primary("co.touchlab:kermit")
    include("co\\.touchlab:kermit(-core)?(-android)?")
  }
  bundle("ktor-client") {
    primary("io.ktor:ktor-client-core")
    include("io\\.ktor:ktor-(client-core|http|utils|io|events|serialization|websockets).*")
  }
  bundle("ktorfit") {
    primary("de.jensklingenberg.ktorfit:ktorfit-lib")
    includeGroup("de.jensklingenberg.ktorfit")
  }
  bundle("kotlinx-serialization") {
    primary("org.jetbrains.kotlinx:kotlinx-serialization-json")
    include("org\\.jetbrains\\.kotlinx:kotlinx-serialization-.*")
  }
  bundle("kotlinx-io") {
    include("org\\.jetbrains\\.kotlinx:kotlinx-io-.*")
    include("com\\.squareup\\.okio:okio.*")
  }
  bundle("coil") {
    includeGroup("io.coil-kt.coil3")
  }
  bundle("koin") {
    includeGroup("io.insert-koin")
  }
  bundle("datastore") {
    includeGroup("androidx.datastore")
  }
  bundle("room") {
    primary("androidx.room:room-runtime")
    includeGroup("androidx.room")
    includeGroup("androidx.sqlite")
  }
  bundle("paging") {
    includeGroup("androidx.paging")
  }
  bundle("compass") {
    includeGroup("dev.jordond.compass")
  }
  bundle("markdown") {
    primary("com.mikepenz:multiplatform-markdown-renderer-m3")
    include("com\\.mikepenz:multiplatform-markdown-renderer.*")
    includeDependency("org.jetbrains:markdown")
  }
  bundle("maplibre") {
    primary("org.maplibre.compose:maplibre-compose")
    include("org\\.maplibre\\..*")
  }
  bundle("filekit") {
    includeGroup("io.github.vinceglb")
  }
}
