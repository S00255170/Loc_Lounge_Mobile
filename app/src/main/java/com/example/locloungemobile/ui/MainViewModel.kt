package com.example.locloungemobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locloungemobile.data.ClientProfile
import com.example.locloungemobile.data.LocLoungeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface StartState {
    data object Loading : StartState
    data class Ready(val profile: ClientProfile?) : StartState
}

// Decides the theme and whether to show Welcome on first launch
class MainViewModel(repository: LocLoungeRepository) : ViewModel() {
    val startState: StateFlow<StartState> = repository.getProfile()
        .map { StartState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StartState.Loading)
}
