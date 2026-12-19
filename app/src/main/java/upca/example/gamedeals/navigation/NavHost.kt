package upca.example.gamedeals.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import upca.example.gamedeals.ui.auth.LoginViewModel
import upca.example.gamedeals.ui.auth.LoginView
import upca.example.gamedeals.ui.dealdetail.DealDetailView
import upca.example.gamedeals.ui.favorites.FavoritesViewModel
import upca.example.gamedeals.ui.favorites.FavoritesView
import upca.example.gamedeals.ui.home.DealsView
import upca.example.gamedeals.ui.home.DealsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: DealsViewModel,
    favoritesViewModel: FavoritesViewModel,
    modifier: Modifier = Modifier
) {
    val startDest = remember {
        if (FirebaseAuth.getInstance().currentUser == null) {
            Screen.Login.route
        } else {
            Screen.Home.route
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDest,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel()
            LoginView(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    favoritesViewModel.loadFavoritesForCurrentUser()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            DealsView(
                viewModel = viewModel,
                onDealClick = { dealId ->
                    navController.navigate(Screen.DealDetail.createRoute(dealId))
                }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesView(
                viewModel = favoritesViewModel,
                onDealClick = { dealId ->
                    navController.navigate(Screen.DealDetail.createRoute(dealId))
                }
            )
        }

        composable(
            route = Screen.DealDetail.route,
            arguments = listOf(navArgument("dealId") { type = NavType.StringType })
        ) { backStackEntry ->
            val dealsUiState by viewModel.uiState.collectAsState()
            val favoritesUiState by favoritesViewModel.uiState.collectAsState()
            val dealId = backStackEntry.arguments?.getString("dealId") ?: ""
            val deal = dealsUiState.deals.find { it.dealID == dealId }
                ?: favoritesUiState.favorites.find { it.dealID == dealId }
            DealDetailView(deal = deal)
        }
    }
}
