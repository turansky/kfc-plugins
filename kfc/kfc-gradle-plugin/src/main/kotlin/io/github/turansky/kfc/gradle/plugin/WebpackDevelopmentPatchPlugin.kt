package io.github.turansky.kfc.gradle.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.tasks.Kotlin2JsCompile

// WA for https://youtrack.jetbrains.com/issue/KT-92360
internal class WebpackDevelopmentPatchPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        tasks.configureEach<Kotlin2JsCompile> {
            if (name != "compileTestDevelopmentExecutableKotlinJs")
                return@configureEach

            val coreRuntimeFile = destinationDirectory.file("kotlin-kotlin-stdlib/kotlin/js/coreRuntime.mjs")

            doLast {
                val file = coreRuntimeFile.get().asFile
                check(file.isFile) {
                    "Core runtime patch failed: ${file.absolutePath} is missing"
                }

                val content = file.readText()
                val newContent = withVoidImportFirst(content)
                if (newContent != content) {
                    file.writeText(newContent)
                }
            }
        }
    }
}

private val VOID_IMPORT_REGEX = Regex(
    pattern = """^import \{[^}]+\} from '\./void\.mjs';\r?\n""",
    option = RegexOption.MULTILINE,
)

private fun withVoidImportFirst(
    content: String,
): String {
    val match = VOID_IMPORT_REGEX.find(content)
        ?: return content

    if (match.range.first == 0) {
        return content
    }

    return match.value + content.removeRange(match.range)
}
