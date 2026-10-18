package com.vangaribhai.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vangaribhai.app.ui.components.AppDestination
import com.vangaribhai.app.ui.components.CampaignHeroCard
import com.vangaribhai.app.ui.components.VangariAppScaffold
import com.vangaribhai.app.ui.theme.Amber
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.Slate
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.CommunityCampaign
import com.vangaribhai.app.ui.viewmodel.MainViewModel
import com.vangaribhai.app.ui.viewmodel.PostState
import com.vangaribhai.app.ui.viewmodel.ScrapPost
import com.vangaribhai.app.ui.viewmodel.UserRole

private enum class TimelineFilter(val label: String) {
    ALL("All"), PAPER("Paper"), METALS("Metals"), EWASTE("E-Waste"), PLASTICS("Plastics")
}

@Composable
fun VangariBhaiApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var showCreatePost by rememberSaveable { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<ScrapPost?>(null) }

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
                TimelineScreen(uiState.posts, uiState.campaigns.firstOrNull(), uiState.role, { selectedPost = it }, { showCreatePost = true })
            }
            composable(AppDestination.CAMPAIGNS.route) { CampaignsScreen(uiState.campaigns, onPostScrap = { showCreatePost = true }) }
            composable(AppDestination.DEALS.route) {
                DealChatScreen(
                    post = uiState.posts.firstOrNull { it.state == PostState.RESERVED }
                        ?: uiState.posts.firstOrNull { it.id == "mirpur-iron" },
                    role = uiState.role,
                    onVerifyPin = viewModel::verifyHandoverPin,
                )
            }
            composable(AppDestination.PROFILE.route) { ProfileKYCView() }
        }
    }

    if (showCreatePost) CreatePostScreen(onDismiss = { showCreatePost = false })
    selectedPost?.let { PostDetailScreen(it, uiState.role, onDismiss = { selectedPost = null }) }
}

@Composable
private fun TimelineScreen(
    posts: List<ScrapPost>,
    campaign: CommunityCampaign?,
    role: UserRole,
    onPostSelected: (ScrapPost) -> Unit,
    onJoinAndPost: () -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(TimelineFilter.ALL) }
    var availableOnly by rememberSaveable { mutableStateOf(false) }
    val visiblePosts = posts.filter { post ->
        val categoryMatches = when (filter) {
            TimelineFilter.ALL -> true
            TimelineFilter.PAPER -> post.material.contains("paper", true)
            TimelineFilter.METALS -> post.material.contains("metal", true)
            TimelineFilter.EWASTE -> post.material.contains("e-waste", true)
            TimelineFilter.PLASTICS -> post.material.contains("plastic", true)
        }
        categoryMatches && (!availableOnly || post.state == PostState.AVAILABLE)
    }

    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        campaign?.let { item { CampaignHeroCard(it, onJoinAndPost) } }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nearby scrap", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text("Fuzzy locations protect each seller until a deal is reserved.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimelineFilter.entries.forEach { option ->
                        FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option.label) })
                    }
                    FilterChip(selected = availableOnly, onClick = { availableOnly = !availableOnly }, label = { Text("Available Only") })
                }
            }
        }
        if (visiblePosts.isEmpty()) item { Text("No matching scrap posts nearby.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(visiblePosts, key = { it.id }) { post -> ScrapPostCard(post, role, onOpen = { onPostSelected(post) }) }
    }
}

@Composable
private fun CampaignsScreen(campaigns: List<CommunityCampaign>, onPostScrap: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Community campaigns", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        items(campaigns, key = { it.id }) { CampaignHeroCard(it, onPostScrap) }
    }
}

@Composable
private fun ScrapPostCard(post: ScrapPost, role: UserRole, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(post.material.uppercase(), style = MaterialTheme.typography.labelSmall, color = Emerald, fontWeight = FontWeight.Bold)
                PostStateChip(post.state)
            }
            Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Surface(color = TrustCyan.copy(alpha = 0.12f), contentColor = TrustCyan, shape = RoundedCornerShape(8.dp)) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(post.fuzzyLocation, style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
                Text("${post.estimatedWeightKg} kg", style = MaterialTheme.typography.titleLarge, color = Emerald, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(post.postedAgo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(post.campaignHashtags.joinToString("  "), style = MaterialTheme.typography.labelMedium, color = TrustCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (role == UserRole.COLLECTOR && post.state == PostState.AVAILABLE) {
                Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) { Text("⚡ Send Pickup Offer") }
            } else if (role == UserRole.SELLER && post.state == PostState.AVAILABLE) {
                OutlinedButton(onClick = onOpen, modifier = Modifier.fillMaxWidth()) { Text("View collector offers") }
            }
        }
    }
}

@Composable
private fun PostStateChip(state: PostState) {
    val (label, color) = when (state) {
        PostState.AVAILABLE -> "AVAILABLE" to Emerald
        PostState.RESERVED -> "RESERVED" to Amber
        PostState.COLLECTED -> "COLLECTED" to Slate
    }
    Surface(color = color.copy(alpha = 0.14f), contentColor = color, shape = CircleShape) {
        Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
