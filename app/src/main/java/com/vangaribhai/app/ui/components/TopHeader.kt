package com.vangaribhai.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.AppLanguage
import com.vangaribhai.app.ui.viewmodel.MarketRate
import com.vangaribhai.app.ui.viewmodel.UserRole

@Composable
fun TopHeader(
    role: UserRole,
    language: AppLanguage,
    onRoleSwitch: () -> Unit,
    onLanguageToggle: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Vangari Bhai", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Dhaka’s local scrap exchange", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(color = Emerald.copy(alpha = 0.12f), contentColor = Emerald, shape = RoundedCornerShape(20.dp)) {
                Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Dhaka • Within 3 km", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = true,
                onClick = onRoleSwitch,
                label = {
                    Text(
                        if (role == UserRole.SELLER) "Viewing as: Seller" else "Viewing as: Verified Collector",
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
            )
            FilterChip(
                selected = language == AppLanguage.BN,
                onClick = onLanguageToggle,
                label = { Text(if (language == AppLanguage.EN) "EN | বাংলা" else "বাংলা | EN") },
            )
        }
    }
}

@Composable
fun ReferenceMarketRateTicker(rates: List<MarketRate>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Sell, contentDescription = null, tint = Emerald, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("TODAY'S AVG DHAKA SCRAP RATES:", style = MaterialTheme.typography.labelSmall, color = Emerald, fontWeight = FontWeight.Bold)
            rates.forEach { rate ->
                Spacer(Modifier.width(9.dp))
                Text("${rate.material} ${rate.displayRate}", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(9.dp))
                Text("•", color = TrustCyan)
            }
        }
    }
}
