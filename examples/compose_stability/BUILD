load("@rules_kotlin//kotlin:core.bzl", "kt_compiler_plugin")
load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library", "kt_jvm_test")

kt_compiler_plugin(
    name = "compose_compiler_plugin",
    id = "androidx.compose.compiler.plugins.kotlin",
    target_embedded_compiler = True,
    deps = [
        "@maven_rules_kotlin_example//:org_jetbrains_kotlin_kotlin_compose_compiler_plugin_embeddable",
    ],
)

kt_jvm_library(
    name = "models",
    srcs = ["src/Models.kt"],
    plugins = [":compose_compiler_plugin"],
    deps = [
        "@maven_rules_kotlin_example//:com_google_guava_guava",
        "@maven_rules_kotlin_example//:org_jetbrains_compose_runtime_runtime_desktop",
    ],
)

kt_jvm_test(
    name = "stability_test",
    srcs = ["src/StabilityTest.kt"],
    test_class = "StabilityTest",
    deps = [
        ":models",
        "@maven_rules_kotlin_example//:junit_junit",
    ],
)
