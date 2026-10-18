package com.vangaribhai.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(onDismiss: () -> Unit) {
    var category by rememberSaveable { mutableStateOf("Paper") }
    var weightRange by rememberSaveable { mutableStateOf("5-20 kg") }
    var area by rememberSaveable { mutableStateOf("Dhanmondi • ~800m") }
    var linkedToCampaign by rememberSaveable { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101715),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Post Scrap", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Your exact gate address stays private until you accept a collector.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clickable { },
                colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(color = Emerald.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Outlined.AddAPhoto, contentDescription = "Add scrap photos", modifier = Modifier.padding(12.dp), tint = Emerald)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Add photos", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("Clear photos help collectors quote faster", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            CreatePostChoiceGroup(
                title = "Category",
                values = listOf("Paper", "Metals", "E-Waste", "Plastics"),
                selected = category,
                onSelected = { category = it },
            )
            CreatePostChoiceGroup(
                title = "Estimated weight",
                values = listOf("1-5 kg", "5-20 kg", "20+ kg"),
                selected = weightRange,
                onSelected = { weightRange = it },
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Fuzzy pickup area", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("Show an approximate area until the post is locked.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Dhanmondi • ~800m", "Badda • ~800m", "Mirpur • ~1 km").forEach { candidate ->
                        FilterChip(
                            selected = area == candidate,
                            onClick = { area = candidate },
                            label = { Text(candidate) },
                            leadingIcon = if (area == candidate) {
                                { Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                        )
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = ElevatedSurface), shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(color = TrustCyan.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.Campaign, contentDescription = null, modifier = Modifier.padding(8.dp), tint = TrustCyan)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Link a community campaign", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(if (linkedToCampaign) "#CleanDhanmondi" else "No campaign selected", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = linkedToCampaign, onCheckedChange = { linkedToCampaign = it })
                }
            }

            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Publish scrap post")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CreatePostChoiceGroup(
    title: String,
    values: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            values.forEach { value ->
                FilterChip(selected = selected == value, onClick = { onSelected(value) }, label = { Text(value) })
            }
        }
    }
}
