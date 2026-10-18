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
import com.vangaribhai.app.ui.LocalAppLanguage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangaribhai.app.ui.localized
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
    compact: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (compact) {
            Text("Vangari Bhai", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(localized("Dhaka’s local scrap exchange", "ঢাকার স্থানীয় স্ক্র্যাপ বিনিময়"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LocationPill()
        } else Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Vangari Bhai", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(localized("Dhaka’s local scrap exchange", "ঢাকার স্থানীয় স্ক্র্যাপ বিনিময়"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LocationPill()
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = true,
                onClick = onRoleSwitch,
                label = {
                    Text(
                        if (role == UserRole.SELLER) {
                            localized("Viewing as: Seller", "দেখছেন: বিক্রেতা")
                        } else {
                            localized("Viewing as: Verified Collector", "দেখছেন: যাচাইকৃত সংগ্রাহক")
                        },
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
private fun LocationPill() {
    Surface(color = Emerald.copy(alpha = 0.12f), contentColor = Emerald, shape = RoundedCornerShape(20.dp)) {
        Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(localized("Dhaka • Within 3 km", "ঢাকা • ৩ কিমির মধ্যে"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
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
            Text(
                localized("TODAY'S AVG DHAKA SCRAP RATES:", "আজকের ঢাকার স্ক্র্যাপ বাজার দর:"),
                style = MaterialTheme.typography.labelSmall,
                color = Emerald,
                fontWeight = FontWeight.Bold,
            )
            rates.forEach { rate ->
                Spacer(Modifier.width(9.dp))
                Text("${rate.material.localizedRateName()} ${rate.displayRate.toBanglaRate()}", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(9.dp))
                Text("•", color = TrustCyan)
            }
        }
    }
}

@Composable
private fun String.localizedRateName(): String = when (this) {
    "Newspaper" -> localized("Newspaper", "খবরের কাগজ")
    "Iron" -> localized("Iron", "লোহা")
    "Plastic" -> localized("Plastic", "প্লাস্টিক")
    "Carton" -> localized("Carton", "কার্টন")
    "E-Waste" -> localized("E-Waste", "ই-বর্জ্য")
    else -> this
}

@Composable
private fun String.toBanglaRate(): String = if (LocalAppLanguage.current == AppLanguage.BN) {
    when (this) {
        "৳30/kg" -> "৩০ টাকা/কেজি"
        "৳48/kg" -> "৪৮ টাকা/কেজি"
        "৳22/kg" -> "২২ টাকা/কেজি"
        "৳18/kg" -> "১৮ টাকা/কেজি"
        "Negotiable" -> "আলোচনা সাপেক্ষ"
        else -> this
    }
} else this
