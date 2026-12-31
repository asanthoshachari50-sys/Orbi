package com.orbi.agent

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val mint = Color(0xFF89F5DD)
private val ink = Color(0xFF101024)
private val muted = Color(0xFFC2C0D7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary=mint,onPrimary=ink,surface=ink)) {
                Dashboard()
            }
        }
    }

    @Composable
    private fun Dashboard() {
        val service = PhoneAccessibilityService.connected.value
        var input by remember { mutableStateOf("") }
        var error by remember { mutableStateOf("") }
        val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            input = it.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            error = if (input.isEmpty()) "No speech received. Try typing." else ""
        }
        val cmd = Command.parse(input)
        val app = input.trim().takeIf { it.startsWith("open ",true) }?.drop(5)?.trim().orEmpty()
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF27204B),ink,ink)))
            .safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Text("◎  ORBI",color=mint,fontWeight=FontWeight.Bold,letterSpacing=3.sp)
                Text(if (service == null) "Setup needed" else "●  Connected",color=muted)
            }
            Spacer(Modifier.height(10.dp))
            Text("What should\nI do?",color=Color.White,fontSize=42.sp,lineHeight=45.sp,fontWeight=FontWeight.Bold)
            OutlinedTextField(input,{ input=it.take(100); error="" },Modifier.fillMaxWidth(),
                shape=RoundedCornerShape(22.dp),singleLine=true,label={ Text("Try “Open YouTube”") })
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick={
                    input=""
                    try {
                        voice.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN")
                            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true))
                    } catch (_: Exception) { error="Voice input unavailable. Type a command." }
                }) { Text("Speak") }
                Button(enabled=app.isNotEmpty() || (cmd != null && service != null),onClick={
                    error=""
                    if (cmd != null) service?.act(cmd) else {
                        val pm = packageManager
                        val matches = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN)
                            .addCategory(Intent.CATEGORY_LAUNCHER),0)
                            .filter { it.loadLabel(pm).toString().equals(app,true) }
                        val target = matches.singleOrNull()?.activityInfo
                        if (target == null) error="Use a unique app name exactly as shown on your phone."
                        else try {
                            startActivity(Intent.makeMainActivity(android.content.ComponentName(target.packageName,target.name)))
                        } catch (_: Exception) { error="Android could not open this app." }
                    }
                }) { Text(cmd?.let { "Run · " + it.title } ?: "Open app") }
            }
            if (error.isNotBlank()) Text(error,color=mint)
            if (input.isNotBlank() && cmd==null && app.isEmpty()) Text("Try “Open Maps”, “Home” or “Notifications”.",color=mint)
            Text("Review the text before running it. Your phone’s speech service may process audio online.",color=muted,fontSize=13.sp)
            Column(Modifier.fillMaxWidth().background(Color(0xFF22223D),RoundedCornerShape(24.dp)).padding(18.dp),
                verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("Floating controls",fontSize=21.sp,color=Color.White,fontWeight=FontWeight.Bold)
                Text("Enable Orbi phone actions to navigate and scroll across apps. Choose a label reads visible buttons and lets you tap one. Orbi keeps no history.",color=muted)
                if (service != null) {
                    val shown = service.showing.value
                    Button(onClick={ if (shown) service.hide() else service.bubble() }) {
                        Text(if (shown) "Hide floating button" else "Show floating button")
                    }
                    Text("Tap ◎ in another app for controls. Hold it to switch sides.",color=muted)
                }
                TextButton(onClick={
                    runCatching { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                        .onFailure { error="Open Accessibility in Android Settings." }
                }) { Text("Accessibility settings  ↗") }
            }
            Text("Commands",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
            Command.values().toList().chunked(2).forEach { pair ->
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    pair.forEach { choice ->
                        OutlinedButton(modifier=Modifier.weight(1f),onClick={ input=choice.title; error="" }) { Text(choice.title) }
                    }
                }
            }
        }
    }
}
