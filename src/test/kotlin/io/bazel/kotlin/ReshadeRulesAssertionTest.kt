/*
 * Copyright 2026 The Bazel Authors. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.bazel.kotlin

import org.junit.Test
import plugin.PluginStub
import java.io.File
import java.net.URLClassLoader
import java.util.jar.JarFile

/**
 * The compiler-dialect re-shading rules relocate exactly the packages the target dialect shades.
 *
 * The embeddable compiler shades `com.intellij`, `com.google.common`, and `kotlinx.collections`
 * (the immutable collections library). It does not shade `kotlinx.serialization`: a compiler plugin
 * that refers to the serialization runtime must keep those references, otherwise the plugin cannot
 * resolve the runtime and generates nothing.
 */
class ReshadeRulesAssertionTest : KotlinAssertionTestCase("src/test/data/jvm/reshade") {
  @Test
  fun testPluginTypeNamesStayUnchangedWhileClassReferencesAreRelocated() {
    for (dialect in listOf("dist", "embeddable")) {
      jarTestCase("dialect_fixture_${dialect}_reshaded.jar") {
        val reshaded = loadReshaded("plugin.PluginStub")
        @Suppress("UNCHECKED_CAST")
        val userTypes = (reshaded.getField("USER_TYPES").get(null) as Array<String>).toList()
        check(userTypes == PluginStub.USER_TYPES.toList()) {
          "user type names must stay unchanged, got $userTypes"
        }
        check(reshaded.getField("GUAVA_NAME").get(null) == PluginStub.GUAVA_NAME) {
          "the user type name constant must stay unchanged"
        }
        val guava = "org.jetbrains.kotlin.google.common.GuavaStub"
        check((reshaded.getField("GUAVA_CLASS").get(null) as Class<*>).name == guava) {
          "the actual Guava class literal must still be relocated"
        }
        check(reshaded.getField("guava").type.name == guava) {
          "the actual Guava field type must still be relocated"
        }
        val service = "META-INF/services/$guava"
        assertContainsEntries(service)
        assertDoesNotContainEntries("META-INF/services/com.google.common.GuavaStub")
        check(getInputStream(getJarEntry(service)).bufferedReader().use { it.readText().trim() } == guava) {
          "service provider names must still be relocated"
        }
      }
    }
  }

  @Test
  fun testEmbeddableRulesRelocateOnlyTheShadedPackages() {
    jarTestCase(
      "dialect_fixture_embeddable_reshaded.jar",
      description = "re-shading to the embeddable dialect keeps kotlinx.serialization in place",
    ) {
      assertContainsEntries(
        "kotlinx/serialization/SerializationStub.class",
        "org/jetbrains/kotlin/kotlinx/collections/immutable/ImmutableStub.class",
        "org/jetbrains/kotlin/com/intellij/IntellijStub.class",
        "org/jetbrains/kotlin/google/common/GuavaStub.class",
        "plugin/PluginStub.class",
      )
      assertDoesNotContainEntries(
        "org/jetbrains/kotlin/kotlinx/serialization/SerializationStub.class",
        "kotlinx/collections/immutable/ImmutableStub.class",
        "com/intellij/IntellijStub.class",
        "com/google/common/GuavaStub.class",
      )
      val references = classFileText("plugin/PluginStub.class")
      check("Lkotlinx/serialization/SerializationStub;" in references) {
        "the reference to the serialization runtime must stay unchanged"
      }
      check("org/jetbrains/kotlin/kotlinx/serialization" !in references) {
        "the reference to the serialization runtime must not be relocated"
      }
      check("Lorg/jetbrains/kotlin/kotlinx/collections/immutable/ImmutableStub;" in references) {
        "the reference to the immutable collections library must be relocated"
      }
    }
  }

  @Test
  fun testDistributionRulesRestoreTheShadedPackages() {
    jarTestCase(
      "dialect_fixture_dist_reshaded.jar",
      description = "re-shading to the CLI-distribution dialect keeps kotlinx.serialization in place",
    ) {
      assertContainsEntries(
        "kotlinx/serialization/SerializationStub.class",
        "kotlinx/collections/immutable/ShadedImmutableStub.class",
        "com/intellij/ShadedIntellijStub.class",
        "org/jetbrains/kotlin/google/common/GuavaStub.class",
        "kotlinx/collections/immutable/ImmutableStub.class",
        "com/intellij/IntellijStub.class",
      )
      assertDoesNotContainEntries(
        "org/jetbrains/kotlin/kotlinx/collections/immutable/ShadedImmutableStub.class",
        "org/jetbrains/kotlin/com/intellij/ShadedIntellijStub.class",
        "com/google/common/GuavaStub.class",
      )
      val references = classFileText("plugin/PluginStub.class")
      check("Lkotlinx/serialization/SerializationStub;" in references) {
        "the reference to the serialization runtime must stay unchanged"
      }
    }
  }

  /**
   * Loads [className] from this re-shaded jar alone, so the unshaded fixture on the test classpath
   * cannot shadow it; names read through reflection are normalized to their dotted form.
   */
  private fun JarFile.loadReshaded(className: String): Class<*> =
    URLClassLoader(arrayOf(File(name).toURI().toURL()), null).loadClass(className)

  /** The class file bytes as ISO-8859-1 text, so that constant-pool names are searchable. */
  private fun JarFile.classFileText(entry: String): String =
    getInputStream(getJarEntry(entry)).use { String(it.readBytes(), Charsets.ISO_8859_1) }
}
