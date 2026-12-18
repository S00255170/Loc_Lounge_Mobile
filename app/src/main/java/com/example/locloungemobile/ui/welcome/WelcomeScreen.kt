package com.example.locloungemobile.ui.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.locloungemobile.ui.components.Crown
import com.example.locloungemobile.ui.components.isLandscape
import com.example.locloungemobile.ui.settings.SettingsViewModel
import com.example.locloungemobile.util.BookingUtils

@Composable
fun WelcomeScreen(viewModel: SettingsViewModel, onContinue: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val submit = {
        if (viewModel.saveDetails(name, phone)) onContinue() else showErrors = true
    }

    Surface(Modifier.fillMaxSize()) {
        if (isLandscape()) {
            // Logo on the left, form on the right
            Row(
                Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Logo(Modifier.weight(1f))
                Form(name, phone, showErrors, { name = it }, { phone = it }, submit,
                    Modifier.weight(1f).verticalScroll(rememberScrollState()))
            }
        } else {
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(48.dp)
            ) {
                Logo(Modifier.fillMaxWidth().padding(top = 32.dp))
                Form(name, phone, showErrors, { name = it }, { phone = it }, submit)
            }
        }
    }
}

@Composable
private fun Logo(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Crown(width = 72.dp)
        Text("LocLounge", style = MaterialTheme.typography.displaySmall.copy(fontFamily = MaterialTheme.typography.titleLarge.fontFamily), color = MaterialTheme.colorScheme.primary)
        Text("LOCS · FADES · MAINTENANCE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Book your seat at Manny's Loc Lounge.", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Form(
    name: String,
    phone: String,
    showErrors: Boolean,
    onName: (String) -> Unit,
    onPhone: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nameError = showErrors && !BookingUtils.isValidName(name)
    val phoneError = showErrors && !BookingUtils.isValidPhone(phone)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onName,
            label = { Text("Your name") },
            isError = nameError,
            supportingText = if (nameError) { { Text("Enter your name") } } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = onPhone,
            label = { Text("Phone number") },
            isError = phoneError,
            supportingText = if (phoneError) { { Text("Enter a valid phone number") } } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Saved on this phone only, so Manny knows who's booking.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Continue") }
    }
}
