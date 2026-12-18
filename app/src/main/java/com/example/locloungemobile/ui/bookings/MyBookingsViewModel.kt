package com.example.locloungemobile.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locloungemobile.data.Booking
import com.example.locloungemobile.data.BookingWithService
import com.example.locloungemobile.data.LocLoungeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class MyBookingsUiState(
    val upcoming: List<BookingWithService> = emptyList(),
    val past: List<BookingWithService> = emptyList()
)

class MyBookingsViewModel(private val repository: LocLoungeRepository) : ViewModel() {

    val uiState: StateFlow<MyBookingsUiState> = repository.getBookings()
        .map { all ->
            val now = System.currentTimeMillis()
            val (past, upcoming) = all.partition { isPast(it, now) }
            MyBookingsUiState(upcoming = upcoming, past = past.reversed())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyBookingsUiState())

    fun booking(id: Long): Flow<BookingWithService?> = repository.getBooking(id)

    // Cancelling deletes the booking and its photos
    fun cancelBooking(booking: BookingWithService) {
        // NonCancellable so the delete finishes even though the detail screen closes
        viewModelScope.launch {
            withContext(NonCancellable) {
                repository.deleteBooking(booking.id)
                booking.photoPath?.let { File(it).delete() }
                booking.stylePhotoPath?.let { File(it).delete() }
            }
        }
    }

    companion object {
        fun isPast(b: BookingWithService, now: Long): Boolean =
            b.status == Booking.STATUS_COMPLETED || b.endTime < now
    }
}
