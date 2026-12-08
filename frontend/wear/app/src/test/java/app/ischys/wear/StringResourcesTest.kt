package app.ischys.wear

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.regex.Pattern

/**
 * The Chinese strings must be a complete, drop-in replacement for the English
 * ones, not a best-effort subset. This parses the two XML files directly
 * (a plain JVM test has no resources) and fails on:
 *
 *   - a key present in `values/` but missing from `values-zh/` (the Watch
 *     would show that one line in English while everything around it is
 *     Chinese);
 *   - a key that exists only in Chinese (dead text nobody draws);
 *   - a formatted string whose placeholders differ (`%1$s` → `%2$s` renders
 *     the wrong value, or throws).
 */
class StringResourcesTest {

  private data class Strings(val values: Map<String, String>, val formatted: Map<String, Boolean>)

  private fun res(qualifier: String): Strings {
    // Unit tests run with the module as the working directory.
    val file = File("src/main/res/$qualifier/strings.xml")
    assertTrue("missing $file", file.exists())
    val xml = file.readText()
    val values = mutableMapOf<String, String>()
    val formatted = mutableMapOf<String, Boolean>()
    val m = Pattern.compile(
      "<string name=\"([^\"]+)\"([^>]*)>(.*?)</string>",
      Pattern.DOTALL,
    ).matcher(xml)
    while (m.find()) {
      val name = m.group(1)
      values[name] = m.group(3).trim()
      formatted[name] = m.group(2).contains("formatted=\"false\"")
    }
    return Strings(values, formatted)
  }

  private fun placeholders(s: String): List<String> =
    Pattern.compile("%(\\d+)\\$[sd]").matcher(s).let { m ->
      buildList { while (m.find()) add(m.group(1)) }
    }

  @Test
  fun chineseCoversEveryEnglishKey() {
    val en = res("values").values.keys
    val zh = res("values-zh").values.keys
    assertEquals("keys missing from values-zh", emptySet<String>(), en - zh)
    assertEquals("keys only in values-zh", emptySet<String>(), zh - en)
  }

  @Test
  fun chineseKeepsTheSamePlaceholders() {
    val en = res("values").values
    val zh = res("values-zh").values
    for ((key, text) in zh) {
      val expected = placeholders(en.getValue(key))
      if (en.getValue(key).isEmpty()) continue
      assertEquals("placeholders differ for $key", expected, placeholders(text))
    }
  }

  @Test
  fun everyStringIsNonEmpty() {
    for (qualifier in listOf("values", "values-zh")) {
      for ((key, text) in res(qualifier).values) {
        assertTrue("$qualifier/$key is blank", text.isNotEmpty())
      }
    }
  }
}
