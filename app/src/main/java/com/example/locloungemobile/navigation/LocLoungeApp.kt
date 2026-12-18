package com.example.locloungemobile.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.locloungemobile.ui.screens.PlaceholderScreen

private data class TopLevel(val route: String, val label: String, val icon: ImageVector)

private val topLevel = listOf(
    TopLevel(Routes.SERVICES, "Services", Icons.AutoMirrored.Filled.List),
    TopLevel(Routes.MY_BOOKINGS, "My Bookings", Icons.Filled.DateRange),
    TopLevel(Routes.SETTINGS, "Settings", Icons.Filled.Person)
)

@Composable
fun LocLoungeApp(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showNav = topLevel.any { it.route == currentRoute }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    fun goTo(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.SERVICES) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Bottom bar in portrait, navigation rail in landscape
    Scaffold(
        // Inner screens handle the status bar themselves
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showNav && !landscape) {
                NavigationBar {
                    topLevel.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { goTo(item.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            if (showNav && landscape) {
                NavigationRail {
                    topLevel.forEach { item ->
                        NavigationRailItem(
                            selected = currentRoute == item.route,
                            onClick = { goTo(item.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
            LocLoungeNavHost(navController)
        }
    }
}

@Composable
private fun LocLoungeNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            PlaceholderScreen(
                title = "Welcome",
                actions = listOf("Continue" to {
                    navController.navigate(Routes.SERVICES) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                })
            )
        }
        composable(Routes.SERVICES) {
            PlaceholderScreen(
                title = "Services",
                actions = listOf("Open a service" to { navController.navigate(Routes.serviceDetail(1)) })
            )
        }
        composable(
            Routes.SERVICE_DETAIL,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType })
        ) { entry ->
            val serviceId = entry.arguments?.getLong("serviceId") ?: 0L
            PlaceholderScreen(
                title = "Service Detail",
                onBack = { navController.popBackStack() },
                actions = listOf("Book this" to { navController.navigate(Routes.book(serviceId)) })
            )
        }
        composable(
            Routes.BOOK,
            arguments = listOf(
                navArgument("serviceId") { type = NavType.LongType },
                navArgument("bookingId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) {
            PlaceholderScreen(
                title = "Book Appointment",
                onBack = { navController.popBackStack() },
                actions = listOf(
                    "Add photo" to { navController.navigate(Routes.CAMERA) },
                    "Confirm" to {
                        navController.navigate(Routes.MY_BOOKINGS) {
                            popUpTo(Routes.SERVICES)
                        }
                    },
                    "Cancel" to { navController.popBackStack() }
                )
            )
        }
        composable(Routes.CAMERA) {
            PlaceholderScreen(
                title = "Camera",
                onBack = { navController.popBackStack() },
                actions = listOf("Use photo" to { navController.popBackStack() })
            )
        }
        composable(Routes.MY_BOOKINGS) {
            PlaceholderScreen(
                title = "My Bookings",
                actions = listOf("Open a booking" to { navController.navigate(Routes.bookingDetail(1)) })
            )
        }
        composable(
            Routes.BOOKING_DETAIL,
            arguments = listOf(navArgument("bookingId") { type = NavType.LongType })
        ) { entry ->
            val bookingId = entry.arguments?.getLong("bookingId") ?: 0L
            PlaceholderScreen(
                title = "Booking Detail",
                onBack = { navController.popBackStack() },
                actions = listOf(
                    "Reschedule" to { navController.navigate(Routes.book(1, bookingId)) },
                    "Cancel booking" to { navController.popBackStack() }
                )
            )
        }
        composable(Routes.SETTINGS) {
            PlaceholderScreen(title = "Settings")
        }
    }
}
