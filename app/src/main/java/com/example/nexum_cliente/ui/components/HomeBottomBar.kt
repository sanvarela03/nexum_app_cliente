package com.example.nexum_cliente.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.nexum_cliente.ui.navigation.rutes.HomeRoutes
import com.example.nexum_cliente.ui.presenter.home.BottomNavigation

@Composable
fun HomeBottomBar(
    navigationItems: List<BottomNavigation>,
    currentDestination: NavDestination?,
    navigateTo: (HomeRoutes) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val barColor = if (isDark) Color.Black else MaterialTheme.colorScheme.surface

    NavigationBar(
        containerColor = barColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        modifier = Modifier
            .background(barColor)
            // Cambiado de safeDrawing a navigationBars para que NO suba con el teclado
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
            .height(70.dp),
    ) {
        navigationItems.forEach { navItem: BottomNavigation ->
            val selected = currentDestination?.hierarchy?.any {
                it.hasRoute(navItem.route::class)
            } == true

            NavigationBarItem(
                selected = selected,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                onClick = { navigateTo(navItem.route) },
                icon = {
                    val icon = if (selected) {
                        navItem.selectedIcon
                    } else {
                        navItem.unselectedIcon
                    }

                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            modifier = Modifier.size(30.dp),
                            contentDescription = ""
                        )
                    }
                },
                label = {
                    Text(
                        text = navItem.title,
                        maxLines = 1,
                        fontWeight = FontWeight.Light,
                        fontSize = 10.sp
                    )
                }
            )
        }
    }
}
