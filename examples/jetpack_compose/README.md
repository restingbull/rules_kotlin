# bazel_jetpack_compose_example

Forked from https://github.com/Bencodes/bazel_jetpack_compose_example
## Building

`$ bazel build //compose-app:compose_example_app`

```console
❯ bazel build //compose-app:compose_example_app
INFO: Analyzed target //compose-app:compose_example_app (0 packages loaded, 0 targets configured).
INFO: Found 1 target...
Target //compose-app:compose_example_app up-to-date:
  bazel-bin/compose-app/compose_example_app_deploy.jar
  bazel-bin/compose-app/compose_example_app_unsigned.apk
  bazel-bin/compose-app/compose_example_app.apk
INFO: Elapsed time: 0.771s, Critical Path: 0.00s
INFO: 1 process: 1 internal.
INFO: Build completed successfully, 1 total action
```

## Installing
`$ bazel mobile-install //app:compose_example_app --android_platforms=//:arm64-v8a -- --launch_activity=cm.ben.android.bazel.compose.example.ui.MainActivity`

## Stability check

`$ bazel test //stability:stability_test`

Regression check for [#1837](https://github.com/bazelbuild/rules_kotlin/issues/1837): the embedded Compose plugin is reshaded, and its `KnownStableConstructs` Guava type names must not be rewritten. The test reads the generated `$stable` field to verify that a class holding a Guava `ImmutableList` is stable.
