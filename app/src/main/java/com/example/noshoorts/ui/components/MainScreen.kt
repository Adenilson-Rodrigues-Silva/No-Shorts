package com.example.noshoorts.ui.components

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.noshoorts.ui.theme.*

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("noshorts_prefs", Context.MODE_PRIVATE)
    
    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)
        for (service in enabledServices) {
            if (service.resolveInfo.serviceInfo.packageName == context.packageName) {
                return true
            }
        }
        return false
    }

    var isServiceEnabledBySystem by remember { mutableStateOf(isAccessibilityServiceEnabled(context)) }
    var isBlockerActive by remember { mutableStateOf(prefs.getBoolean("blocker_enabled", true)) }
    var blockedCount by remember { mutableStateOf(prefs.getInt("shorts_blocked_count", 0)) }
    var blockTimeMinutes by remember { mutableStateOf(prefs.getInt("block_time_minutes", 2)) }
    var disableShortsTab by remember { mutableStateOf(prefs.getBoolean("disable_shorts_tab", true)) }
    
    var showTimeDialog by remember { mutableStateOf(false) }
    var showReportsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while(true) {
            isServiceEnabledBySystem = isAccessibilityServiceEnabled(context)
            isBlockerActive = prefs.getBoolean("blocker_enabled", true)
            blockedCount = prefs.getInt("shorts_blocked_count", 0)
            kotlinx.coroutines.delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        HeaderSection()

        Spacer(modifier = Modifier.height(32.dp))

        BlockerSwitchCard(isEnabled = isBlockerActive && isServiceEnabledBySystem) { newValue ->
            if (newValue) {
                isBlockerActive = true
                prefs.edit().putBoolean("blocker_enabled", true).apply()
                if (!isServiceEnabledBySystem) {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                }
            } else {
                isBlockerActive = false
                prefs.edit().putBoolean("blocker_enabled", false).apply()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        BlockShortVideosCard(blockTimeMinutes) { showTimeDialog = true }

        Spacer(modifier = Modifier.height(16.dp))

        DisableShortsTabCard(disableShortsTab) {
            disableShortsTab = it
            prefs.edit().putBoolean("disable_shorts_tab", it).apply()
        }

        Spacer(modifier = Modifier.height(24.dp))

        StatsCard(blockedCount)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { showReportsDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(text = "VIEW REPORTS", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }

    // Time Selection Dialog
    if (showTimeDialog) {
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            title = { Text("Block Videos Under:") },
            text = {
                Column {
                    listOf(1, 2, 5, 10).forEach { mins ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                blockTimeMinutes = mins
                                prefs.edit().putInt("block_time_minutes", mins).apply()
                                showTimeDialog = false
                            }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = blockTimeMinutes == mins, onClick = null)
                            Text("$mins minutes", color = Color.Black, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTimeDialog = false }) { Text("Cancel") } }
        )
    }

    // Reports Dialog
    if (showReportsDialog) {
        AlertDialog(
            onDismissRequest = { showReportsDialog = false },
            title = { Text("Activity Report") },
            text = {
                Column {
                    Text("Total Shorts Blocked: $blockedCount", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total Time Saved: ${blockedCount * 2} minutes", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Keep it up! You are regaining your focus.", color = Color.Gray)
                }
            },
            confirmButton = { Button(onClick = { showReportsDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
fun HeaderSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
            Text("🚫", fontSize = 48.sp)
        }
        Text("NoShorts", color = TextWhite, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Block YouTube Shorts & Short Videos", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun BlockerSwitchCard(isEnabled: Boolean, onToggle: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🛡️", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text("NoShorts Blocker", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            Switch(checked = isEnabled, onCheckedChange = onToggle, colors = SwitchDefaults.colors(checkedThumbColor = TextWhite, checkedTrackColor = SuccessGreen))
        }
    }
}

@Composable
fun BlockShortVideosCard(currentMins: Int, onEditClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🕒", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Block Short Videos:", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
                TextButton(onClick = onEditClick) { Text("EDIT", fontWeight = FontWeight.Bold, color = PrimaryBlue) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(modifier = Modifier.fillMaxWidth().clickable { onEditClick() }, color = DarkBackground.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Under $currentMins minutes", color = TextWhite)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextWhite)
                }
            }
        }
    }
}

@Composable
fun DisableShortsTabCard(isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚫📺", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Disable Shorts Tab:", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
                Checkbox(checked = isChecked, onCheckedChange = onCheckedChange, colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue, checkmarkColor = TextWhite))
            }
            Text("Hide the Shorts tab", color = TextGray, fontSize = 14.sp, modifier = Modifier.padding(start = 40.dp))
        }
    }
}

@Composable
fun StatsCard(blockedCount: Int) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Today's Stats", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = TextGray.copy(alpha = 0.3f))
            StatRow(icon = "🔴", label = "Shorts Blocked:", value = "$blockedCount")
            Spacer(modifier = Modifier.height(12.dp))
            StatRow(icon = "🕒", label = "Time Saved:", value = "${blockedCount * 2} minutes")
        }
    }
}

@Composable
fun StatRow(icon: String, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = TextWhite, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(value, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}