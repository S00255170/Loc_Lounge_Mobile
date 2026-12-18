package com.example.locloungemobile.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.data.ClientProfile
import com.example.locloungemobile.ui.components.isLandscape
import com.example.locloungemobile.util.BookingUtils

private val themeOptions = listOf(
    ClientProfile.THEME_SYSTEM to "System",
    ClientProfile.THEME_LIGHT to "Light",
    ClientProfile.THEME_DARK to "Dark"
)
private val keepOptions = listOf(1, 3, 6, 12)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }

    // Fill the fields once the profile loads
    LaunchedEffect(profile?.id) {
        profile?.let { if (name.isEmpty() && phone.isEmpty()) { name = it.name; phone = it.phone } }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Profile and settings") }) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (isLandscape()) 560.dp else 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Section("Your details") {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; saved = false },
                        label = { Text("Name") },
                        isError = showErrors && !BookingUtils.isValidName(name),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; saved = false },
                        label = { Text("Phone") },
                        isError = showErrors && !BookingUtils.isValidPhone(phone),
                        supportingText = if (showErrors && !BookingUtils.isValidPhone(phone)) {
                            { Text("Enter a valid phone number") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = {
                        saved = viewModel.saveDetails(name, phone)
                        showErrors = !saved
                    }) { Text(if (saved) "Saved" else "Save changes") }
                }

                Section("Appearance") {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        themeOptions.forEachIndexed { index, (mode, label) ->
                            SegmentedButton(
                                selected = (profile?.themeMode ?: ClientProfile.THEME_SYSTEM) == mode,
                                onClick = { viewModel.setTheme(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index, themeOptions.size)
                            ) { Text(label) }
                        }
                    }
                }

                Section("Booking history") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Daily tidy-up", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Moves finished bookings to Past",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile?.tidyUpEnabled ?: true,
                            onCheckedChange = viewModel::setTidyUp
                        )
                    }
                    KeepPastRow(profile?.keepPastMonths ?: 6, viewModel::setKeepPastMonths)
                }
            }
        }
    }
}

@Composable
private fun KeepPastRow(months: Int, onChange: (Int) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Delete past bookings after", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Box {
            OutlinedButton(onClick = { open = true }) { Text(monthsLabel(months)) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                keepOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(monthsLabel(option)) },
                        onClick = { onChange(option); open = false }
                    )
                }
            }
        }
    }
}

private fun monthsLabel(months: Int) = if (months == 1) "1 month" else "$months months"

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        content()
    }
}
