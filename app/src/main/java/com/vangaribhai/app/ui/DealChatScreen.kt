package com.vangaribhai.app.ui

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.foundation.text.KeyboardOptions
import com.vangaribhai.app.ui.viewmodel.PostState
import com.vangaribhai.app.ui.viewmodel.ScrapPost
import com.vangaribhai.app.ui.viewmodel.UserRole
import com.vangaribhai.app.ui.theme.Amber
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan
import kotlinx.coroutines.delay

private data class DealMessage(val sender: String, val message: String, val isMine: Boolean, val isVoiceNote: Boolean = false)

@Composable
fun DealChatScreen(
    post: ScrapPost?,
    role: UserRole,
    onVerifyPin: (postId: String, pin: String) -> Boolean,
) {
    if (post == null) {
        EmptyDealState()
        return
    }

    var isAddressRevealed by rememberSaveable { mutableStateOf(false) }
    var handoverPin by rememberSaveable { mutableStateOf("") }
    var pinFeedback by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                DealMessage("Kamal Hossain", "Assalamu Alaikum. I will reach the gate in about 12 minutes with the digital scale.", false),
                DealMessage("You", "The bundles are ready downstairs. Please call when you arrive.", true),
                DealMessage("Kamal Hossain", "Voice update", false, isVoiceNote = true),
            ),
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DealSecurityCard(
            post = post,
            role = role,
            isAddressRevealed = isAddressRevealed,
            onAddressRevealChanged = { isAddressRevealed = it },
            pin = handoverPin,
            onPinChanged = { handoverPin = it.filter(Char::isDigit).take(4) },
            pinFeedback = pinFeedback,
            onVerify = {
                pinFeedback = if (onVerifyPin(post.id, handoverPin)) "PIN verified — post marked COLLECTED" else "Enter the correct 4-digit PIN"
            },
        )
        Text("Secure deal chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { message -> DealMessageBubble(message) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Message the collector") },
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        messages = messages + DealMessage("You", draft, true)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send message", tint = Emerald)
            }
        }
    }
}

@Composable
private fun DealSecurityCard(
    post: ScrapPost,
    role: UserRole,
    isAddressRevealed: Boolean,
    onAddressRevealChanged: (Boolean) -> Unit,
    pin: String,
    onPinChanged: (String) -> Unit,
    pinFeedback: String?,
    onVerify: () -> Unit,
) {
    var secondsRemaining by rememberSaveable { mutableIntStateOf(2 * 60 * 60 + 47 * 60 + 18) }
    LaunchedEffect(Unit) {
        while (secondsRemaining > 0) {
            delay(1_000)
            secondsRemaining -= 1
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Amber.copy(alpha = 0.14f), contentColor = Amber, shape = RoundedCornerShape(8.dp)) {
                    Text("RESERVED", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text("Deal expires in ${countdownText(secondsRemaining)}", style = MaterialTheme.typography.labelMedium, color = Amber, fontWeight = FontWeight.SemiBold)
            }
            Text(post.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            DigitalGatePass()
            if (role == UserRole.SELLER) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reveal Exact Gate Address", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Only your accepted collector can view it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isAddressRevealed, onCheckedChange = onAddressRevealChanged)
                }
            }
            if (isAddressRevealed) {
                Surface(color = Emerald.copy(alpha = 0.1f), shape = RoundedCornerShape(10.dp)) {
                    Text("Gate address: House 42, Road 9, Block C, Badda, Dhaka", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall, color = Emerald)
                }
            } else {
                Surface(color = Color.White.copy(alpha = 0.04f), shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text("Exact gate address is protected", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (post.state == PostState.RESERVED) {
                Text("4-Digit Handover PIN", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = onPinChanged,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Enter PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = onVerify, enabled = pin.length == 4) { Text("Verify") }
                }
                pinFeedback?.let { feedback ->
                    Text(feedback, style = MaterialTheme.typography.labelSmall, color = if (feedback.startsWith("PIN verified")) Emerald else Amber)
                }
            } else {
                Text("Handover complete • this post is COLLECTED", style = MaterialTheme.typography.labelMedium, color = Emerald, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DigitalGatePass() {
    Surface(color = TrustCyan.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = TrustCyan.copy(alpha = 0.18f), shape = CircleShape) {
                Icon(Icons.Outlined.AccountCircle, contentDescription = "Verified collector photo", modifier = Modifier.padding(6.dp).size(34.dp), tint = TrustCyan)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Kamal Hossain", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("Verified collector photo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = "NID verified", tint = TrustCyan)
                Text("NID Verified", style = MaterialTheme.typography.labelSmall, color = TrustCyan)
            }
        }
    }
}

@Composable
private fun DealMessageBubble(message: DealMessage) {
    val bubbleColor = if (message.isMine) Emerald.copy(alpha = 0.16f) else ElevatedSurface
    Column(horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start) {
        Text(message.sender, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(color = bubbleColor, shape = RoundedCornerShape(14.dp)) {
            if (message.isVoiceNote) VoiceBubble() else Text(message.message, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun VoiceBubble() {
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { isPlaying = !isPlaying }) {
            Icon(if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = "Play voice note", tint = TrustCyan)
        }
        Text(if (isPlaying) "Playing 0:07 / 0:21" else "Voice note • 0:21", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.width(8.dp))
        Text("▁▃▆▂▅", color = TrustCyan)
    }
}

@Composable
private fun EmptyDealState() {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("No active pickup deal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text("Accepted collector offers will appear here with a secure gate pass and handover PIN.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun countdownText(seconds: Int): String {
    val hours = seconds / 3_600
    val minutes = (seconds % 3_600) / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d:%02d".format(hours, minutes, remainingSeconds)
}
