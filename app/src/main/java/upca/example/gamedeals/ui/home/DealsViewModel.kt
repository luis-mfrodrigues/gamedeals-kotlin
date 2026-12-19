package upca.example.gamedeals.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import upca.example.gamedeals.data.DealsApi
import upca.example.gamedeals.models.Deal

data class DealsUiState(
    val deals: List<Deal> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class DealsViewModel : ViewModel() {

    private val api = DealsApi()

    private val _uiState = MutableStateFlow(DealsUiState(isLoading = true))
    val uiState: StateFlow<DealsUiState> = _uiState.asStateFlow()

    init {
        loadDeals()
    }

    fun loadDeals() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        api.getDeals(
            onSuccess = { deals ->
                _uiState.update {
                    it.copy(
                        deals = deals,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            },
            onError = { message ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                }
            }
        )
    }
}