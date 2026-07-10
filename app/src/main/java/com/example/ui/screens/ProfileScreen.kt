package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.SafeStepsViewModel

@Composable
fun ProfileScreen(
    viewModel: SafeStepsViewModel,
    onLogout: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val scrollState = rememberScrollState()

    var isEditing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(profile.name) }
    var phone by remember { mutableStateOf(profile.phone) }
    var voiceEnabled by remember { mutableStateOf(profile.voiceTriggerEnabled) }

    // Sync state when profile loads
    LaunchedEffect(profile) {
        name = profile.name
        phone = profile.phone
        voiceEnabled = profile.voiceTriggerEnabled
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SafeBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Header Card
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = SafePurpleLight,
                modifier = Modifier
                    .size(44.dp)
                    .background(SafeCard, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(4.dp)
            )
            Column {
                Text("My Profile", color = OnSafeText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Manage credentials, phone, and voice triggers", color = OnSafeTextMuted, fontSize = 12.sp)
            }
        }

        // 2. Personal Information Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SafeCard),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("User Profile Info", color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    
                    TextButton(
                        onClick = {
                            if (isEditing) {
                                viewModel.saveUserProfile(profile.uid, name, profile.email, phone, voiceEnabled)
                            }
                            isEditing = !isEditing
                        }
                    ) {
                        Text(
                            text = if (isEditing) "Save Changes" else "Edit Profile",
                            color = SafePurpleLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                if (isEditing) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name", color = OnSafeTextMuted) },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = SafePurpleLight) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafePurple,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                            focusedTextColor = OnSafeText,
                            unfocusedTextColor = OnSafeText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number", color = OnSafeTextMuted) },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = SafePurpleLight) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafePurple,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                            focusedTextColor = OnSafeText,
                            unfocusedTextColor = OnSafeText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = OnSafeTextMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Display Name", color = OnSafeTextMuted, fontSize = 10.sp)
                                Text(profile.name, color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = OnSafeTextMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Email Address", color = OnSafeTextMuted, fontSize = 10.sp)
                                Text(profile.email, color = OnSafeText, fontSize = 14.sp)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = OnSafeTextMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Phone Number", color = OnSafeTextMuted, fontSize = 10.sp)
                                Text(profile.phone.ifEmpty { "Not set" }, color = OnSafeText, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // 3. Voice Activation Controller Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SafeCard),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Voice Trigger Controls", color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                
                Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Voice SOS Activated", color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Microphone continuously listens for hotwords 'help me' or 'bachao' to instantly trigger active SOS.",
                            color = OnSafeTextMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }

                    Switch(
                        checked = voiceEnabled,
                        onCheckedChange = {
                            voiceEnabled = it
                            viewModel.saveUserProfile(profile.uid, name, profile.email, phone, it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SafeAccent,
                            checkedTrackColor = SafePurple
                        ),
                        modifier = Modifier.testTag("voice_trigger_toggle")
                    )
                }

                if (voiceEnabled) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SafeSurface),
                        border = BorderStroke(1.dp, SafeAccent.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = SafeAccent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Continuous mic parsing is active. Try saying 'help me' or 'bachao'.",
                                color = OnSafeText,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // 4. Tech Configuration & Documentation Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SafeCard),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SafeSteps Configuration Details", color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                Text(
                    text = "This applet is pre-configured with secure client endpoints:\n" +
                            "• Firebase authDomain: safesteps-c0c0e.firebaseapp.com\n" +
                            "• Real-time routing is backed by Gemini-3.5-Flash with Google Search grounding.\n" +
                            "• Emergency Emails are dispatched using integrated client-side EmailJS templates.",
                    color = OnSafeTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // 5. Logout Button
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = SafeRed.copy(alpha = 0.12f), contentColor = SafeRed),
            border = BorderStroke(1.dp, SafeRed.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout Session", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
