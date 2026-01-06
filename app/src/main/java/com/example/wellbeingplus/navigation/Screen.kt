package com.example.wellbeingplus.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddEntry : Screen("add_entry")
    object History : Screen("history")
    object Settings : Screen("settings")

}
