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
import com.vangaribhai.app.ui.localized
import com.vangaribhai.app.ui.localizedFuzzyLocation
import com.vangaribhai.app.ui.localizedMaterial
import com.vangaribhai.app.ui.localizedPostTitle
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
                Text(localizedPostTitle(post.title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${post.estimatedWeightKg} ${localized("kg", "কেজি")} • ${localizedMaterial(post.material)} • ${localizedFuzzyLocation(post.fuzzyLocation)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(localized("Public comments", "পাবলিক মন্তব্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            post.comments.forEach { comment ->
                if (comment.isVoiceNote) VoiceNotePlayer(comment) else CommentRow(comment.author, comment.body)
            }
            localComments.forEach { CommentRow(localized("You", "আপনি"), it) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text(localized("Write a public comment", "একটি পাবলিক মন্তব্য লিখুন")) })
                IconButton(onClick = { if (draft.isNotBlank()) { localComments = localComments + draft; draft = "" } }, enabled = draft.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = localized("Send comment", "মন্তব্য পাঠান"), tint = Emerald)
                }
            }
            Text(localized("Verified Collector Pickup Offers", "যাচাইকৃত সংগ্রাহকের সংগ্রহ প্রস্তাব"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
                    Icon(if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = localized("Play voice note", "ভয়েস নোট চালান"), tint = TrustCyan)
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(localized("🎤 Voice Note • ${comment.author}", "🎤 ভয়েস নোট • ${comment.author}"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(if (playing) localized("Playing • 0:11 / 0:27", "চলছে • ০:১১ / ০:২৭") else localized("0:00 / 0:27", "০:০০ / ০:২৭"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Icon(Icons.Outlined.AccountCircle, contentDescription = localized("Collector headshot", "সংগ্রাহকের ছবি"), modifier = Modifier.padding(7.dp).size(30.dp), tint = TrustCyan)
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(collector.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = localized("Admin Verified KYC", "অ্যাডমিন যাচাইকৃত কেওয়াইসি"), modifier = Modifier.size(15.dp), tint = TrustCyan)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            if (collector.nidKycStatus == KycStatus.VERIFIED) localized("Admin Verified KYC ✓", "অ্যাডমিন যাচাইকৃত কেওয়াইসি ✓") else localized("Pending Admin Review", "অ্যাডমিন পর্যালোচনায় আছে"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (collector.nidKycStatus == KycStatus.VERIFIED) TrustCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Surface(color = Emerald.copy(alpha = 0.12f), contentColor = Emerald, shape = RoundedCornerShape(8.dp)) {
                Text(localized("★ ${collector.rating} • ${collector.completedPickups} Safe Pickups", "★ ${collector.rating} • ${collector.completedPickups}টি নিরাপদ সংগ্রহ"), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(offer.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(offer.pickupWindow, style = MaterialTheme.typography.labelMedium, color = TrustCyan)
                Text(localized("৳${offer.offeredAmount} offered", "প্রস্তাবিত ৳${offer.offeredAmount}"), style = MaterialTheme.typography.labelMedium, color = Emerald, fontWeight = FontWeight.Bold)
            }
            if (role == UserRole.SELLER && postState == PostState.AVAILABLE) {
                Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(localized("Accept Collector & Lock Post", "সংগ্রাহক গ্রহণ করে পোস্ট লক করুন"))
                }
            }
        }
    }
}
