package com.vangaribhai.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.CollectorProfile
import com.vangaribhai.app.ui.viewmodel.Comment
import com.vangaribhai.app.ui.viewmodel.KycStatus
import com.vangaribhai.app.ui.viewmodel.PickupOffer
import com.vangaribhai.app.ui.viewmodel.PostState
import com.vangaribhai.app.ui.viewmodel.ScrapPost
import com.vangaribhai.app.ui.viewmodel.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailBottomSheet(
    post: ScrapPost,
    collectors: List<CollectorProfile>,
    role: UserRole,
    onDismiss: () -> Unit,
    onAcceptOffer: (PickupOffer) -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    var localComments by rememberSaveable { mutableStateOf(emptyList<String>()) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF101715)) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${post.estimatedWeightKg} kg • ${post.material} • ${post.fuzzyLocation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Public comments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            post.comments.forEach { comment ->
                if (comment.isVoiceNote) VoiceNotePlayer(comment) else CommentRow(comment.author, comment.body)
            }
            localComments.forEach { CommentRow("You", it) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Write a public comment") })
                IconButton(onClick = { if (draft.isNotBlank()) { localComments = localComments + draft; draft = "" } }, enabled = draft.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send comment", tint = Emerald)
                }
            }
            Text("Verified Collector Pickup Offers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            post.pickupOffers.forEach { offer ->
                collectors.firstOrNull { it.id == offer.collectorId }?.let { collector ->
                    CollectorOfferCard(collector, offer, role, post.state, onAccept = { onAcceptOffer(offer) })
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CommentRow(author: String, body: String) {
    Surface(color = ElevatedSurface, shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(author, style = MaterialTheme.typography.labelMedium, color = TrustCyan, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun VoiceNotePlayer(comment: Comment) {
    var playing by rememberSaveable { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = TrustCyan.copy(alpha = 0.14f), shape = CircleShape) {
                IconButton(onClick = { playing = !playing }) {
                    Icon(if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = "Play voice note", tint = TrustCyan)
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("🎤 Voice Note • ${comment.author}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(if (playing) "Playing • 0:11 / 0:27" else "0:00 / 0:27", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("▁▃▆▂▅", color = TrustCyan)
        }
    }
}

@Composable
private fun CollectorOfferCard(
    collector: CollectorProfile,
    offer: PickupOffer,
    role: UserRole,
    postState: PostState,
    onAccept: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        border = BorderStroke(1.dp, TrustCyan.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = TrustCyan.copy(alpha = 0.14f), shape = CircleShape) {
                    Icon(Icons.Outlined.AccountCircle, contentDescription = "Collector headshot", modifier = Modifier.padding(7.dp).size(30.dp), tint = TrustCyan)
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(collector.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = "Admin Verified KYC", modifier = Modifier.size(15.dp), tint = TrustCyan)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            if (collector.nidKycStatus == KycStatus.VERIFIED) "Admin Verified KYC ✓" else "Pending Admin Review",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (collector.nidKycStatus == KycStatus.VERIFIED) TrustCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Surface(color = Emerald.copy(alpha = 0.12f), contentColor = Emerald, shape = RoundedCornerShape(8.dp)) {
                Text("★ ${collector.rating} • ${collector.completedPickups} Safe Pickups", modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(offer.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(offer.pickupWindow, style = MaterialTheme.typography.labelMedium, color = TrustCyan)
                Text("৳${offer.offeredAmount} offered", style = MaterialTheme.typography.labelMedium, color = Emerald, fontWeight = FontWeight.Bold)
            }
            if (role == UserRole.SELLER && postState == PostState.AVAILABLE) {
                Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Accept Collector & Lock Post")
                }
            }
        }
    }
}
