package com.example.myapplication.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.myapplication.Screen

@Composable
fun BottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = { navController.navigate(Screen.Home.route) },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.Accepted.route,
            onClick = { navController.navigate(Screen.Accepted.route) },
            icon = { Icon(Icons.Default.Check, contentDescription = null) },
            label = { Text("Accepted") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.Challenge.route,
            onClick = { navController.navigate(Screen.Challenge.route) },
            icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
            label = { Text("Active") }
        )
    }
}
