package com.example.locloungemobile.ui.bookings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.data.BookingWithService
import com.example.locloungemobile.ui.components.isLandscape
import com.example.locloungemobile.util.BookingUtils
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(
    viewModel: MyBookingsViewModel,
    onOpenBooking: (Long) -> Unit,
    onReschedule: (serviceId: Long, bookingId: Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    // In landscape the chosen booking is shown beside the list
    var selectedId by rememberSaveable { mutableLongStateOf(-1L) }
    val landscape = isLandscape()
    val list = if (tab == 0) state.upcoming else state.past

    Scaffold(topBar = { TopAppBar(title = { Text("My bookings") }) }) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.weight(1f)) {
                SecondaryTabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Upcoming (${state.upcoming.size})") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Past (${state.past.size})") })
                }
                if (list.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (tab == 0) "No upcoming bookings yet. Pick a service to book your seat."
                            else "No past bookings.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list, key = { it.id }) { booking ->
                            BookingCard(
                                booking,
                                highlighted = landscape && booking.id == selectedId,
                                onClick = { if (landscape) selectedId = booking.id else onOpenBooking(booking.id) }
                            )
                        }
                    }
                }
            }
            if (landscape) {
                VerticalDivider()
                Surface(Modifier.weight(1f).fillMaxHeight()) {
                    if (selectedId == -1L) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Select a booking to see the details", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        BookingDetailContent(
                            bookingId = selectedId,
                            viewModel = viewModel,
                            onReschedule = onReschedule,
                            onCancelled = { selectedId = -1L }
                        )
                    }
                }
            }
        }
    }
}

private val monthFormat = DateTimeFormatter.ofPattern("MMM")
private val weekdayFormat = DateTimeFormatter.ofPattern("EEE")

@Composable
private fun BookingCard(booking: BookingWithService, highlighted: Boolean, onClick: () -> Unit) {
    val start = BookingUtils.toDateTime(booking.startTime)
    val end = BookingUtils.toDateTime(booking.endTime)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = if (highlighted) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.width(56.dp)
            ) {
                Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(start.format(monthFormat).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(start.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge.copy(fontFamily = MaterialTheme.typography.bodyLarge.fontFamily))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(booking.serviceName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                booking.style?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Text(
                    "${start.format(weekdayFormat)} · ${BookingUtils.formatTime(start.toLocalTime())} to ${BookingUtils.formatTime(end.toLocalTime())}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val extra = if (booking.photoPath != null) " · photo attached" else ""
                Text("from ${BookingUtils.formatPrice(booking.priceEuro)}$extra", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
