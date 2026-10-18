package com.vangaribhai.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vangaribhai.app.ui.components.AppDestination
import com.vangaribhai.app.ui.components.CampaignHeroCard
import com.vangaribhai.app.ui.components.CreatePostBottomSheet
import com.vangaribhai.app.ui.components.DealChatScreen
import com.vangaribhai.app.ui.components.PostDetailBottomSheet
import com.vangaribhai.app.ui.components.ProfileKYCView
import com.vangaribhai.app.ui.components.TimelineFeed
import com.vangaribhai.app.ui.components.VangariAppScaffold
import com.vangaribhai.app.ui.viewmodel.MainViewModel
import com.vangaribhai.app.ui.viewmodel.PostState
import com.vangaribhai.app.ui.viewmodel.ScrapPost

@Composable
fun VangariBhaiApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var showCreatePost by rememberSaveable { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<ScrapPost?>(null) }
    var activeDealPostId by rememberSaveable { mutableStateOf<String?>(null) }

    CompositionLocalProvider(LocalAppLanguage provides uiState.language) {
    VangariAppScaffold(
        uiState = uiState,
        currentRoute = currentRoute,
        onNavigate = { destination ->
            navController.navigate(destination.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        onRoleSwitch = viewModel::switchRole,
        onLanguageToggle = viewModel::toggleLanguage,
        onPostScrap = { showCreatePost = true },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.TIMELINE.route,
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(innerPadding),
        ) {
            composable(AppDestination.TIMELINE.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    TimelineFeed(
                        posts = uiState.posts,
                        campaigns = uiState.campaigns,
                        role = uiState.role,
                        onPostSelected = { selectedPost = it },
                        onJoinAndPost = { showCreatePost = true },
                        modifier = Modifier.widthIn(max = 760.dp),
                    )
                }
            }
            composable(AppDestination.CAMPAIGNS.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 16.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    ) {
                        items(uiState.campaigns.size) { index ->
                            CampaignHeroCard(uiState.campaigns[index], onJoinAndPost = { showCreatePost = true })
                        }
                    }
                }
            }
            composable(AppDestination.DEALS.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    DealChatScreen(
                        post = uiState.posts.firstOrNull { it.id == activeDealPostId }
                            ?: uiState.posts.firstOrNull { it.state == PostState.RESERVED }
                            ?: uiState.posts.firstOrNull { it.id == "mirpur-iron" },
                        collectors = uiState.collectors,
                        role = uiState.role,
                        onVerifyPin = viewModel::verifyHandoverPin,
                        onCancelDeal = viewModel::cancelDeal,
                        modifier = Modifier.widthIn(max = 760.dp),
                    )
                }
            }
            composable(AppDestination.PROFILE.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    ProfileKYCView(
                        uiState.collectors.firstOrNull(),
                        onToggleKyc = viewModel::toggleCollectorKyc,
                        modifier = Modifier.widthIn(max = 760.dp),
                    )
                }
            }
        }
    }

    if (showCreatePost) CreatePostBottomSheet(uiState.campaigns, onDismiss = { showCreatePost = false })
    selectedPost?.let { post ->
        PostDetailBottomSheet(
            post = post,
            collectors = uiState.collectors,
            role = uiState.role,
            onDismiss = { selectedPost = null },
            onAcceptOffer = { offer ->
                viewModel.acceptCollectorOffer(post.id, offer.id)
                selectedPost = null
                activeDealPostId = post.id
                navController.navigate(AppDestination.DEALS.route) { launchSingleTop = true }
            },
        )
    }
    }
}
