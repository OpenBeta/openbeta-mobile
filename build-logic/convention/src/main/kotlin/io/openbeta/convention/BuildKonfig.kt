package io.openbeta.convention

import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import java.util.Properties

private val KOTLIN_KEYWORDS = setOf("data", "in", "is", "as", "object", "typealias", "val", "var", "fun", "package")

/**
 * Generates an internal `BuildKonfig` object for [packageName] whose fields are read from the root `local.properties`.
 *
 * @param fields map of generated field name to `local.properties` key.
 * @param defaults map of generated field name to the value used when its `local.properties` key is missing or blank.
 * Fields without a default resolve to an empty string.
 */
fun Project.registerBuildKonfig(
  packageName: String,
  fields: Map<String, String>,
  defaults: Map<String, String> = emptyMap(),
): TaskProvider<*> {
  val packagePath = packageName.replace('.', '/')
  val task = tasks.register("generateBuildKonfig") {
    description = "Generates BuildKonfig.kt"
    val outputDir = layout.buildDirectory.dir("generated/buildkonfig/commonMain/$packagePath")
    outputs.dir(outputDir)

    val propsFile = layout.settingsDirectory.file("local.properties").asFile
    val props = Properties().apply {
      if (propsFile.exists()) propsFile.inputStream().use(::load)
    }

    val resolvedFields = fields.mapValues { (fieldName, propertyKey) ->
      props.getProperty(propertyKey)?.takeIf { it.isNotBlank() } ?: defaults[fieldName] ?: ""
    }

    resolvedFields.forEach { (fieldName, value) ->
      inputs.property(fieldName, value)
    }

    doLast {
      val packageEscaped = packageName.split('.').joinToString(".") { segment ->
        if (segment in KOTLIN_KEYWORDS) "`$segment`" else segment
      }
      val fieldsCode = resolvedFields.entries.joinToString("\n") { (fieldName, _) ->
        val valValue = inputs.properties[fieldName] as String
        "  val $fieldName: String = \"${valValue.escapeForKotlinString()}\""
      }

      outputDir.get().asFile.apply {
        mkdirs()
        resolve("BuildKonfig.kt").writeText(
          """
          package $packageEscaped

          import kotlin.String

          internal object BuildKonfig {
          $fieldsCode
          }
          """.trimIndent(),
        )
      }
    }
  }

  extensions.findByType(KotlinMultiplatformExtension::class.java)?.sourceSets?.configureEach {
    if (name == "commonMain") {
      kotlin.srcDir(task.map { layout.buildDirectory.dir("generated/buildkonfig/commonMain") })
    }
  }

  return task
}

/** Escapes a value so it can be embedded in a double-quoted Kotlin string literal. */
private fun String.escapeForKotlinString(): String = replace("\\", "\\\\")
  .replace("\"", "\\\"")
  .replace("\$", "\\\$")
  .replace("\n", "\\n")
