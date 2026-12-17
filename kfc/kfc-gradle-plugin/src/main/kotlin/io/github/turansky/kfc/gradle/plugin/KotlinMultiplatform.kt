@file:OptIn(
    ExperimentalWasmDsl::class,
)

package io.github.turansky.kfc.gradle.plugin

import org.gradle.api.Project
import org.gradle.kotlin.dsl.*
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinJsTargetDsl
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrCompilation
import org.jetbrains.kotlin.gradle.tasks.Kotlin2JsCompile
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

internal fun Project.applyKotlinMultiplatformPlugin(
    mode: BuildMode,
) {
    applyKotlinDefaults()

    plugins.apply(KotlinPlugin.MULTIPLATFORM)
    if (kfcPlatform.js) {
        plugins.apply(KotlinPlugin.JS_PLAIN_OBJECTS)
    }
    plugins.apply(LatestToolsPlugin::class)

    plugins.apply(BundlerEnvironmentPlugin::class)

    configure<KotlinMultiplatformExtension> {
        applyDefaultHierarchyTemplate()

        compilerOptions {
            optIn.add("kotlin.ExperimentalStdlibApi")
        }

        if (kfcPlatform.js) {
            js {
                configureJsTarget(mode, jsModuleName)

                compilerOptions {
                    freeCompilerArgs.addAll(
                        "-Xes-long-as-bigint",
                        "-Xgenerate-polyfills=false",
                        "-Xir-generate-inline-anonymous-functions",
                    )
                }
            }
        }

        if (kfcPlatform.wasmJs) {
            wasmJs {
                configureJsTarget(mode, jsModuleName)
            }
        }

        if (mode.bundler != null) {
            sourceSets.webMain {
                dependencies {
                    for (dependency in mode.bundler.dependencies) {
                        implementation(devNpm(name = dependency.name, version = dependency.version))
                    }
                }
            }
        }
    }

    // WA for https://youtrack.jetbrains.com/issue/KT-92360
    plugins.apply(JsBrowserTestPatchPlugin::class)

    when (mode.bundler) {
        Vite -> plugins.apply(ViteApplicationPlugin::class)
        null -> Unit
    }

    tasks.configureEach<Kotlin2JsCompile> {
        compilerOptions {
            target = "es2015"

            freeCompilerArgs.addAll(
                "-Xdont-warn-on-error-suppression",
                "-Xwarning-level=NOTHING_TO_INLINE:disabled",
            )
        }
    }

    tasks.configureEach<KotlinCompilationTask<*>> {
        compilerOptions {
            freeCompilerArgs.addAll(
                "-Xexpect-actual-classes",
            )
        }
    }
}

private fun KotlinJsTargetDsl.configureJsTarget(
    mode: BuildMode,
    moduleName: String,
) {
    outputModuleName = moduleName

    compilerOptions {
        optIn.add("kotlin.js.ExperimentalWasmJsInterop")
    }

    // TODO: Remove
    browser {
        webpackTask {
            enabled = false
        }

        runTask {
            enabled = false
        }
    }

    if (mode.bundler != null) {
        binaries.executable()
    }
}

internal fun Project.kotlinMainCompilation(
    platform: JsPlatform,
): KotlinJsIrCompilation {
    val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
    val target = kotlin.targets.getByName(platform.name, KotlinJsTargetDsl::class)
    return target.compilations.getByName(KotlinCompilation.MAIN_COMPILATION_NAME)
}
