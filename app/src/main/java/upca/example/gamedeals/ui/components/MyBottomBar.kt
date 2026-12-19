package upca.example.gamedeals.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import upca.example.gamedeals.navigation.Screen

private data class BottomItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

@Composable
fun MyBottomBar(navController: NavHostController) {
    val items = listOf(
        BottomItem(Screen.Home, "Promoções", Icons.Default.Home),
        BottomItem(Screen.Favorites, "Favoritos", Icons.Default.Favorite)
    )

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Mantém a seleção certa quando voltas atrás com o botão do sistema
    LaunchedEffect(currentRoute) {
        val index = items.indexOfFirst { it.screen.route == currentRoute }
        if (index != -1) selectedIndex = index
    }

    NavigationBar {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    if (currentRoute == item.screen.route) return@NavigationBarItem
                    selectedIndex = index
                    navController.navigate(item.screen.route) {
                        popUpTo(Screen.Home.route)
                        launchSingleTop = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}