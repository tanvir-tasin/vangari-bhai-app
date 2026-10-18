package com.vangaribhai.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.vangaribhai.app.ui.viewmodel.ScrapPost
import com.vangaribhai.app.ui.viewmodel.UserRole
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    post: ScrapPost,
    role: UserRole,
    onDismiss: () -> Unit,
) {
    var commentDraft by rememberSaveable { mutableStateOf("") }
    var comments by rememberSaveable { mutableStateOf(listOf("Rahim • Is the material sorted already?", "Nabila • Yes, paper and carton are bundled separately.")) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101715),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${post.estimatedWeightKg} kg • ${post.fuzzyLocation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Text("Public comments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            comments.forEach { comment -> CommentBubble(comment) }
            VoiceNotePlayer()
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Write a public comment") },
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        if (commentDraft.isNotBlank()) {
                            comments = comments + "You • $commentDraft"
                            commentDraft = ""
                        }
                    },
                    enabled = commentDraft.isNotBlank(),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send comment", tint = Emerald)
                }
            }

            Text("Verified collector offers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            CollectorOfferCard(
                collector = "Green Route Traders",
                note = "I can collect today after 5 PM. I will bring a calibrated digital scale.",
                role = role,
                onAccept = onDismiss,
            )
            CollectorOfferCard(
                collector = "Shuvo Scrap Services",
                note = "Available tomorrow morning for a quick, building-gate pickup.",
                role = role,
                onAccept = onDismiss,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CommentBubble(comment: String) {
    Surface(color = ElevatedSurface, shape = RoundedCornerShape(12.dp)) {
        Text(comment, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun VoiceNotePlayer() {
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(color = TrustCyan.copy(alpha = 0.14f), shape = CircleShape) {
                IconButton(onClick = { isPlaying = !isPlaying }) {
                    Icon(
                        if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                        tint = TrustCyan,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Voice note from Green Route Traders", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(if (isPlaying) "Playing • 0:12 / 0:28" else "0:00 / 0:28", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("▁▃▅▂▆▃", color = TrustCyan)
        }
    }
}

@Composable
private fun CollectorOfferCard(
    collector: String,
    note: String,
    role: UserRole,
    onAccept: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = TrustCyan.copy(alpha = 0.14f), shape = CircleShape) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = "Admin Verified KYC", modifier = Modifier.padding(8.dp).size(20.dp), tint = TrustCyan)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(collector, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Admin Verified KYC ✓", style = MaterialTheme.typography.labelSmall, color = TrustCyan)
                }
                Text("★ 4.9", style = MaterialTheme.typography.labelLarge, color = Emerald, fontWeight = FontWeight.Bold)
            }
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (role == UserRole.SELLER) {
                Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Accept Collector & Lock Post")
                }
            } else {
                Text("Offer sent • seller can lock this post after acceptance", style = MaterialTheme.typography.labelSmall, color = TrustCyan)
            }
        }
    }
}
