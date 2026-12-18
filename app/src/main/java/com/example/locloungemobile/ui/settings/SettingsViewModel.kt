package com.example.locloungemobile.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.locloungemobile.data.ClientProfile
import com.example.locloungemobile.data.LocLoungeRepository
import com.example.locloungemobile.util.BookingUtils
import com.example.locloungemobile.worker.TidyUpWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Used by both Welcome (creates the profile) and Settings (edits it)
class SettingsViewModel(
    private val app: Application,
    private val repository: LocLoungeRepository
) : AndroidViewModel(app) {

    val profile: StateFlow<ClientProfile?> = repository.getProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Saves name and phone. Returns false if either is invalid. */
    fun saveDetails(name: String, phone: String): Boolean {
        if (!BookingUtils.isValidName(name) || !BookingUtils.isValidPhone(phone)) return false
        update { current ->
            current?.copy(name = name.trim(), phone = phone.trim())
                ?: ClientProfile(name = name.trim(), phone = phone.trim())
        }
        return true
    }

    fun setTheme(mode: String) = update { it?.copy(themeMode = mode) }

    fun setTidyUp(enabled: Boolean) {
        update { it?.copy(tidyUpEnabled = enabled) }
        if (enabled) TidyUpWorker.schedule(app) else TidyUpWorker.cancel(app)
    }

    fun setKeepPastMonths(months: Int) = update { it?.copy(keepPastMonths = months) }

    private fun update(change: (ClientProfile?) -> ClientProfile?) {
        // NonCancellable so the save finishes even if Welcome is closed straight away
        viewModelScope.launch {
            withContext(NonCancellable) {
                change(repository.getProfileOnce())?.let { repository.saveProfile(it) }
            }
        }
    }
}
