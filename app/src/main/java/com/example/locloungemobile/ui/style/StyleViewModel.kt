package com.example.locloungemobile.ui.style

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.locloungemobile.data.LocLoungeRepository
import com.example.locloungemobile.data.Service
import com.example.locloungemobile.util.StyleOptions
import com.example.locloungemobile.util.StyleRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class StyleUiState(
    val service: Service? = null,
    val options: StyleOptions? = null,
    val locStyle: String? = null,
    val cutStyle: String? = null,
    val photoPath: String? = null
) {
    val needsPhoto: Boolean get() = locStyle == StyleRules.CUSTOM || cutStyle == StyleRules.CUSTOM
    val canContinue: Boolean
        get() = options != null && StyleRules.isComplete(options, locStyle, cutStyle, photoPath)
}

// Style page between Service Detail and Book Appointment
class StyleViewModel(
    app: Application,
    private val savedStateHandle: SavedStateHandle,
    repository: LocLoungeRepository
) : AndroidViewModel(app) {

    private val serviceId: Long = savedStateHandle["serviceId"] ?: 0L
    private val locStyle = savedStateHandle.getStateFlow<String?>(KEY_LOC, null)
    private val cutStyle = savedStateHandle.getStateFlow<String?>(KEY_CUT, null)
    private val photoPath = savedStateHandle.getStateFlow<String?>(KEY_PHOTO, null)

    val uiState: StateFlow<StyleUiState> = combine(
        repository.getService(serviceId), locStyle, cutStyle, photoPath
    ) { service, loc, cut, photo ->
        StyleUiState(service, service?.let(StyleRules::optionsFor), loc, cut, photo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StyleUiState())

    fun selectLoc(style: String) { savedStateHandle[KEY_LOC] = style }
    fun selectCut(style: String) { savedStateHandle[KEY_CUT] = style }

    // Copies the picked picture into the app's own storage so it stays available
    fun onPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val path = withContext(Dispatchers.IO) {
                val dir = File(app.filesDir, "styles").apply { mkdirs() }
                val file = File(dir, "style_${System.currentTimeMillis()}.jpg")
                app.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { input.copyTo(it) }
                } ?: return@withContext null
                file.absolutePath
            }
            if (path != null) savedStateHandle[KEY_PHOTO] = path
        }
    }

    companion object {
        private const val KEY_LOC = "locStyle"
        private const val KEY_CUT = "cutStyle"
        private const val KEY_PHOTO = "stylePhoto"
    }
}
