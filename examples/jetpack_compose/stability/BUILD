load("@rules_kotlin//kotlin:android.bzl", "kt_android_library")
load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

kt_android_library(
    name = "models",
    srcs = ["Models.kt"],
    custom_package = "cm.ben.android.bazel.compose.example.stability",
    manifest = "AndroidManifest.xml",
    plugins = ["//:jetpack_compose_compiler_plugin"],
    deps = [
        "@maven_rules_kotlin_example//:androidx_compose_runtime_runtime",
        "@maven_rules_kotlin_example//:com_google_guava_guava",
    ],
)

kt_jvm_test(
    name = "stability_test",
    srcs = ["StabilityTest.kt"],
    test_class = "StabilityTest",
    deps = [
        ":models",
        "@maven_rules_kotlin_example//:junit_junit",
    ],
)
