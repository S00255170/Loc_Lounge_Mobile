package com.example.locloungemobile.ui.style

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.ui.components.PhotoImage
import com.example.locloungemobile.ui.components.isLandscape
import com.example.locloungemobile.util.StyleRules

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleScreen(
    viewModel: StyleViewModel,
    onBack: () -> Unit,
    // style text and custom picture path, both may be null
    onContinue: (serviceId: Long, style: String?, stylePhoto: String?) -> Unit,
    onSkip: (serviceId: Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::onPhotoPicked)
    }

    // Services without styles go straight on to booking
    LaunchedEffect(state.options) {
        val service = state.service
        if (service != null && state.options?.needsStylePage == false) onSkip(service.id)
    }
    val options = state.options ?: return
    if (!options.needsStylePage) return
    val service = state.service ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose a style") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val loc = state.locStyle?.takeIf { it != StyleRules.NO_STYLE }
                    onContinue(service.id, StyleRules.describe(loc, state.cutStyle), state.photoPath.takeIf { state.needsPhoto })
                },
                enabled = state.canContinue,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(52.dp)
            ) { Text("Continue") }
        }
    ) { padding ->
        val columns = @Composable { modifier: Modifier ->
            if (options.locStyle) {
                StyleGroup("Loc style", StyleRules.locChoices(options), state.locStyle, viewModel::selectLoc, modifier)
            }
            if (options.cutStyle) {
                StyleGroup("Haircut", StyleRules.cutStyles, state.cutStyle, viewModel::selectCut, modifier)
            }
        }
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(service.name, style = MaterialTheme.typography.headlineSmall)
            if (isLandscape() && options.locStyle && options.cutStyle) {
                // Loc and haircut choices side by side
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) { columns(Modifier.weight(1f)) }
            } else {
                columns(Modifier)
            }
            if (state.needsPhoto) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Upload a picture of the style you want",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.photoPath?.let {
                        PhotoImage(it, "Custom style picture", Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(14.dp)))
                    }
                    OutlinedButton(onClick = {
                        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text(if (state.photoPath == null) "Upload picture" else "Choose a different picture") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StyleGroup(
    title: String,
    choices: List<String>,
    selected: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEach { choice ->
                FilterChip(selected = choice == selected, onClick = { onSelect(choice) }, label = { Text(choice) })
            }
        }
    }
}
