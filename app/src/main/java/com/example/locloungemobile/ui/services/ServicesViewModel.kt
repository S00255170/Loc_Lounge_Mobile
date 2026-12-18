package com.example.locloungemobile.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locloungemobile.data.LocLoungeRepository
import com.example.locloungemobile.data.Service
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ServicesUiState(
    val clientName: String = "",
    val selectedCategory: String? = null,
    // Category name to its services, in price list order
    val groups: Map<String, List<Service>> = emptyMap()
)

class ServicesViewModel(private val repository: LocLoungeRepository) : ViewModel() {
    private val selectedCategory = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ServicesUiState> = combine(
        repository.getServices(),
        repository.getProfile(),
        selectedCategory
    ) { services, profile, category ->
        ServicesUiState(
            clientName = profile?.name.orEmpty(),
            selectedCategory = category,
            groups = services
                .filter { category == null || it.category == category }
                .groupBy { it.category }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ServicesUiState())

    fun selectCategory(category: String?) {
        selectedCategory.value = category
    }

    fun service(id: Long): Flow<Service?> = repository.getService(id)
}
