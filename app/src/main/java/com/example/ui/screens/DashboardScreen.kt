package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.SafeStepsViewModel
import com.example.ui.viewmodel.DailyTipsState
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    viewModel: SafeStepsViewModel,
    onNavigateToContacts: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // ViewModel State variables
    val sosActive by viewModel.sosActive.collectAsState()
    val sosCountingDown by viewModel.sosCountingDown.collectAsState()
    val countdownSeconds by viewModel.countdownSeconds.collectAsState()
    val cancelWindowActive by viewModel.cancelWindowActive.collectAsState()
    val cancelCountdown by viewModel.cancelCountdown.collectAsState()
    val sosMessage by viewModel.sosMessage.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    // Animated breathing scale for hold button
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    // Flash background colors during emergency
    val emergencyBgColor by animateColorAsState(
        targetValue = if (sosActive) SafeRed.copy(alpha = 0.25f) 
                      else if (cancelWindowActive) SafeOrange.copy(alpha = 0.25f) 
                      else Color.Transparent,
        animationSpec = repeatTransitionSpec(),
        label = "flash"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SafeBackground)
            .background(emergencyBgColor)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sophisticated Dark Header Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SafeSteps",
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(SafeGreen, shape = CircleShape)
                    )
                    Text(
                        text = "CLOUD SYNC ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = OnSafeTextMuted
                    )
                }
            }
            
            // Person circular action avatar container
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(SafeCard, shape = CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = SafePurpleLight,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 1. App Safety Greeting Banner
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (sosActive) SafeRed.copy(alpha = 0.2f) else SafeCard
            ),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello, ${profile.name.substringBefore(" ")}",
                        color = OnSafeText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (sosActive) "🚨 EMERGENCY MODE IS ACTIVE" 
                               else if (profile.voiceTriggerEnabled) "🎙️ Continuous Voice Trigger Active"
                               else "🛡️ Your safety is monitored 24/7",
                        color = if (sosActive) SafeRed else OnSafeTextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = if (sosActive) Icons.Default.Warning else Icons.Default.GppGood,
                    contentDescription = null,
                    tint = if (sosActive) SafeRed else SafeGreen,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // 2. Active cancel window or emergency controller
        if (cancelWindowActive) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SafeOrange.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, SafeOrange.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SOS ALERT INITIATING",
                        color = SafeOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Dispaching emergency location and Email alerts to contacts in:",
                        color = OnSafeText,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${cancelCountdown}s",
                        color = SafeOrange,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = { viewModel.cancelSOSFromWindow() },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cancel_sos_button")
                    ) {
                        Text("CANCEL SOS ALERT", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        if (sosActive) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SafeRed.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, SafeRed.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🚨 EMERGENCY ACTIVE",
                        color = SafeRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "A secure tracking link and map coordinates are being pushed to Firestore and dispatched to your 3 emergency contacts.",
                        color = OnSafeText,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = { viewModel.terminateSOS() },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("I AM SAFE - END SOS", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // 3. Central Big SOS Hold Trigger Button (Only show if not in cancel window)
        if (!cancelWindowActive) {
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(220.dp)
                    .scale(if (sosCountingDown) 1.1f else breathingScale)
            ) {
                // Outer glowing halo
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = if (sosActive) SafeRed.copy(alpha = 0.15f) else SafeAccent.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                )

                // Inner pulsing halo
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .background(
                            color = if (sosActive) SafeRed.copy(alpha = 0.25f) else SafeAccent.copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )

                // Core Button with Touch Handlers
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(if (sosActive) SafeRed else SafeAccent)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    try {
                                        viewModel.startSOSHoldCountdown()
                                        awaitRelease()
                                    } finally {
                                        viewModel.cancelSOSHold()
                                    }
                                }
                            )
                        }
                        .testTag("sos_trigger_hold_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Hold Button",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (sosCountingDown) "HOLDING\n${countdownSeconds}s..." else if (sosActive) "ACTIVE" else "HOLD TO\nTRIGGER",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }

                // Progress Indicator
                if (sosCountingDown) {
                    CircularProgressIndicator(
                        progress = { (3f - countdownSeconds.toFloat()) / 3f },
                        modifier = Modifier.size(152.dp),
                        color = Color.White,
                        strokeWidth = 6.dp
                    )
                }
            }

            Text(
                text = if (sosCountingDown) "Keep pressing until progress ring completes" else "PRESS AND HOLD FOR 3 SECONDS FOR SOS",
                color = if (sosCountingDown) SafeAccent else OnSafeTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // --- Gemini Grounded Daily Safety Tips Section ---
        val dailyTipsState by viewModel.dailyTipsState.collectAsState()

        Card(
            colors = CardDefaults.cardColors(containerColor = SafeCard),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_safety_tips_card")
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GppGood,
                            contentDescription = "Tips",
                            tint = SafeOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Daily Safety Grounding",
                                    color = OnSafeText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .background(SafePurple.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp))
                                        .border(0.5.dp, SafePurpleLight, shape = RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "AI GROUNDED",
                                        color = SafePurpleLight,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Text(
                                text = "Up-to-date urban advice by Gemini AI",
                                color = OnSafeTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.fetchDailySafetyTips() },
                        modifier = Modifier.size(32.dp).testTag("refresh_tips_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Tips",
                            tint = SafePurpleLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                when (val state = dailyTipsState) {
                    is DailyTipsState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = SafePurple,
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 3.dp
                                )
                                Text(
                                    text = "Grounding urban safety data via search...",
                                    color = OnSafeTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    is DailyTipsState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = SafeRed,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = state.message,
                                    color = OnSafeTextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { viewModel.fetchDailySafetyTips() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SafePurple),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Retry", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    is DailyTipsState.Success -> {
                        state.tips.forEachIndexed { index, tip ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SafeSurface, shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val icon = when (tip.category.lowercase()) {
                                            "night transit" -> Icons.Default.LocationOn
                                            "digital safety" -> Icons.Default.Lock
                                            "street smartness" -> Icons.Default.GppGood
                                            else -> Icons.Default.GppGood
                                        }
                                        val tint = when (tip.category.lowercase()) {
                                            "night transit" -> SafePurpleLight
                                            "digital safety" -> SafeGreen
                                            "street smartness" -> SafeOrange
                                            else -> SafeAccent
                                        }
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = tip.title,
                                            color = OnSafeText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Category Pill
                                    Box(
                                        modifier = Modifier
                                            .background(SafePurple.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = tip.category.uppercase(),
                                            color = SafePurpleLight,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Text(
                                    text = tip.advice,
                                    color = OnSafeTextMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        tint = SafeGreen.copy(alpha = 0.7f),
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "Source: ${tip.sourceUrl}",
                                        color = SafeGreen.copy(alpha = 0.8f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Simulator & Helper Tools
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
                Text(
                    text = "Testing & Voice Simulation Tools",
                    color = OnSafeText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Voice Trigger Simulator
                    OutlinedButton(
                        onClick = { viewModel.simulateVoiceTrigger() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SafeAccent),
                        border = BorderStroke(1.dp, SafeAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulate Help voice", fontSize = 11.sp)
                    }

                    // Contacts Navigation Shortcut
                    Button(
                        onClick = { onNavigateToContacts() },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeMidnight),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Contacts, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Manage Contacts", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        // 5. Native Safety Helplines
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
                Text(
                    text = "Emergency National Helplines",
                    color = OnSafeText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                // Call Emergency Contact 112
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                            context.startActivity(intent)
                        }
                        .background(SafeSurface, shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalPhone, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("National Emergency Response System", color = OnSafeText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Unified number for instant police dispatch", color = OnSafeTextMuted, fontSize = 11.sp)
                        }
                    }
                    Text("112", color = SafeGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                // Call Women Helpline 1091
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1091"))
                            context.startActivity(intent)
                        }
                        .background(SafeSurface, shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneCallback, contentDescription = null, tint = SafeAccent, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Women Helpline Service", color = OnSafeText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Direct safety hotline support", color = OnSafeTextMuted, fontSize = 11.sp)
                        }
                    }
                    Text("1091", color = SafeAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

// Helper function to animate background flashing during SOS
@Composable
fun repeatTransitionSpec(): RepeatableSpec<Color> {
    return repeatable<Color>(
        iterations = 1000,
        animation = tween(500, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )
}
