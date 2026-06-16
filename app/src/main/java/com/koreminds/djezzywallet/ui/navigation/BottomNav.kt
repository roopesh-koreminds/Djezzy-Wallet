package com.koreminds.djezzywallet.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.koreminds.djezzywallet.ui.theme.DjezzyRed

data class NavItem(
    val screen: Screen,
    val label: String,
    val outlined: ImageVector,
    val filled: ImageVector
)

val BottomNavItems = listOf(
    NavItem(Screen.Home, "Accueil", Icons.Outlined.Home, Icons.Rounded.Home),
    NavItem(Screen.Cards, "Cartes", Icons.Outlined.CreditCard, Icons.Rounded.CreditCard),
    NavItem(Screen.Transactions, "Activité", Icons.Outlined.Receipt, Icons.Rounded.Receipt),
    NavItem(Screen.Profile, "Profil", Icons.Outlined.Person, Icons.Rounded.Person),
)

val BottomNavRoutes = BottomNavItems.map { it.screen.route }.toSet()

@Composable
fun DjezzyBottomBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar(tonalElevation = 0.dp) {
        BottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.filled else item.outlined,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DjezzyRed,
                    selectedTextColor = DjezzyRed,
                    indicatorColor = DjezzyRed.copy(alpha = 0.12f)
                )
            )
        }
    }
}
