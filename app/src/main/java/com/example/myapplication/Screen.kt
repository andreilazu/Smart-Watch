package com.example.myapplication

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Accepted : Screen("accepted")
    object Challenge : Screen("challenge")
}
