package com.example.locloungemobile.ui.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.ui.components.PhotoImage
import com.example.locloungemobile.util.BookingUtils

// Full screen version, used in portrait
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Long,
    viewModel: MyBookingsViewModel,
    onBack: () -> Unit,
    onReschedule: (serviceId: Long, bookingId: Long) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            BookingDetailContent(bookingId, viewModel, onReschedule, onCancelled = onBack)
        }
    }
}

// Shared content, also shown as the right pane of My Bookings in landscape
@Composable
fun BookingDetailContent(
    bookingId: Long,
    viewModel: MyBookingsViewModel,
    onReschedule: (serviceId: Long, bookingId: Long) -> Unit,
    onCancelled: () -> Unit
) {
    val flow = remember(bookingId) { viewModel.booking(bookingId) }
    val booking by flow.collectAsStateWithLifecycle(initialValue = null)
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    val b = booking ?: return

    val start = BookingUtils.toDateTime(b.startTime)
    val end = BookingUtils.toDateTime(b.endTime)
    val past = MyBookingsViewModel.isPast(b, System.currentTimeMillis())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (past) "PAST" else "UPCOMING", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(b.serviceName, style = MaterialTheme.typography.headlineMedium)
            b.style?.let { Text("Style: $it", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text(
                "${BookingUtils.formatLongDay(start.toLocalDate())}, ${BookingUtils.formatTime(start.toLocalTime())} to ${BookingUtils.formatTime(end.toLocalTime())}"
            )
            Text("from ${BookingUtils.formatPrice(b.priceEuro)}", color = MaterialTheme.colorScheme.primary)
        }
        if (b.notes.isNotBlank()) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Your notes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(b.notes)
                }
            }
        }
        b.stylePhotoPath?.let { path ->
            Text("Style you want", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PhotoImage(path, "Picture of the style you want", Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(14.dp)))
        }
        b.photoPath?.let { path ->
            Text("Your hair photo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PhotoImage(path, "Your hair photo", Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(14.dp)))
        }
        if (!past) {
            Text(
                "Moves to Past automatically after the appointment",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = { onReschedule(b.serviceId, b.id) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Reschedule")
            }
        }
        OutlinedButton(
            onClick = { confirmCancel = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) { Text(if (past) "Delete booking" else "Cancel booking") }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text(if (past) "Delete this booking?" else "Cancel this booking?") },
            text = { Text("${b.serviceName} on ${BookingUtils.formatDay(start.toLocalDate())} will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmCancel = false
                    viewModel.cancelBooking(b)
                    onCancelled()
                }) { Text(if (past) "Delete" else "Cancel booking") }
            },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Keep it") } }
        )
    }
}
