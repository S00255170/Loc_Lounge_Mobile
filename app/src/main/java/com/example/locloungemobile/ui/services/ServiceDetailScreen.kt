package com.example.locloungemobile.ui.services

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.data.Service
import com.example.locloungemobile.ui.components.isLandscape
import com.example.locloungemobile.util.BookingUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceDetailScreen(
    serviceId: Long,
    viewModel: ServicesViewModel,
    onBack: () -> Unit,
    onBook: (Long) -> Unit
) {
    val flow = remember(serviceId) { viewModel.service(serviceId) }
    val service by flow.collectAsStateWithLifecycle(initialValue = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Service") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val s = service ?: return@Scaffold
        val bookButton = @Composable {
            Button(
                onClick = { onBook(s.id) },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Book this") }
        }
        if (isLandscape()) {
            // Text on the left, button panel on the right
            Row(
                Modifier.fillMaxSize().padding(padding).padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ServiceInfo(s, Modifier.weight(1f).verticalScroll(rememberScrollState()))
                Column(Modifier.weight(0.6f), verticalArrangement = Arrangement.Center) { bookButton() }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                ServiceInfo(s, Modifier.weight(1f).verticalScroll(rememberScrollState()))
                bookButton()
            }
        }
    }
}

@Composable
private fun ServiceInfo(service: Service, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                service.category.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(service.name, style = MaterialTheme.typography.headlineMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard("Price", "from ${BookingUtils.formatPrice(service.priceEuro)}", Modifier.weight(1f), gold = true)
            InfoCard("Takes about", BookingUtils.formatDuration(service.durationMinutes), Modifier.weight(1f))
        }
        Text(service.description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun InfoCard(label: String, value: String, modifier: Modifier = Modifier, gold: Boolean = false) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MaterialTheme.typography.bodyLarge.fontFamily, letterSpacing = MaterialTheme.typography.bodyLarge.letterSpacing),
                fontWeight = FontWeight.SemiBold,
                color = if (gold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
