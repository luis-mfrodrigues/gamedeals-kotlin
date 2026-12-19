package upca.example.gamedeals.ui.favorites

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import upca.example.gamedeals.models.Deal

data class FavoritesUiState(
    val favorites: List<Deal> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FavoritesViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private var listenerRegistration: ListenerRegistration? = null

    init {
        loadFavoritesForCurrentUser()
    }

    fun loadFavoritesForCurrentUser() {
        listenerRegistration?.remove()

        val user = auth.currentUser
        if (user == null) {
            _uiState.value = FavoritesUiState()
            return
        }

        _uiState.update { it.copy(favorites = emptyList(), isLoading = true, errorMessage = null) }

        listenerRegistration = db.collection("users")
            .document(user.uid)
            .collection("favorites")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FavoritesViewModel", "Erro ao carregar favoritos", error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Erro ao carregar favoritos."
                        )
                    }
                    return@addSnapshotListener
                }

                val deals = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Deal::class.java)
                } ?: emptyList()

                _uiState.update {
                    it.copy(
                        favorites = deals,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
    }

    fun isFavorite(dealId: String): Boolean {
        return _uiState.value.favorites.any { it.dealID == dealId }
    }

    fun toggleFavorite(deal: Deal) {
        val user = auth.currentUser ?: return
        val docId = deal.dealID.replace("/", "%2F")
        if (docId.isBlank()) return

        val docRef = db.collection("users")
            .document(user.uid)
            .collection("favorites")
            .document(docId)

        if (isFavorite(deal.dealID)) {
            docRef.delete().addOnFailureListener { e ->
                Log.e("FavoritesViewModel", "Erro ao remover favorito", e)
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Erro ao remover favorito.")
                }
            }
        } else {
            val dealMap = mapOf(
                "dealID" to deal.dealID,
                "title" to deal.title,
                "salePrice" to deal.salePrice,
                "normalPrice" to deal.normalPrice,
                "savings" to deal.savings,
                "thumb" to deal.thumb,
                "userId" to user.uid
            )
            docRef.set(dealMap).addOnFailureListener { e ->
                Log.e("FavoritesViewModel", "Erro ao guardar favorito", e)
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Erro ao guardar favorito.")
                }
            }
        }
    }

    override fun onCleared() {
        listenerRegistration?.remove()
    }
}
