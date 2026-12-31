package com.orbi.agent

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val midnight = Color(0xFF0C1020)
private val panel = Color(0xFF181E33)
private val aqua = Color(0xFF76E6D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = aqua, background = midnight, surface = panel)) { HomeScreen() } }
    }

    @Composable
    private fun HomeScreen() {
        var status by remember { mutableStateOf("Ready. Phone actions run only after you tap a control.") }
        var requestedLabel by remember { mutableStateOf("") }
        var screenText by remember { mutableStateOf("") }
        val service = PhoneAccessibilityService.instance
        Column(Modifier.fillMaxSize().background(midnight).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("ORBI", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = aqua, letterSpacing = 5.sp)
            Text("Your phone.\nYour control.", fontSize = 37.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("A local Android control cockpit inspired by computer-use agents, with its own interface.", color = Color(0xFFB7C1D7))
            Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (service == null) "●  Permission needed" else "●  Controls connected", color = if (service == null) Color(0xFFFFCA89) else aqua, fontWeight = FontWeight.SemiBold)
                    }
                    Text("To control your screen, enable the Orbi accessibility service in Android Settings. You can disable it any time.", color = Color.White)
                    Button(onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Open accessibility settings") }
                }
            }
            Text("Quick actions", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton("Home", Modifier.weight(1f)) { status = if (PhoneAccessibilityService.instance?.goHome() == true) "Home requested" else "Enable accessibility first" }
                ActionButton("Back", Modifier.weight(1f)) { status = if (PhoneAccessibilityService.instance?.goBack() == true) "Back requested" else "Enable accessibility first" }
                ActionButton("Recents", Modifier.weight(1f)) { status = if (PhoneAccessibilityService.instance?.openRecents() == true) "Recents requested" else "Enable accessibility first" }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton("Notifications", Modifier.weight(1f)) { status = if (PhoneAccessibilityService.instance?.openNotifications() == true) "Notifications requested" else "Enable accessibility first" }
                ActionButton("Quick settings", Modifier.weight(1f)) { status = if (PhoneAccessibilityService.instance?.openQuickSettings() == true) "Quick settings requested" else "Enable accessibility first" }
                ActionButton("Swipe up", Modifier.weight(1f)) { status = if (PhoneAccessibilityService.instance?.swipeUp() == true) "Swipe requested" else "Enable accessibility first" }
            }
            Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Inspect the current screen", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Only visible accessibility labels are collected. No screen content leaves your device.", color = Color(0xFFB7C1D7))
                    Button(onClick = { screenText = PhoneAccessibilityService.instance?.visibleText() ?: "Enable accessibility first." }) { Text("Read visible labels") }
                    if (screenText.isNotEmpty()) Text(screenText, color = Color.White)
                    OutlinedTextField(value = requestedLabel, onValueChange = { requestedLabel = it }, label = { Text("Label to tap (exact UI text)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(enabled = requestedLabel.isNotBlank(), onClick = {
                        status = if (PhoneAccessibilityService.instance?.tapText(requestedLabel) == true) "Tap requested: $requestedLabel" else "Could not tap '$requestedLabel'. Open the target app first."
                    }) { Text("Tap label now") }
                }
            }
            Text(status, color = aqua)
            Text("Preview v0.1 · No autonomous AI, cloud model, or NOCA desktop backend is bundled.", color = Color(0xFF8390A9), fontSize = 12.sp)
            Spacer(Modifier.height(22.dp))
        }
    }

    @Composable
    private fun ActionButton(title: String, modifier: Modifier, action: () -> Unit) {
        OutlinedButton(onClick = action, modifier = modifier.height(68.dp), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(3.dp)) {
            Text(title, fontSize = 12.sp, lineHeight = 14.sp)
        }
    }
}
