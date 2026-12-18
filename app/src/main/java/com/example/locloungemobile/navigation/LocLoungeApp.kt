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
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locloungemobile.ui.AppViewModelProvider
import com.example.locloungemobile.ui.booking.BookAppointmentScreen
import com.example.locloungemobile.ui.booking.BookingViewModel
import com.example.locloungemobile.ui.bookings.BookingDetailScreen
import com.example.locloungemobile.ui.bookings.MyBookingsScreen
import com.example.locloungemobile.ui.camera.CameraScreen
import com.example.locloungemobile.ui.services.ServiceDetailScreen
import com.example.locloungemobile.ui.services.ServicesScreen
import com.example.locloungemobile.ui.settings.SettingsScreen
import com.example.locloungemobile.ui.style.StyleScreen
import com.example.locloungemobile.ui.welcome.WelcomeScreen

private data class TopLevel(val route: String, val label: String, val icon: ImageVector)

private val topLevel = listOf(
    TopLevel(Routes.SERVICES, "Services", Icons.AutoMirrored.Filled.List),
    TopLevel(Routes.MY_BOOKINGS, "My Bookings", Icons.Filled.DateRange),
    TopLevel(Routes.SETTINGS, "Settings", Icons.Filled.Person)
)

@Composable
fun LocLoungeApp(
    startDestination: String,
    navController: NavHostController = rememberNavController()
) {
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
            LocLoungeNavHost(navController, startDestination)
        }
    }
}

@Composable
private fun LocLoungeNavHost(navController: NavHostController, startDestination: String) {
    val factory = AppViewModelProvider.Factory
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                viewModel = viewModel(factory = factory),
                onContinue = {
                    navController.navigate(Routes.SERVICES) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.SERVICES) {
            ServicesScreen(
                viewModel = viewModel(factory = factory),
                onServiceClick = { navController.navigate(Routes.serviceDetail(it)) }
            )
        }
        composable(
            Routes.SERVICE_DETAIL,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType })
        ) { entry ->
            ServiceDetailScreen(
                serviceId = entry.arguments?.getLong("serviceId") ?: 0L,
                viewModel = viewModel(factory = factory),
                onBack = { navController.popBackStack() },
                onBook = { navController.navigate(Routes.style(it)) }
            )
        }
        composable(
            Routes.STYLE,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType })
        ) {
            StyleScreen(
                viewModel = viewModel(factory = factory),
                onBack = { navController.popBackStack() },
                onContinue = { serviceId, style, stylePhoto ->
                    navController.navigate(Routes.book(serviceId))
                    // Hand the chosen style to the booking form
                    navController.currentBackStackEntry?.savedStateHandle?.let {
                        it[BookingViewModel.KEY_STYLE] = style
                        it[BookingViewModel.KEY_STYLE_PHOTO] = stylePhoto
                    }
                },
                // Services without styles skip this page, and Back skips it too
                onSkip = { serviceId ->
                    navController.navigate(Routes.book(serviceId)) {
                        popUpTo(Routes.STYLE) { inclusive = true }
                    }
                }
            )
        }
        composable(
            Routes.BOOK,
            arguments = listOf(
                navArgument("serviceId") { type = NavType.LongType },
                navArgument("bookingId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) { entry ->
            val bookingViewModel: BookingViewModel = viewModel(factory = factory)
            // The style page and camera leave their results on this nav entry,
            // which is a different SavedStateHandle from the ViewModel's own
            LaunchedEffect(entry) {
                listOf(BookingViewModel.KEY_STYLE, BookingViewModel.KEY_STYLE_PHOTO, BookingViewModel.KEY_PHOTO).forEach { key ->
                    launch {
                        entry.savedStateHandle.getStateFlow<String?>(key, null).collect { value ->
                            if (value != null) bookingViewModel.receive(key, value)
                        }
                    }
                }
            }
            BookAppointmentScreen(
                viewModel = bookingViewModel,
                onCancel = { navController.popBackStack() },
                onAddPhoto = { navController.navigate(Routes.CAMERA) },
                onSaved = {
                    navController.navigate(Routes.MY_BOOKINGS) {
                        popUpTo(Routes.SERVICES)
                    }
                }
            )
        }
        composable(Routes.CAMERA) {
            CameraScreen(
                viewModel = viewModel(factory = factory),
                onClose = { navController.popBackStack() },
                onUsePhoto = { path ->
                    // Hand the photo back to Book Appointment
                    navController.previousBackStackEntry?.savedStateHandle?.set(BookingViewModel.KEY_PHOTO, path)
                    navController.popBackStack()
                }
            )
        }
        composable(Routes.MY_BOOKINGS) {
            MyBookingsScreen(
                viewModel = viewModel(factory = factory),
                onOpenBooking = { navController.navigate(Routes.bookingDetail(it)) },
                onReschedule = { serviceId, bookingId -> navController.navigate(Routes.book(serviceId, bookingId)) }
            )
        }
        composable(
            Routes.BOOKING_DETAIL,
            arguments = listOf(navArgument("bookingId") { type = NavType.LongType })
        ) { entry ->
            BookingDetailScreen(
                bookingId = entry.arguments?.getLong("bookingId") ?: 0L,
                viewModel = viewModel(factory = factory),
                onBack = { navController.popBackStack() },
                onReschedule = { serviceId, bookingId -> navController.navigate(Routes.book(serviceId, bookingId)) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(viewModel = viewModel(factory = factory))
        }
    }
}
