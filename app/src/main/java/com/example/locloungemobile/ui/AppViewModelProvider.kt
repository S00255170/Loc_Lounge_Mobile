package com.example.locloungemobile.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.locloungemobile.LocLoungeApplication
import com.example.locloungemobile.ui.booking.BookingViewModel
import com.example.locloungemobile.ui.bookings.MyBookingsViewModel
import com.example.locloungemobile.ui.camera.CameraViewModel
import com.example.locloungemobile.ui.services.ServicesViewModel
import com.example.locloungemobile.ui.settings.SettingsViewModel
import com.example.locloungemobile.ui.style.StyleViewModel

// Builds every ViewModel with the shared repository
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { MainViewModel(app().repository) }
        initializer { ServicesViewModel(app().repository) }
        initializer { BookingViewModel(createSavedStateHandle(), app().repository) }
        initializer { MyBookingsViewModel(app().repository) }
        initializer { SettingsViewModel(app(), app().repository) }
        initializer { CameraViewModel(app()) }
        initializer { StyleViewModel(app(), createSavedStateHandle(), app().repository) }
    }
}

private fun CreationExtras.app(): LocLoungeApplication =
    this[APPLICATION_KEY] as LocLoungeApplication
