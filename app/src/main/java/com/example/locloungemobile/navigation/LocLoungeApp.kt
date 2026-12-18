package com.example.locloungemobile.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.locloungemobile.ui.screens.PlaceholderScreen

@Composable
fun LocLoungeApp(navController: NavHostController = rememberNavController()) {
    LocLoungeNavHost(navController)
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
