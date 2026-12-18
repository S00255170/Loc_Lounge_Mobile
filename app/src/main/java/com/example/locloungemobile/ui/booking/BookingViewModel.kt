package com.example.locloungemobile.ui.booking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locloungemobile.data.Booking
import com.example.locloungemobile.data.LocLoungeRepository
import com.example.locloungemobile.data.Service
import com.example.locloungemobile.util.BookingUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class Slot(val time: LocalTime, val free: Boolean)

private data class FormValues(val minute: Int, val notes: String, val photo: String?, val style: String?)

data class BookingUiState(
    val service: Service? = null,
    val days: List<LocalDate> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val slots: List<Slot> = emptyList(),
    val selectedTime: LocalTime? = null,
    val notes: String = "",
    val photoPath: String? = null,
    val style: String? = null,
    val isReschedule: Boolean = false
) {
    val canConfirm: Boolean
        get() = service != null && selectedTime != null && slots.any { it.time == selectedTime && it.free }
}

/**
 * Book Appointment form. The form values live in SavedStateHandle so they
 * survive rotation, and the camera screen hands the photo back through it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BookingViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: LocLoungeRepository
) : ViewModel() {

    private val serviceId: Long = savedStateHandle["serviceId"] ?: 0L
    private val bookingId: Long = savedStateHandle["bookingId"] ?: -1L
    private val days = BookingUtils.openDays(LocalDate.now())

    private val selectedDay = savedStateHandle.getStateFlow(KEY_DAY, days.first().toEpochDay())
    private val selectedMinute = savedStateHandle.getStateFlow(KEY_MINUTE, -1)
    private val notes = savedStateHandle.getStateFlow(KEY_NOTES, "")
    private val photoPath = savedStateHandle.getStateFlow<String?>(KEY_PHOTO, null)
    // Set by the style page, or loaded from the booking when rescheduling
    private val style = savedStateHandle.getStateFlow<String?>(KEY_STYLE, null)

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    private val service = repository.getService(serviceId)
    private val dayBookings = selectedDay.flatMapLatest { day ->
        val date = LocalDate.ofEpochDay(day)
        repository.getBookingsForDay(
            BookingUtils.toMillis(date, LocalTime.MIN),
            BookingUtils.toMillis(date.plusDays(1), LocalTime.MIN)
        )
    }
    private val form = combine(selectedMinute, notes, photoPath, style) { minute, n, photo, st -> FormValues(minute, n, photo, st) }

    val uiState: StateFlow<BookingUiState> = combine(service, selectedDay, dayBookings, form) { s, day, bookings, (minute, n, photo, st) ->
        val date = LocalDate.ofEpochDay(day)
        val now = System.currentTimeMillis()
        val slots = s?.let { svc ->
            BookingUtils.slotTimes(svc.durationMinutes).map { time ->
                Slot(time, BookingUtils.isSlotFree(date, time, svc.durationMinutes, bookings, now, bookingId))
            }
        }.orEmpty()
        BookingUiState(
            service = s,
            days = days,
            selectedDate = date,
            slots = slots,
            selectedTime = if (minute >= 0) LocalTime.of(minute / 60, minute % 60) else null,
            notes = n,
            photoPath = photo,
            style = st,
            isReschedule = bookingId != -1L
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookingUiState(days = days))

    init {
        // When rescheduling, fill the form from the saved booking once
        if (bookingId != -1L && savedStateHandle.get<Boolean>(KEY_LOADED) != true) {
            viewModelScope.launch {
                repository.getBookingOnce(bookingId)?.let { b ->
                    val start = BookingUtils.toDateTime(b.startTime)
                    savedStateHandle[KEY_DAY] = start.toLocalDate().toEpochDay()
                    savedStateHandle[KEY_MINUTE] = start.hour * 60 + start.minute
                    savedStateHandle[KEY_NOTES] = b.notes
                    savedStateHandle[KEY_PHOTO] = b.photoPath
                    savedStateHandle[KEY_STYLE] = b.style
                    savedStateHandle[KEY_STYLE_PHOTO] = b.stylePhotoPath
                }
                savedStateHandle[KEY_LOADED] = true
            }
        }
    }

    fun selectDate(date: LocalDate) {
        savedStateHandle[KEY_DAY] = date.toEpochDay()
        savedStateHandle[KEY_MINUTE] = -1
    }

    fun selectTime(time: LocalTime) {
        savedStateHandle[KEY_MINUTE] = time.hour * 60 + time.minute
    }

    fun updateNotes(text: String) {
        savedStateHandle[KEY_NOTES] = text
    }

    // Takes the style or photo that the style page or camera left on the nav entry
    fun receive(key: String, value: String) {
        savedStateHandle[key] = value
    }

    fun confirm() {
        val state = uiState.value
        val svc = state.service ?: return
        val time = state.selectedTime ?: return
        if (!state.canConfirm) return
        val start = BookingUtils.toMillis(state.selectedDate, time)
        val end = start + svc.durationMinutes * 60_000L
        viewModelScope.launch {
            if (bookingId == -1L) {
                repository.addBooking(
                    Booking(serviceId = svc.id, startTime = start, endTime = end,
                        notes = state.notes.trim(), photoPath = state.photoPath,
                        style = state.style, stylePhotoPath = savedStateHandle[KEY_STYLE_PHOTO])
                )
            } else {
                repository.getBookingOnce(bookingId)?.let {
                    repository.updateBooking(
                        it.copy(startTime = start, endTime = end, notes = state.notes.trim(),
                            photoPath = state.photoPath, status = Booking.STATUS_UPCOMING)
                    )
                }
            }
            _saved.value = true
        }
    }

    companion object {
        // The camera screen writes the photo path to this key
        const val KEY_PHOTO = "photoPath"
        // The style page writes the chosen style and custom picture to these
        const val KEY_STYLE = "style"
        const val KEY_STYLE_PHOTO = "stylePhoto"
        private const val KEY_DAY = "day"
        private const val KEY_MINUTE = "minute"
        private const val KEY_NOTES = "notes"
        private const val KEY_LOADED = "loaded"
    }
}
