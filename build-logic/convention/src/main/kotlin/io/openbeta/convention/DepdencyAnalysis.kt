package io.openbeta.convention

import com.autonomousapps.DependencyAnalysisSubExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.configureDependencyAnalysis() {
  pluginManager.apply("com.autonomousapps.dependency-analysis")

  dependencyAnalysis {
    issues {
      onAny {
        severity("fail")
      }
    }
  }
}

private fun Project.dependencyAnalysis(
  action: DependencyAnalysisSubExtension.() -> Unit,
) = extensions.configure<DependencyAnalysisSubExtension>(action)
