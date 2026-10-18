package com.vangaribhai.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.LocalAppLanguage
import com.vangaribhai.app.ui.localized
import com.vangaribhai.app.ui.localizedStatus
import com.vangaribhai.app.ui.theme.Amber
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.Slate
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.CollectorProfile
import com.vangaribhai.app.ui.viewmodel.PostState
import com.vangaribhai.app.ui.viewmodel.ScrapPost
import com.vangaribhai.app.ui.viewmodel.UserRole
import kotlinx.coroutines.delay

private data class ChatMessage(val author: String, val body: String, val mine: Boolean, val voice: Boolean = false)

@Composable
fun DealChatScreen(
    post: ScrapPost?,
    collectors: List<CollectorProfile>,
    role: UserRole,
    onVerifyPin: (String, String) -> Boolean,
    onCancelDeal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (post == null) {
        EmptyDealState()
        return
    }
    val collector = collectors.firstOrNull { profile -> post.pickupOffers.any { it.isAccepted && it.collectorId == profile.id } }
    if (collector == null) {
        EmptyDealState()
        return
    }
    var addressRevealed by rememberSaveable(post.id) { mutableStateOf(false) }
    var pinEntry by rememberSaveable(post.id) { mutableStateOf("") }
    var celebration by rememberSaveable(post.id) { mutableStateOf(false) }
    var draft by rememberSaveable(post.id) { mutableStateOf("") }
    val viewerName = localized("You", "আপনি")
    val starterMessages = listOf(
        ChatMessage(collector.name, localized("Assalamu Alaikum. I will reach the gate in about 12 minutes with the digital scale.", "আসসালামু আলাইকুম। ডিজিটাল স্কেল নিয়ে প্রায় ১২ মিনিটের মধ্যে গেটে পৌঁছাব।"), false),
        ChatMessage(viewerName, localized("The bundles are ready downstairs. Please call when you arrive.", "বান্ডিলগুলো নিচে প্রস্তুত। পৌঁছালে কল দেবেন।"), true),
        ChatMessage(collector.name, localized("10 second location update", "১০ সেকেন্ডের অবস্থান আপডেট"), false, voice = true),
    )
    var messages by remember(post.id, LocalAppLanguage.current) {
        mutableStateOf(starterMessages)
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PinnedDealSecurityCard(
            post = post,
            collector = collector,
            role = role,
            addressRevealed = addressRevealed,
            onRevealAddress = { addressRevealed = true },
            pinEntry = pinEntry,
            onPinEntryChange = { pinEntry = it.filter(Char::isDigit).take(4) },
            onVerify = {
                if (onVerifyPin(post.id, pinEntry)) celebration = true
            },
            onCancel = { onCancelDeal(post.id) },
        )
        if (celebration || post.state == PostState.COLLECTED) {
            Surface(color = Emerald.copy(alpha = 0.16f), contentColor = Emerald, shape = RoundedCornerShape(14.dp)) {
                Text(localized("🎉 Handover verified! Post marked COLLECTED and ${collector.name}'s safe pickup count increased.", "🎉 হস্তান্তর যাচাই হয়েছে! পোস্টটি সংগৃহীত হয়েছে এবং ${collector.name}-এর নিরাপদ সংগ্রহ বেড়েছে।"), modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(localized("Secure deal chat", "নিরাপদ ডিল চ্যাট"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { message -> ChatBubble(message) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text(localized("Message the collector", "সংগ্রাহককে বার্তা দিন")) })
            IconButton(onClick = { if (draft.isNotBlank()) { messages = messages + ChatMessage(viewerName, draft, true); draft = "" } }, enabled = draft.isNotBlank()) {
                Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = localized("Send message", "বার্তা পাঠান"), tint = Emerald)
            }
        }
    }
}

@Composable
private fun PinnedDealSecurityCard(
    post: ScrapPost,
    collector: CollectorProfile,
    role: UserRole,
    addressRevealed: Boolean,
    onRevealAddress: () -> Unit,
    pinEntry: String,
    onPinEntryChange: (String) -> Unit,
    onVerify: () -> Unit,
    onCancel: () -> Unit,
) {
    var secondsRemaining by rememberSaveable(post.id) { mutableIntStateOf(2 * 3_600 + 59 * 60 + 45) }
    LaunchedEffect(post.id, post.state) {
        while (post.state == PostState.RESERVED && secondsRemaining > 0) {
            delay(1_000)
            secondsRemaining -= 1
        }
    }
    val statusColor = when (post.state) {
        PostState.RESERVED -> Amber
        PostState.COLLECTED -> Slate
        PostState.AVAILABLE -> Emerald
    }
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(color = statusColor.copy(alpha = 0.14f), contentColor = statusColor, shape = RoundedCornerShape(9.dp)) {
                Text(
                    if (post.state == PostState.RESERVED) {
                        localized("🟡 RESERVED (${formatCountdown(secondsRemaining)} remaining)", "🟡 সংরক্ষিত (${formatCountdown(secondsRemaining)} বাকি)")
                    } else {
                        "⚪ ${localizedStatus(post.state)}"
                    },
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(localized("Collector Digital Gate Pass", "সংগ্রাহকের ডিজিটাল গেট পাস"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            DigitalGatePass(collector)
            if (role == UserRole.SELLER && post.state == PostState.RESERVED) {
                Button(onClick = onRevealAddress, modifier = Modifier.fillMaxWidth()) {
                    Text(localized("📍 Reveal Exact House/Gate Address to Collector", "📍 সংগ্রাহককে সঠিক বাসা/গেটের ঠিকানা দেখান"))
                }
            }
            if (addressRevealed) {
                Surface(color = Emerald.copy(alpha = 0.1f), shape = RoundedCornerShape(10.dp)) {
                    Text(localized("Exact pickup: House 42, Road 9, Block C — main garage gate, Badda", "সঠিক সংগ্রহস্থল: বাড়ি ৪২, রোড ৯, ব্লক সি — মূল গ্যারেজ গেট, বাড্ডা"), modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall, color = Emerald)
                }
            } else {
                Surface(color = Color.White.copy(alpha = 0.04f), shape = RoundedCornerShape(10.dp)) {
                    Text(localized("🔒 Exact house and gate address protected until seller reveals it.", "🔒 বিক্রেতা দেখানোর আগে সঠিক বাসা ও গেটের ঠিকানা সুরক্ষিত থাকে।"), modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (post.state == PostState.RESERVED) {
                Text(localized("Seller security PIN: ${collector.securityPin}", "বিক্রেতার নিরাপত্তা পিন: ${collector.securityPin}"), style = MaterialTheme.typography.labelLarge, color = Emerald, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = pinEntry,
                    onValueChange = onPinEntryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(if (role == UserRole.COLLECTOR) localized("Enter Seller's 4-digit PIN", "বিক্রেতার ৪ সংখ্যার পিন দিন") else localized("Verify Handover PIN", "হস্তান্তর পিন যাচাই করুন")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                Button(onClick = onVerify, enabled = pinEntry.length == 4, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(localized("Verify Handover PIN", "হস্তান্তর পিন যাচাই করুন"))
                }
                Surface(color = Color(0xFFF43F5E).copy(alpha = 0.12f), contentColor = Color(0xFFF43F5E), shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.5f))) {
                    Row(modifier = Modifier.fillMaxWidth().padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(localized("Safety SOS / Cancel Deal", "নিরাপত্তা এসওএস / ডিল বাতিল"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = onCancel) { Icon(Icons.Outlined.Lock, contentDescription = localized("Cancel deal", "ডিল বাতিল")) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalGatePass(collector: CollectorProfile) {
    Surface(color = TrustCyan.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, TrustCyan.copy(alpha = 0.5f))) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = TrustCyan.copy(alpha = 0.18f), shape = CircleShape) {
                Icon(Icons.Outlined.AccountCircle, contentDescription = localized("Verified collector headshot", "যাচাইকৃত সংগ্রাহকের ছবি"), modifier = Modifier.padding(6.dp).size(36.dp), tint = TrustCyan)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(collector.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(collector.phoneNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(localized("Verified headshot on file", "যাচাইকৃত ছবি সংরক্ষিত আছে"), style = MaterialTheme.typography.labelSmall, color = TrustCyan)
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = localized("NID Verified", "এনআইডি যাচাইকৃত"), tint = TrustCyan)
                Text(localized("NID Verified", "এনআইডি যাচাইকৃত"), style = MaterialTheme.typography.labelSmall, color = TrustCyan)
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Column(horizontalAlignment = if (message.mine) Alignment.End else Alignment.Start) {
        Text(message.author, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(color = if (message.mine) Emerald.copy(alpha = 0.16f) else ElevatedSurface, shape = RoundedCornerShape(14.dp)) {
            if (message.voice) VoiceNoteBubble() else Text(message.body, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun VoiceNoteBubble() {
    var playing by rememberSaveable { mutableStateOf(false) }
    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { playing = !playing }) {
            Icon(if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = localized("Play 10-second voice note", "১০ সেকেন্ডের ভয়েস নোট চালান"), tint = TrustCyan)
        }
        Text(if (playing) localized("🎤 Playing 0:04 / 0:10", "🎤 চলছে ০:০৪ / ০:১০") else localized("🎤 Voice Note • 0:10", "🎤 ভয়েস নোট • ০:১০"), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.width(8.dp))
        Text("▁▃▆▂▅", color = TrustCyan)
    }
}

@Composable
private fun EmptyDealState() {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(localized("No active pickup deal", "কোনো সক্রিয় সংগ্রহ ডিল নেই"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text(localized("Accepted collector offers unlock a secure gate pass and 4-digit handover PIN.", "গৃহীত সংগ্রাহকের প্রস্তাবে নিরাপদ গেট পাস ও ৪ সংখ্যার হস্তান্তর পিন চালু হয়।"), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatCountdown(seconds: Int): String = "%02d:%02d:%02d".format(seconds / 3_600, (seconds % 3_600) / 60, seconds % 60)
