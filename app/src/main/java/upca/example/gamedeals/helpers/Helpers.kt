package upca.example.gamedeals.helpers

import upca.example.gamedeals.navigation.Screen

fun isBaseScreen(route: String?): Boolean {
    return route == Screen.Home.route || route == Screen.Favorites.route
}

fun screenTitle(route: String?): String {
    return when (route) {
        Screen.Home.route -> "Promoções"
        Screen.Favorites.route -> "Favoritos"
        Screen.Login.route -> "Autenticação"
        Screen.DealDetail.route -> "Detalhe"
        else -> "GameDeals"
    }
}