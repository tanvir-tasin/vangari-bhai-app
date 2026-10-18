package com.vangaribhai.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.localized
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.CollectorProfile
import com.vangaribhai.app.ui.viewmodel.KycStatus

@Composable
fun ProfileKYCView(
    collector: CollectorProfile?,
    onToggleKyc: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (collector == null) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(localized("No collector profile available", "কোনো সংগ্রাহক প্রোফাইল নেই"), style = MaterialTheme.typography.titleLarge)
        }
        return
    }
    val isVerified = collector.nidKycStatus == KycStatus.VERIFIED
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(localized("Collector Admin Portal", "সংগ্রাহক অ্যাডমিন পোর্টাল"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(collector.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        VerificationStatusCard(isVerified, onToggle = { onToggleKyc(collector.id) })
        KycEvidenceCard(
            icon = Icons.Outlined.AccountBox,
            title = localized("NID Smart Card upload", "এনআইডি স্মার্ট কার্ড আপলোড"),
            description = localized("Front and back preview received • document data readable", "সামনে ও পেছনের প্রিভিউ পাওয়া গেছে • তথ্য পড়া যাচ্ছে"),
            status = localized("NID DOCUMENT READY", "এনআইডি ডকুমেন্ট প্রস্তুত"),
            color = TrustCyan,
        )
        KycEvidenceCard(
            icon = Icons.Outlined.AssignmentInd,
            title = localized("Live selfie match", "লাইভ সেলফি মিল"),
            description = localized("Liveness and face match completed against Smart NID", "স্মার্ট এনআইডির সঙ্গে লাইভনেস ও মুখের মিল সম্পন্ন"),
            status = localized("LIVE SELFIE MATCHED", "লাইভ সেলফি মিলেছে"),
            color = Emerald,
            live = true,
        )
        KycEvidenceCard(
            icon = Icons.Outlined.LocationOn,
            title = localized("Dhaka zone assignment", "ঢাকা জোন নির্ধারণ"),
            description = collector.dhakaZone,
            status = localized("ASSIGNED ZONE", "নির্ধারিত জোন"),
            color = TrustCyan,
        )
    }
}

@Composable
private fun VerificationStatusCard(isVerified: Boolean, onToggle: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = TrustCyan.copy(alpha = 0.14f), shape = CircleShape) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.padding(9.dp).size(24.dp), tint = TrustCyan)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(localized("Admin Verification Status", "অ্যাডমিন যাচাইয়ের অবস্থা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(if (isVerified) localized("Admin Verified ✓", "অ্যাডমিন যাচাইকৃত ✓") else localized("Pending Admin Review", "অ্যাডমিন পর্যালোচনায় আছে"), style = MaterialTheme.typography.bodySmall, color = if (isVerified) TrustCyan else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = isVerified, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun KycEvidenceCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    status: String,
    color: Color,
    live: Boolean = false,
) {
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = color.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.padding(9.dp).size(22.dp), tint = color)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (live) {
                        Surface(color = Emerald, shape = CircleShape, modifier = Modifier.size(7.dp)) {}
                        Spacer(Modifier.width(5.dp))
                    }
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = color)
                    Spacer(Modifier.width(4.dp))
                    Text(status, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
