package com.vangaribhai.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.vangaribhai.app.ui.localized
import com.vangaribhai.app.ui.localizedFuzzyLocation
import com.vangaribhai.app.ui.localizedMaterial
import com.vangaribhai.app.ui.theme.ElevatedSurface
import com.vangaribhai.app.ui.theme.Emerald
import com.vangaribhai.app.ui.theme.TrustCyan
import com.vangaribhai.app.ui.viewmodel.CommunityCampaign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostBottomSheet(campaigns: List<CommunityCampaign>, onDismiss: () -> Unit) {
    var category by rememberSaveable { mutableStateOf("Paper & Books") }
    var weightRange by rememberSaveable { mutableStateOf("5-20 kg") }
    var area by rememberSaveable { mutableStateOf("Dhanmondi • ~800m") }
    var linkCampaign by rememberSaveable { mutableStateOf(true) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF101715)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(localized("Post Scrap", "স্ক্র্যাপ পোস্ট করুন"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(localized("Your exact house address is never shown on the public feed.", "আপনার সঠিক বাসার ঠিকানা পাবলিক ফিডে দেখানো হয় না।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Card(
                modifier = Modifier.fillMaxWidth().height(142.dp).clickable { },
                colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Surface(color = Emerald.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Outlined.AddAPhoto, contentDescription = localized("Upload photos", "ছবি আপলোড করুন"), modifier = Modifier.padding(10.dp).size(28.dp), tint = Emerald)
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(localized("Add scrap photos", "স্ক্র্যাপের ছবি যোগ করুন"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Surface(color = TrustCyan.copy(alpha = 0.12f), contentColor = TrustCyan, shape = RoundedCornerShape(8.dp)) {
                        Text(localized("🛡️ EXIF GPS Auto-Stripped for Household Privacy", "🛡️ পরিবারের গোপনীয়তায় EXIF GPS মুছে ফেলা হয়েছে"), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            ChoiceRow(localized("Material category", "উপাদানের ধরন"), listOf("Paper & Books", "Metals", "E-Waste", "Plastics"), category) { category = it }
            ChoiceRow(localized("Estimated weight", "আনুমানিক ওজন"), listOf("1-5 kg", "5-20 kg", "20+ kg"), weightRange) { weightRange = it }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(localized("Fuzzy neighborhood", "আনুমানিক এলাকা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Dhanmondi • ~800m", "Badda • ~800m", "Mirpur • ~1 km", "Uttara • ~1.5 km").forEach { candidate ->
                        FilterChip(
                            selected = area == candidate,
                            onClick = { area = candidate },
                            label = { Text(localizedFuzzyLocation(candidate)) },
                            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        )
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(localized("Link an active Community Campaign", "সক্রিয় কমিউনিটি ক্যাম্পেইনে যুক্ত করুন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(if (linkCampaign) campaigns.firstOrNull()?.hashtag ?: localized("No active campaign", "কোনো সক্রিয় ক্যাম্পেইন নেই") else localized("No campaign selected", "কোনো ক্যাম্পেইন বাছাই করা হয়নি"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = linkCampaign, onCheckedChange = { linkCampaign = it })
                }
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(localized("Publish Scrap Post", "স্ক্র্যাপ পোস্ট প্রকাশ করুন")) }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ChoiceRow(title: String, choices: List<String>, selected: String, onSelected: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEach { choice ->
                FilterChip(
                    selected = selected == choice,
                    onClick = { onSelected(choice) },
                    label = { Text(choice.localizedChoice()) },
                )
            }
        }
    }
}

@Composable
private fun String.localizedChoice(): String = when (this) {
    "Paper & Books", "Metals", "E-Waste", "Plastics" -> localizedMaterial(this)
    "1-5 kg" -> localized("1-5 kg", "১-৫ কেজি")
    "5-20 kg" -> localized("5-20 kg", "৫-২০ কেজি")
    "20+ kg" -> localized("20+ kg", "২০+ কেজি")
    else -> this
}
