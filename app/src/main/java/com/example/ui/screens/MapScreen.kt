package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SafeMapCanvas
import com.example.ui.theme.*
import com.example.ui.viewmodel.RouteState
import com.example.ui.viewmodel.SafeStepsViewModel

@Composable
fun MapScreen(viewModel: SafeStepsViewModel) {
    var source by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    
    val routeState by viewModel.routeState.collectAsState()
    val scrollState = rememberScrollState()

    val currentLat by viewModel.currentLatitude.collectAsState()
    val currentLng by viewModel.currentLongitude.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SafeBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Title Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                tint = SafeGreen,
                modifier = Modifier
                    .size(44.dp)
                    .background(SafeCard, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            )
            Column {
                Text("Smart Safety Maps", color = OnSafeText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Gemini AI + ML Dynamic Route Safety Scoring", color = OnSafeTextMuted, fontSize = 12.sp)
            }
        }

        // 2. Input Fields Card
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
                Text("Plan Safe Journey", color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("Starting Location", color = OnSafeTextMuted) },
                    leadingIcon = { Icon(Icons.Default.MyLocation, contentDescription = null, tint = SafeGreen) },
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                viewModel.fetchCurrentLocation()
                                source = "Current Location (${String.format(java.util.Locale.US, "%.4f", currentLat)}, ${String.format(java.util.Locale.US, "%.4f", currentLng)})"
                            }
                        ) {
                            Text("Use GPS", color = SafePurpleLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("route_source_input"),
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
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination", color = OnSafeTextMuted) },
                    leadingIcon = { Icon(Icons.Default.PinDrop, contentDescription = null, tint = SafeRed) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("route_destination_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafePurple,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedTextColor = OnSafeText,
                        unfocusedTextColor = OnSafeText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (routeState is RouteState.Success) {
                        OutlinedButton(
                            onClick = {
                                viewModel.clearRouteSafety()
                                source = ""
                                destination = ""
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSafeTextMuted),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                        ) {
                            Text("Clear", fontSize = 13.sp)
                        }
                    }

                    Button(
                        onClick = { viewModel.calculateRouteSafety(source, destination) },
                        modifier = Modifier.weight(2f),
                        colors = ButtonDefaults.buttonColors(containerColor = SafePurple),
                        shape = RoundedCornerShape(10.dp),
                        enabled = routeState !is RouteState.Loading
                    ) {
                        Icon(Icons.Default.Route, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Score Routes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // 2b. Live Location & GPS Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = SafeCard),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(SafeGreen, shape = CircleShape)
                    )
                    Column {
                        Text(
                            text = "Live GPS Access",
                            color = OnSafeText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Lat: ${String.format(java.util.Locale.US, "%.5f", currentLat)}°, Lng: ${String.format(java.util.Locale.US, "%.5f", currentLng)}°",
                            color = OnSafeTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.fetchCurrentLocation()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = SafePurpleLight)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Refresh GPS", fontSize = 12.sp)
                    }
                }
            }
        }

        // 3. Map Canvas Render
        val activeResponse = (routeState as? RouteState.Success)?.response
        SafeMapCanvas(
            routeResponse = activeResponse,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        )

        // 4. Loading, Success or Error overlays
        when (val state = routeState) {
            is RouteState.Idle -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SafeCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Enter your starting point and destination to trigger the ML Random Forest safety scoring system and overlay safe pathways on our interactive map.",
                        color = OnSafeTextMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            is RouteState.Loading -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SafeCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = SafePurple)
                        Text(
                            text = "Analyzing crime trends, street lighting coverage, and ground reports with Gemini Search Grounding...",
                            color = OnSafeText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is RouteState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SafeRed.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.message,
                        color = Color.White,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is RouteState.Success -> {
                val res = state.response
                
                // Safety score gauge Card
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
                            Column {
                                Text("OVERALL SAFETY RATING", color = OnSafeTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(res.overallRiskAssessment, color = if (res.overallSafetyScore >= 75) SafeGreen else SafeOrange, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(
                                        color = if (res.overallSafetyScore >= 75) SafeGreen.copy(alpha = 0.15f) else SafeOrange.copy(alpha = 0.15f),
                                        shape = CircleShape
                                    )
                            ) {
                                Text(
                                    text = "${res.overallSafetyScore}",
                                    color = if (res.overallSafetyScore >= 75) SafeGreen else SafeOrange,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                        }

                        Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)                        // Safest Route details
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.GppGood, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(res.safeRoute.name, color = OnSafeText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(res.safeRoute.description, color = OnSafeTextMuted, fontSize = 12.sp, lineHeight = 16.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text("Lighting: ${res.safeRoute.lightingRating}", color = SafeGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Score: ${res.safeRoute.safetyScore}/100", color = SafeGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                if (res.safeRoute.directions.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("PEDESTRIAN NAVIGATION STEPS", color = OnSafeText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        res.safeRoute.directions.forEachIndexed { index, step ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .background(SafeGreen.copy(alpha = 0.15f), shape = CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("${index + 1}", color = SafeGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Text(step, color = OnSafeTextMuted, fontSize = 12.sp, lineHeight = 16.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
 
                        // Alternative Route details if available
                        if (res.alternativeRoute != null) {
                            Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
 
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.AltRoute, contentDescription = null, tint = SafeOrange, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(res.alternativeRoute.name, color = OnSafeText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(res.alternativeRoute.description, color = OnSafeTextMuted, fontSize = 12.sp, lineHeight = 16.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Text("Lighting: ${res.alternativeRoute.lightingRating}", color = SafeOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("Score: ${res.alternativeRoute.safetyScore}/100", color = SafeOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    if (res.alternativeRoute.directions.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("ALTERNATIVE ROUTE STEPS", color = OnSafeText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(top = 6.dp)
                                        ) {
                                            res.alternativeRoute.directions.forEachIndexed { index, step ->
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.Top,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .background(SafeOrange.copy(alpha = 0.15f), shape = CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text("${index + 1}", color = SafeOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    Text(step, color = OnSafeTextMuted, fontSize = 12.sp, lineHeight = 16.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Hotspots / Risks Alerts list Card
                if (res.hotspots.isNotEmpty()) {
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Error, contentDescription = null, tint = SafeRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Risk Hotspots Detected", color = OnSafeText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }

                            res.hotspots.forEach { hotspot ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SafeSurface, shape = RoundedCornerShape(10.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(hotspot.name, color = OnSafeText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(hotspot.description, color = OnSafeTextMuted, fontSize = 11.sp, lineHeight = 15.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text("Risk: ${hotspot.riskLevel}", color = SafeRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("Lighting: ${hotspot.lighting}", color = SafeRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
