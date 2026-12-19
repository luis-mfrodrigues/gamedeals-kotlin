package upca.example.gamedeals

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import upca.example.gamedeals.ui.home.DealsViewModel
import upca.example.gamedeals.navigation.AppNavHost
import upca.example.gamedeals.ui.theme.GameDealsTheme
import android.content.Intent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import upca.example.gamedeals.ui.components.MyBottomBar
import upca.example.gamedeals.ui.components.MyTopBar
import upca.example.gamedeals.helpers.isBaseScreen
import upca.example.gamedeals.helpers.screenTitle
import upca.example.gamedeals.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import upca.example.gamedeals.ui.favorites.FavoritesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameDealsTheme {
                val navController = rememberNavController()
                val viewModel: DealsViewModel = viewModel()
                val favoritesViewModel: FavoritesViewModel = viewModel()
                val context = LocalContext.current

                val dealsUiState by viewModel.uiState.collectAsState()
                val favoritesUiState by favoritesViewModel.uiState.collectAsState()

                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val dealId = backStackEntry?.arguments?.getString("dealId")
                val currentDeal = dealId?.let { id ->
                    dealsUiState.deals.find { it.dealID == id }
                        ?: favoritesUiState.favorites.find { it.dealID == id }
                }

                val bookmarked = dealId != null && favoritesUiState.favorites.any { it.dealID == dealId }

                val showBars = currentRoute != null && currentRoute != Screen.Login.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (showBars) {
                            MyTopBar(
                                title = screenTitle(currentRoute),
                                isBaseScreen = isBaseScreen(currentRoute),
                                isBookmarked = bookmarked,
                                onBackClick = { navController.popBackStack() },
                                onShareClick = {
                                    dealId?.let { id ->
                                        val title = currentDeal?.title ?: "Promoção"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "$title: https://www.cheapshark.com/redirect?dealID=$id"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Partilhar"))
                                    }
                                },
                                onBookmarkClick = {
                                    currentDeal?.let { deal ->
                                        favoritesViewModel.toggleFavorite(deal)
                                    }
                                },
                                onLogoutClick = {
                                    FirebaseAuth.getInstance().signOut()
                                    favoritesViewModel.loadFavoritesForCurrentUser()
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (showBars) {
                            MyBottomBar(navController)
                        }
                    }
                ) { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        favoritesViewModel = favoritesViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
