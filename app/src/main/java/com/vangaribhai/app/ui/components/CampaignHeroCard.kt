package com.vangaribhai.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.Mint
import com.vangaribhai.app.ui.theme.Obsidian
import com.vangaribhai.app.ui.viewmodel.CommunityCampaign

/** The Box background is intentionally isolated so a Sceneview/GLTF layer can be added later. */
@Composable
fun CampaignHeroCard(campaign: CommunityCampaign, onJoinAndPost: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF063F31), Color(0xFF111917), Color(0xFF073F35))))
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(campaign.hashtag, style = MaterialTheme.typography.labelMedium, color = Mint, fontWeight = FontWeight.Bold)
            Text(campaign.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(campaign.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD8E8E1))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Groups, contentDescription = null, tint = Emerald)
                Spacer(Modifier.width(5.dp))
                Text("+${campaign.participantCount} Households Joined", style = MaterialTheme.typography.labelMedium, color = Mint)
                Spacer(Modifier.weight(1f))
                Text(campaign.countdownLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBBD4C9))
            }
            Button(onClick = onJoinAndPost) {
                Text("Join & Post Scrap")
                Spacer(Modifier.width(5.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null)
            }
        }
    }
}
