package com.vangaribhai.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.theme.Amber
import com.vangaribhai.app.ui.localized
import com.vangaribhai.app.ui.localizedFuzzyLocation
import com.vangaribhai.app.ui.localizedMaterial
import com.vangaribhai.app.ui.localizedPostedAgo
import com.vangaribhai.app.ui.localizedPostTitle
import com.vangaribhai.app.ui.localizedStatus
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.Slate
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.CommunityCampaign
import com.vangaribhai.app.ui.viewmodel.PostState
import com.vangaribhai.app.ui.viewmodel.ScrapPost
import com.vangaribhai.app.ui.viewmodel.UserRole

private enum class FeedCategory {
    ALL, PAPER, METALS, EWASTE, PLASTICS
}

@Composable
private fun FeedCategory.label(): String = when (this) {
    FeedCategory.ALL -> localized("All Scrap", "সব স্ক্র্যাপ")
    FeedCategory.PAPER -> localized("Paper & Books", "কাগজ ও বই")
    FeedCategory.METALS -> localized("Metals", "ধাতু")
    FeedCategory.EWASTE -> localized("E-Waste", "ই-বর্জ্য")
    FeedCategory.PLASTICS -> localized("Plastics", "প্লাস্টিক")
}

@Composable
fun TimelineFeed(
    posts: List<ScrapPost>,
    campaigns: List<CommunityCampaign>,
    role: UserRole,
    onPostSelected: (ScrapPost) -> Unit,
    onJoinAndPost: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var category by rememberSaveable { mutableStateOf(FeedCategory.ALL) }
    var campaignFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var availableOnly by rememberSaveable { mutableStateOf(false) }
    val visiblePosts = posts.filter { post ->
        val categoryMatches = when (category) {
            FeedCategory.ALL -> true
            FeedCategory.PAPER -> post.material.contains("paper", true)
            FeedCategory.METALS -> post.material.contains("metal", true)
            FeedCategory.EWASTE -> post.material.contains("e-waste", true)
            FeedCategory.PLASTICS -> post.material.contains("plastic", true)
        }
        categoryMatches && (campaignFilter == null || campaignFilter in post.campaignHashtags) &&
            (!availableOnly || post.state == PostState.AVAILABLE)
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        campaigns.firstOrNull()?.let { campaign ->
            item(key = "campaign-hero") {
                CampaignHeroCard(campaign, onJoinAndPost)
            }
        }
        item(key = "feed-title") {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(localized("Nearby scrap", "কাছাকাছি স্ক্র্যাপ"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(localized("Public posts only show an approximate neighborhood.", "সবার জন্য শুধু আনুমানিক এলাকা দেখানো হয়।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item(key = "filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FeedCategory.entries, key = { it.name }) { option ->
                    FilterChip(selected = category == option, onClick = { category = option }, label = { Text(option.label()) })
                }
                items(campaigns, key = { it.id }) { campaign ->
                    FilterChip(
                        selected = campaignFilter == campaign.hashtag,
                        onClick = { campaignFilter = if (campaignFilter == campaign.hashtag) null else campaign.hashtag },
                        label = { Text(campaign.hashtag) },
                    )
                }
                item {
                    Surface(color = if (availableOnly) Emerald.copy(alpha = 0.16f) else ElevatedSurface, shape = RoundedCornerShape(20.dp)) {
                        Row(modifier = Modifier.padding(start = 10.dp, end = 3.dp, top = 2.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(localized("🟢 Available Only", "🟢 শুধু সহজলভ্য"), style = MaterialTheme.typography.labelMedium)
                            Switch(checked = availableOnly, onCheckedChange = { availableOnly = it }, modifier = Modifier.size(width = 42.dp, height = 28.dp))
                        }
                    }
                }
            }
        }
        if (visiblePosts.isEmpty()) {
            item { Text(localized("No matching scrap posts nearby.", "কাছাকাছি মিলে এমন কোনো স্ক্র্যাপ পোস্ট নেই।"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(visiblePosts, key = { it.id }) { post ->
            TimelinePostCard(post, role, onClick = { onPostSelected(post) })
        }
    }
}

@Composable
private fun TimelinePostCard(post: ScrapPost, role: UserRole, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Emerald.copy(alpha = 0.15f), shape = CircleShape) {
                    Text(post.sellerName.take(1), modifier = Modifier.padding(10.dp), color = Emerald, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.sellerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(localizedPostedAgo(post.postedAgo), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusBadge(post.state)
            }
            Text(localizedPostTitle(post.title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Surface(color = TrustCyan.copy(alpha = 0.12f), contentColor = TrustCyan, shape = RoundedCornerShape(8.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("📍 ${localizedFuzzyLocation(post.fuzzyLocation)}", style = MaterialTheme.typography.labelSmall)
                    }
                }
                post.campaignHashtags.firstOrNull()?.let { tag ->
                    Surface(color = Emerald.copy(alpha = 0.1f), contentColor = Emerald, shape = RoundedCornerShape(8.dp)) {
                        Text(tag, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Surface(color = Color.White.copy(alpha = 0.045f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    "${post.estimatedWeightKg} ${localized("kg", "কেজি")}  •  ${localizedMaterial(post.material)}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                )
            }
            CompactPhotoGrid()
            if (role == UserRole.COLLECTOR && post.state == PostState.AVAILABLE) {
                Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(localized("⚡ Send Pickup Offer", "⚡ সংগ্রহের প্রস্তাব পাঠান")) }
            } else if (role == UserRole.SELLER) {
                Surface(color = TrustCyan.copy(alpha = 0.1f), contentColor = TrustCyan, shape = RoundedCornerShape(10.dp)) {
                    Text(localized("${post.pickupOffers.size} incoming Collector Offers", "${post.pickupOffers.size}টি সংগ্রাহকের প্রস্তাব এসেছে"), modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CompactPhotoGrid() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(Color(0xFF20312D), Color(0xFF28342F), Color(0xFF1C3833)).forEachIndexed { index, color ->
            Box(
                modifier = Modifier.weight(1f).aspectRatio(1.45f).background(color, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (index == 1) Icons.Outlined.Recycling else Icons.Outlined.Image, contentDescription = localized("Scrap photo preview", "স্ক্র্যাপ ছবির প্রিভিউ"), tint = Emerald.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun StatusBadge(state: PostState) {
    val (label, color) = when (state) {
        PostState.AVAILABLE -> localizedStatus(state) to Emerald
        PostState.RESERVED -> localizedStatus(state) to Amber
        PostState.COLLECTED -> localizedStatus(state) to Slate
    }
    Surface(color = color.copy(alpha = 0.14f), contentColor = color, shape = RoundedCornerShape(20.dp)) {
        Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
