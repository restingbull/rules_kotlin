# compose_stability

Regression check for [#1837](https://github.com/bazelbuild/rules_kotlin/issues/1837).
A `kt_compiler_plugin` with `target_embedded_compiler = True` is reshaded, and the Compose
plugin's `KnownStableConstructs` Guava type names must not be rewritten. Otherwise classes
holding Guava immutable collections are wrongly treated as unstable (`$stable != 0`).
The test reads the generated `$stable` field of each model class.
