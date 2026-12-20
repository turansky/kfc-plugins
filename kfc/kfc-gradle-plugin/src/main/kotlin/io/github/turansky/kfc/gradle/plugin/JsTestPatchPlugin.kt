package io.github.turansky.kfc.gradle.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.named
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrLink

// TODO: remove after Kotlin `2.5.10`
// WA for https://youtrack.jetbrains.com/issue/KT-92360
internal class JsTestPatchPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        if (!kfcPlatform.js || !property(BooleanProperty("kfc.per.file", true))) return

        tasks.named<KotlinJsIrLink>("compileTestDevelopmentExecutableKotlinJs") {
            val coreRuntimeFile = destinationDirectory.file("kotlin-kotlin-stdlib/kotlin/js/coreRuntime.mjs")

            doLast {
                val file = coreRuntimeFile.get().asFile
                val content = file.readText()
                val line = "import { VOID3gxj6tk5isa35 as VOID } from './void.mjs';\n"
                if (line in content && !content.startsWith(line)) {
                    file.writeText(line + content.replace(line, ""))
                }
            }
        }
    }
}
