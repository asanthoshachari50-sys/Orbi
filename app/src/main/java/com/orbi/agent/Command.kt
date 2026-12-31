package com.orbi.agent

enum class Command(val title: String) {
    HOME("Home"), BACK("Back"), RECENT("Recents"), ALERT("Notifications"),
    SETTINGS("Quick settings"), DOWN("Scroll down"), UP("Scroll up");

    companion object {
        fun parse(input: String): Command? {
            val name = input.trim().lowercase().removePrefix("go ").removePrefix("show ")
            return values().firstOrNull { it.title.lowercase() == name }
        }
    }
}
