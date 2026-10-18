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
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vangaribhai.app.MainUiState
import com.vangaribhai.app.MainViewModel
import com.vangaribhai.app.MarketRate
import com.vangaribhai.app.PostState
import com.vangaribhai.app.ScrapPost
import com.vangaribhai.app.UserRole
import com.vangaribhai.app.ui.theme.Amber
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.Slate
import com.vangaribhai.app.ui.theme.TrustCyan

private sealed class Destination(val route: String, val label: String, val icon: ImageVector) {
    data object Timeline : Destination("timeline", "Timeline", Icons.Outlined.Recycling)
    data object Campaigns : Destination("campaigns", "Campaigns", Icons.Outlined.Campaign)
    data object Deals : Destination("deals", "Deals", Icons.Outlined.ChatBubbleOutline)
    data object Profile : Destination("profile", "Profile", Icons.Outlined.AccountCircle)
}

private enum class TimelineFilter(val label: String) {
    ALL("All"), PAPER("Paper"), METALS("Metals"), EWASTE("E-Waste"), PLASTICS("Plastics")
}

private val bottomDestinations = listOf(Destination.Timeline, Destination.Campaigns, Destination.Deals, Destination.Profile)

@Composable
fun VangariBhaiApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var showCreatePost by rememberSaveable { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<ScrapPost?>(null) }

    Scaffold(
        topBar = { VangariTopBar(uiState, viewModel::switchRole, viewModel::toggleLanguage) },
        bottomBar = {
            VangariBottomBar(currentRoute) { destination ->
                navController.navigate(destination.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreatePost = true },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Post Scrap") },
                containerColor = Emerald,
                contentColor = Color(0xFF002113),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(innerPadding),
        ) {
            DailyMarketRateTicker(uiState.marketRates)
            NavHost(
                navController = navController,
                startDestination = Destination.Timeline.route,
                modifier = Modifier.weight(1f),
            ) {
                composable(Destination.Timeline.route) {
                    TimelineScreen(uiState.posts, uiState.role, onPostSelected = { selectedPost = it })
                }
                composable(Destination.Campaigns.route) {
                    PlaceholderScreen("Community Campaigns", "Join neighbourhood drives and link your scrap to a local impact goal.")
                }
                composable(Destination.Deals.route) {
                    DealChatScreen(
                        post = uiState.posts.firstOrNull { it.state == PostState.RESERVED }
                            ?: uiState.posts.firstOrNull { it.id == "mirpur-iron" },
                        role = uiState.role,
                        onVerifyPin = viewModel::verifyHandoverPin,
                    )
                }
                composable(Destination.Profile.route) {
                    ProfileKYCView()
                }
            }
        }
    }

    if (showCreatePost) CreatePostScreen(onDismiss = { showCreatePost = false })
    selectedPost?.let { post -> PostDetailScreen(post, uiState.role, onDismiss = { selectedPost = null }) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VangariTopBar(uiState: MainUiState, onRoleSwitch: () -> Unit, onLanguageToggle: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Vangari Bhai", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Dhanmondi, Dhaka", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        navigationIcon = {
            OutlinedButton(onClick = onRoleSwitch, modifier = Modifier.padding(start = 8.dp)) {
                Text(if (uiState.role == UserRole.SELLER) "SELLER" else "COLLECTOR", style = MaterialTheme.typography.labelSmall)
            }
        },
        actions = {
            OutlinedButton(onClick = onLanguageToggle, modifier = Modifier.padding(end = 8.dp)) {
                Text(if (uiState.usesBangla) "বাংলা" else "EN", style = MaterialTheme.typography.labelSmall)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun DailyMarketRateTicker(rates: List<MarketRate>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Sell, contentDescription = null, tint = Emerald, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("DAILY DHAKA RATES", style = MaterialTheme.typography.labelSmall, color = Emerald, fontWeight = FontWeight.Bold)
            rates.forEach { rate ->
                Spacer(Modifier.width(10.dp))
                Text("${rate.material} ৳${rate.takaPerKg}/kg", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(10.dp))
                Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun VangariBottomBar(currentRoute: String?, onDestinationSelected: (Destination) -> Unit) {
    NavigationBar(containerColor = ElevatedSurface) {
        bottomDestinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationSelected(destination) },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Emerald.copy(alpha = 0.2f)),
            )
        }
    }
}

@Composable
private fun TimelineScreen(posts: List<ScrapPost>, role: UserRole, onPostSelected: (ScrapPost) -> Unit) {
    var filter by rememberSaveable { mutableStateOf(TimelineFilter.ALL) }
    var availableOnly by rememberSaveable { mutableStateOf(false) }
    val visiblePosts = posts.filter { post ->
        val categoryMatches = when (filter) {
            TimelineFilter.ALL -> true
            TimelineFilter.PAPER -> post.material.contains("paper", ignoreCase = true)
            TimelineFilter.METALS -> post.material.contains("iron", ignoreCase = true) || post.material.contains("metal", ignoreCase = true)
            TimelineFilter.EWASTE -> post.material.contains("e-waste", ignoreCase = true)
            TimelineFilter.PLASTICS -> post.material.contains("plastic", ignoreCase = true)
        }
        categoryMatches && (!availableOnly || post.state == PostState.AVAILABLE)
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                    Text(fuzzyLocationTag(post), style = MaterialTheme.typography.labelSmall)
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

private fun fuzzyLocationTag(post: ScrapPost): String = when {
    post.fuzzyLocation.contains("Badda", ignoreCase = true) -> "Badda • ~800m"
    post.fuzzyLocation.contains("Mirpur", ignoreCase = true) -> "Mirpur • ~1 km"
    else -> "Dhanmondi • ~800m"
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

@Composable
private fun PlaceholderScreen(title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
