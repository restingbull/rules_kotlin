import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class StabilityTest {
  private fun stable(type: Class<*>): Int =
    type.getDeclaredField("\$stable").getInt(null)

  @Test
  fun guavaImmutableListHolderIsStable() {
    assertEquals(
      "#1837: Guava type names in the Compose plugin were reshaded, " +
        "so ImmutableList is no longer a known stable construct",
      0,
      stable(Holder::class.java),
    )
  }

  @Test
  fun stringHolderIsStable() {
    assertEquals(0, stable(StringHolder::class.java))
  }

  @Test
  fun mutableHolderIsUnstable() {
    assertNotEquals(0, stable(MutableHolder::class.java))
  }
}
