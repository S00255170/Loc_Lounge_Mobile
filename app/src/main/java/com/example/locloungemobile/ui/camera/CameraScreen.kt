package com.example.locloungemobile.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.locloungemobile.ui.components.PhotoImage
import com.example.locloungemobile.ui.components.isLandscape

private val Warning = Color(0xFFF0A45C)
private val Good = Color(0xFF7FD19A)

@Composable
fun CameraScreen(viewModel: CameraViewModel, onClose: () -> Unit, onUsePhoto: (String) -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }
    LaunchedEffect(Unit) { if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA) }

    // Sensors only run while this screen is shown
    DisposableEffect(Unit) {
        viewModel.startSensors()
        onDispose { viewModel.stopSensors() }
    }

    val imageCapture = remember { ImageCapture.Builder().build() }

    val takePhoto = {
        val file = viewModel.newPhotoFile()
        imageCapture.takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) = viewModel.onPhotoSaved(file.absolutePath)
                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(context, "Could not save the photo", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Surface(color = Color.Black, contentColor = Color(0xFFF5EFE3), modifier = Modifier.fillMaxSize()) {
        val preview = @Composable { modifier: Modifier ->
            Box(modifier.background(Color(0xFF1F1D19))) {
                val photo = state.photoPath
                when {
                    photo != null -> PhotoImage(photo, "Captured photo", Modifier.fillMaxSize())
                    hasPermission -> CameraPreview(imageCapture, Modifier.fillMaxSize())
                    else -> Text("Camera permission is needed to take a photo.", Modifier.align(Alignment.Center).padding(24.dp))
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.safeDrawingPadding().padding(8.dp),
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.55f))
                ) { Icon(Icons.Filled.Close, contentDescription = "Close camera") }
                if (photo == null) {
                    SensorPanel(state, Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 64.dp, start = 16.dp, end = 16.dp))
                }
            }
        }
        val controls = @Composable { modifier: Modifier ->
            Controls(state, hasPermission, onCapture = takePhoto, onRetake = viewModel::retake, onUse = { state.photoPath?.let(onUsePhoto) }, modifier = modifier)
        }

        if (isLandscape()) {
            // Preview fills the screen, controls move to a side column
            Row(Modifier.fillMaxSize()) {
                preview(Modifier.weight(1f).fillMaxHeight())
                controls(Modifier.width(200.dp).fillMaxHeight().safeDrawingPadding())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                preview(Modifier.weight(1f).fillMaxWidth())
                controls(Modifier.fillMaxWidth().safeDrawingPadding())
            }
        }
    }
}

@Composable
private fun CameraPreview(imageCapture: ImageCapture, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
        }, ContextCompat.getMainExecutor(context))
        onDispose { providerFuture.get().unbindAll() }
    }
    AndroidView(factory = { previewView }, modifier = modifier)
}

@Composable
private fun SensorPanel(state: CameraUiState, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val lux = state.lux
        val lightText = when {
            !state.hasLightSensor -> "No light sensor on this phone"
            lux == null -> "Checking the light…"
            state.brightEnough -> "Good light: ${lux.toInt()} lux"
            else -> "Too dark: ${lux.toInt()} lux. Move near a window or turn on a light"
        }
        StatusChip(lightText, ok = state.brightEnough, tag = "light_status")
        if (state.hasLightSensor) {
            LinearProgressIndicator(
                progress = { ((lux ?: 0f) / (CameraViewModel.MIN_LUX * 4)).coerceIn(0f, 1f) },
                color = if (state.brightEnough) Good else Warning,
                trackColor = Color(0xFF3A352C),
                modifier = Modifier.fillMaxWidth()
            )
        }
        StatusChip(
            if (state.upright) "Upright: phone is held straight up" else "Hold the phone upright",
            ok = state.upright,
            tag = "upright_status"
        )
    }
}

@Composable
private fun StatusChip(text: String, ok: Boolean, tag: String) {
    Surface(
        color = Color.Black.copy(alpha = 0.7f),
        contentColor = Color(0xFFF5EFE3),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (ok) Good else Warning),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    ) {
        Text(text, Modifier.padding(horizontal = 14.dp, vertical = 10.dp), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Controls(
    state: CameraUiState,
    hasPermission: Boolean,
    onCapture: () -> Unit,
    onRetake: () -> Unit,
    onUse: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.padding(20.dp), contentAlignment = Alignment.Center) {
        if (state.photoPath == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledIconButton(
                    onClick = onCapture,
                    enabled = state.canCapture && hasPermission,
                    shape = CircleShape,
                    modifier = Modifier.size(76.dp).testTag("capture_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {}
                Text(
                    if (state.canCapture) "Tap to take the photo"
                    else "Capture unlocks when the light is good and the phone is upright",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5AB98)
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onRetake) { Text("Retake") }
                Button(onClick = onUse) { Text("Use photo") }
            }
        }
    }
}
