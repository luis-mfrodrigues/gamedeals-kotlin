package upca.example.gamedeals.ui.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isRegistering: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun updateEmail(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, errorMessage = null) }
    }

    fun updatePassword(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun toggleMode() {
        _uiState.update { it.copy(isRegistering = !it.isRegistering, errorMessage = null) }
    }

    fun authenticate(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val trimmedEmail = currentState.email.trim()
        if (trimmedEmail.isBlank() || currentState.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, preencha todos os campos.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        if (currentState.isRegistering) {
            auth.createUserWithEmailAndPassword(trimmedEmail, currentState.password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _uiState.update { it.copy(isLoading = false) }
                        onSuccess()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = task.exception?.localizedMessage ?: "Erro ao registar."
                            )
                        }
                    }
                }
        } else {
            auth.signInWithEmailAndPassword(trimmedEmail, currentState.password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _uiState.update { it.copy(isLoading = false) }
                        onSuccess()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = task.exception?.localizedMessage ?: "Erro ao iniciar sessão."
                            )
                        }
                    }
                }
        }
    }
}
