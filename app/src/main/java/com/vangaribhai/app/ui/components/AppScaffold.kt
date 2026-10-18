package com.vangaribhai.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.viewmodel.MainUiState

enum class AppDestination(val route: String, val label: String, val icon: ImageVector) {
    TIMELINE("timeline", "Timeline", Icons.Outlined.Recycling),
    CAMPAIGNS("campaigns", "Campaigns", Icons.Outlined.Campaign),
    DEALS("deals", "Deals & Chat", Icons.Outlined.ChatBubbleOutline),
    PROFILE("profile", "Profile / KYC", Icons.Outlined.AccountCircle),
}

@Composable
fun VangariAppScaffold(
    uiState: MainUiState,
    currentRoute: String?,
    onNavigate: (AppDestination) -> Unit,
    onRoleSwitch: () -> Unit,
    onLanguageToggle: () -> Unit,
    onPostScrap: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                androidx.compose.foundation.layout.Column {
                    TopHeader(uiState.role, uiState.language, onRoleSwitch, onLanguageToggle)
                    ReferenceMarketRateTicker(uiState.marketRates)
                }
            }
        },
        bottomBar = {
            Surface(color = ElevatedSurface.copy(alpha = 0.94f)) {
                NavigationBar(containerColor = Color.Transparent) {
                    AppDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = { onNavigate(destination) },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Emerald.copy(alpha = 0.18f)),
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onPostScrap,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Post Scrap") },
                containerColor = Emerald,
                contentColor = Color(0xFF002113),
            )
        },
        floatingActionButtonPosition = FabPosition.Center,
        content = content,
    )
}
