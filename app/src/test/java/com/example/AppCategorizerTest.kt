package com.example

import android.content.pm.ApplicationInfo
import com.example.data.AppCategorizer
import com.example.model.AppCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategorizerTest {

  @Test
  fun `manual override takes highest priority`() {
    val overrides = mapOf("com.instagram.android" to AppCategory.PRODUCTIVITY)
    val result =
      AppCategorizer.categorize(
        packageName = "com.instagram.android",
        systemCategory = ApplicationInfo.CATEGORY_SOCIAL,
        overrides = overrides,
      )
    assertEquals(AppCategory.PRODUCTIVITY, result)
  }

  @Test
  fun `system category takes priority over prefix map`() {
    val result =
      AppCategorizer.categorize(
        packageName = "com.unknown.videoapp",
        systemCategory = ApplicationInfo.CATEGORY_VIDEO,
        overrides = emptyMap(),
      )
    assertEquals(AppCategory.ENTERTAINMENT, result)
  }

  @Test
  fun `prefix map categorizes Samsung and popular apps accurately`() {
    assertEquals(
      AppCategory.COMMUNICATION,
      AppCategorizer.categorize("com.whatsapp", ApplicationInfo.CATEGORY_UNDEFINED, emptyMap()),
    )
    assertEquals(
      AppCategory.FINANCE,
      AppCategorizer.categorize("com.phonepe.app", ApplicationInfo.CATEGORY_UNDEFINED, emptyMap()),
    )
    assertEquals(
      AppCategory.SHOPPING,
      AppCategorizer.categorize("com.flipkart.android", ApplicationInfo.CATEGORY_UNDEFINED, emptyMap()),
    )
    assertEquals(
      AppCategory.TOOLS,
      AppCategorizer.categorize("com.samsung.android.app.myfiles", ApplicationInfo.CATEGORY_UNDEFINED, emptyMap()),
    )
    assertEquals(
      AppCategory.PRODUCTIVITY,
      AppCategorizer.categorize("com.samsung.android.app.notes", ApplicationInfo.CATEGORY_UNDEFINED, emptyMap()),
    )
  }

  @Test
  fun `unknown apps fall back to Other`() {
    assertEquals(
      AppCategory.OTHER,
      AppCategorizer.categorize("com.custom.mystery", ApplicationInfo.CATEGORY_UNDEFINED, emptyMap()),
    )
  }
}
