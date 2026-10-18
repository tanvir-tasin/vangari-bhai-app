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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan
import androidx.compose.material3.Icon

@Composable
fun ProfileKYCView() {
    var isAdminVerified by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Collector profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Kamal Hossain • Dhaka collector", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        KycStatusCard(
            icon = Icons.Outlined.Badge,
            iconColor = TrustCyan,
            title = "NID Smart Card",
            subtitle = "Upload received • Smart NID scan is readable",
            status = "DOCUMENT VERIFIED",
        )
        KycStatusCard(
            icon = Icons.Outlined.AssignmentInd,
            iconColor = Emerald,
            title = "Live selfie verification",
            subtitle = "Face match confirmed with liveness detection",
            status = "LIVE CHECK PASSED",
            showsLiveIndicator = true,
        )
        KycStatusCard(
            icon = Icons.Outlined.LocationOn,
            iconColor = TrustCyan,
            title = "Dhaka zone assignment",
            subtitle = "Dhaka North • Mirpur, Badda, and Gulshan corridor",
            status = "ZONE ACTIVE",
        )

        Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(color = TrustCyan.copy(alpha = 0.14f), shape = CircleShape) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.padding(9.dp).size(24.dp), tint = TrustCyan)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Collector verification", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (isAdminVerified) "Admin Verified ✓" else "Awaiting admin verification",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isAdminVerified) TrustCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = isAdminVerified, onCheckedChange = { isAdminVerified = it })
            }
        }

        if (isAdminVerified) {
            Surface(color = TrustCyan.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = TrustCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Admin Verified ✓ — collector offers display the cyan KYC shield.", style = MaterialTheme.typography.bodySmall, color = TrustCyan)
                }
            }
        }
    }
}

@Composable
private fun KycStatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    status: String,
    showsLiveIndicator: Boolean = false,
) {
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = iconColor.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.padding(9.dp).size(22.dp), tint = iconColor)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showsLiveIndicator) {
                        Surface(color = Emerald, shape = CircleShape, modifier = Modifier.size(7.dp)) {}
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(status, style = MaterialTheme.typography.labelSmall, color = iconColor, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
