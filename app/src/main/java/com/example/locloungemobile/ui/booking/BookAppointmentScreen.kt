package com.example.locloungemobile.ui.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.ui.components.PhotoImage
import com.example.locloungemobile.ui.components.isLandscape
import com.example.locloungemobile.util.BookingUtils
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookAppointmentScreen(
    viewModel: BookingViewModel,
    onCancel: () -> Unit,
    onAddPhoto: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    LaunchedEffect(saved) { if (saved) onSaved() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isReschedule) "Reschedule" else "Book appointment") },
                navigationIcon = {
                    IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Cancel") }
                }
            )
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(52.dp)) { Text("Cancel") }
                Button(
                    onClick = viewModel::confirm,
                    enabled = state.canConfirm,
                    modifier = Modifier.weight(2f).height(52.dp).testTag("confirm_button")
                ) {
                    val time = state.selectedTime
                    Text(if (time == null) "Pick a time" else "Confirm, ${BookingUtils.formatDay(state.selectedDate)} at ${BookingUtils.formatTime(time)}")
                }
            }
        }
    ) { padding ->
        if (isLandscape()) {
            // Date and slots on the left, notes and photo on the right
            Row(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DayPicker(state.days, state.selectedDate, viewModel::selectDate)
                    SlotPicker(state.slots, state.selectedTime, viewModel::selectTime)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ServiceSummary(state)
                    NotesField(state.notes, viewModel::updateNotes)
                    PhotoRow(state.photoPath, onAddPhoto)
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ServiceSummary(state)
                DayPicker(state.days, state.selectedDate, viewModel::selectDate)
                SlotPicker(state.slots, state.selectedTime, viewModel::selectTime)
                NotesField(state.notes, viewModel::updateNotes)
                PhotoRow(state.photoPath, onAddPhoto)
            }
        }
    }
}

@Composable
private fun ServiceSummary(state: BookingUiState) {
    val service = state.service ?: return
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(service.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(BookingUtils.formatDuration(service.durationMinutes), color = MaterialTheme.colorScheme.onSurfaceVariant)
                state.style?.let { Text("Style: $it", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Text("from ${BookingUtils.formatPrice(service.priceEuro)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DayPicker(days: List<LocalDate>, selected: LocalDate, onSelect: (LocalDate) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Day", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(days) { day ->
                FilterChip(
                    selected = day == selected,
                    onClick = { onSelect(day) },
                    label = { Text(BookingUtils.formatDay(day)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SlotPicker(slots: List<Slot>, selected: LocalTime?, onSelect: (LocalTime) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Free start times", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            slots.forEach { slot ->
                FilterChip(
                    selected = slot.time == selected,
                    onClick = { onSelect(slot.time) },
                    enabled = slot.free,
                    label = {
                        Text(
                            BookingUtils.formatTime(slot.time),
                            textDecoration = if (slot.free) null else TextDecoration.LineThrough
                        )
                    }
                )
            }
        }
        Text(
            "Crossed-out times are in the past or overlap one of your bookings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NotesField(notes: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = notes,
        onValueChange = onChange,
        label = { Text("Notes for Manny") },
        placeholder = { Text("e.g. last retwist 6 weeks ago") },
        minLines = 2,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PhotoRow(photoPath: String?, onAddPhoto: () -> Unit) {
    OutlinedCard(
        onClick = onAddPhoto,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (photoPath != null) {
                    PhotoImage(photoPath, contentDescription = "Your hair photo", modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column {
                Text(if (photoPath == null) "Add a photo of your hair" else "Retake photo", fontWeight = FontWeight.SemiBold)
                Text("Helps Manny prepare (optional)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
