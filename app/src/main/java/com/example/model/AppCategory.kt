package com.example.model

enum class AppCategory(val displayName: String) {
  SOCIAL("Social"),
  COMMUNICATION("Communication"),
  ENTERTAINMENT("Entertainment"),
  PRODUCTIVITY("Productivity"),
  GAMES("Games"),
  TOOLS("Tools"),
  FINANCE("Finance"),
  SHOPPING("Shopping"),
  TRAVEL("Travel"),
  OTHER("Other");

  companion object {
    fun fromNameOrNull(name: String?): AppCategory? =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
  }
}
