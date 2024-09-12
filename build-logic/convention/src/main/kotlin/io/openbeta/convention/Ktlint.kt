package io.openbeta.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jlleitschuh.gradle.ktlint.KtlintExtension

internal fun Project.configureKtlint() {
  pluginManager.apply("org.jlleitschuh.gradle.ktlint")
  ktlint {
    debug.set(true)
    android.set(true)

    filter {
      exclude { element ->
        element.file.path.contains("generated")
      }
    }
  }
}

private fun Project.ktlint(action: KtlintExtension.() -> Unit) = extensions.configure<KtlintExtension>(action)
