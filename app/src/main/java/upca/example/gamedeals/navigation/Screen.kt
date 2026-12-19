package upca.example.gamedeals.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Favorites : Screen("favorites")
    object Login : Screen("login")
    object DealDetail : Screen("deal/{dealId}") {
        fun createRoute(dealId: String) = "deal/${Uri.encode(dealId)}"
    }
}