package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.example.data.model.RouteSafetyResponse
import com.example.ui.theme.*

@Composable
fun SafeMapCanvas(
    routeResponse: RouteSafetyResponse?,
    modifier: Modifier = Modifier
) {
    // Pulse animation for risk hotspots
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    // User tracking pulse during route
    val trackingOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tracking"
    )

    // Animated centered radar sweep radius
    val pulseSweepRadius by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 300f, // stable static fallback target inside canvas scope
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(SafeBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Draw Obsidian Dark Grid
            val gridSpacing = 60f
            for (x in 0..(width / gridSpacing).toInt()) {
                drawLine(
                    color = SafeMidnight.copy(alpha = 0.4f),
                    start = Offset(x * gridSpacing, 0f),
                    end = Offset(x * gridSpacing, height),
                    strokeWidth = 1f
                )
            }
            for (y in 0..(height / gridSpacing).toInt()) {
                drawLine(
                    color = SafeMidnight.copy(alpha = 0.4f),
                    start = Offset(0f, y * gridSpacing),
                    end = Offset(width, y * gridSpacing),
                    strokeWidth = 1f
                )
            }

            // 2. Draw Simulated City Streets Outline
            val streetColor = Color(0xFF1E1435)
            val streetStroke = Stroke(width = 30f, miter = 4f)

            // Draw horizontal and vertical city blocks
            drawLine(streetColor, Offset(0f, height * 0.3f), Offset(width, height * 0.3f), strokeWidth = 24f)
            drawLine(streetColor, Offset(0f, height * 0.7f), Offset(width, height * 0.7f), strokeWidth = 24f)
            drawLine(streetColor, Offset(width * 0.25f, 0f), Offset(width * 0.25f, height), strokeWidth = 24f)
            drawLine(streetColor, Offset(width * 0.75f, 0f), Offset(width * 0.75f, height), strokeWidth = 24f)

            // 3. Render Routes if Route Planning is successful
            if (routeResponse != null) {
                val startPoint = Offset(width * 0.25f, height * 0.7f)
                val endPoint = Offset(width * 0.75f, height * 0.3f)

                // --- Safe Route Path (Neon Green) ---
                val safePath = Path().apply {
                    moveTo(startPoint.x, startPoint.y)
                    // Safe route goes around safely via brightly lit main streets
                    lineTo(width * 0.25f, height * 0.3f)
                    lineTo(endPoint.x, endPoint.y)
                }

                // Draw glowing shadow for safe route
                drawPath(
                    path = safePath,
                    color = SafeGreen.copy(alpha = 0.25f),
                    style = Stroke(width = 16f)
                )
                // Draw solid primary safe route line
                drawPath(
                    path = safePath,
                    color = SafeGreen,
                    style = Stroke(width = 8f)
                )

                // --- Alternative Route Path (Amber Orange) ---
                if (routeResponse.alternativeRoute != null) {
                    val altPath = Path().apply {
                        moveTo(startPoint.x, startPoint.y)
                        // Alternative path goes direct through quiet residential roads
                        lineTo(width * 0.75f, height * 0.7f)
                        lineTo(endPoint.x, endPoint.y)
                    }

                    // Draw dashed line for alternative route
                    drawPath(
                        path = altPath,
                        color = SafeOrange,
                        style = Stroke(
                            width = 6f,
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                floatArrayOf(20f, 15f), 0f
                            )
                        )
                    )
                }

                // --- Hotspot Risk Pulses (Glowing Red Hotspots) ---
                routeResponse.hotspots.forEach { hotspot ->
                    // Calculate mapping location using offset multipliers
                    val x = width * 0.5f + (hotspot.longitudeOffset * width * 10).toFloat()
                    val y = height * 0.5f + (hotspot.latitudeOffset * height * 10).toFloat()
                    val hotspotOffset = Offset(
                        x.coerceIn(40f, width - 40f),
                        y.coerceIn(40f, height - 40f)
                    )

                    // Draw radiating risk rings
                    drawCircle(
                        color = SafeRed,
                        radius = pulseRadius,
                        center = hotspotOffset,
                        alpha = pulseAlpha
                    )

                    // Draw solid central risk indicator
                    drawCircle(
                        color = SafeRed,
                        radius = 12f,
                        center = hotspotOffset
                    )

                    // Outer warning halo
                    drawCircle(
                        color = SafeRed.copy(alpha = 0.3f),
                        radius = 18f,
                        center = hotspotOffset,
                        style = Stroke(width = 2f)
                    )
                }

                // --- Animated Live Tracking Dot on Safest Route ---
                val animX = if (trackingOffset < 0.5f) {
                    width * 0.25f
                } else {
                    width * 0.25f + ((trackingOffset - 0.5f) * 2f * (width * 0.5f))
                }
                val animY = if (trackingOffset < 0.5f) {
                    height * 0.7f - (trackingOffset * 2f * (height * 0.4f))
                } else {
                    height * 0.3f
                }
                val livePosition = Offset(animX, animY)

                // Glowing tracker circle
                drawCircle(
                    color = SafeAccent,
                    radius = 12f,
                    center = livePosition
                )
                drawCircle(
                    color = SafeAccent.copy(alpha = 0.4f),
                    radius = 24f,
                    center = livePosition
                )

                // --- Draw Source and Destination Pins ---
                // Source Pin
                drawCircle(color = SafePurpleLight, radius = 10f, center = startPoint)
                drawCircle(color = SafePurple, radius = 6f, center = startPoint)

                // Destination Pin (Star or double ring)
                drawCircle(color = SafeAccent, radius = 14f, center = endPoint, style = Stroke(width = 3f))
                drawCircle(color = SafeAccent, radius = 6f, center = endPoint)

            } else {
                // If no routes are queried yet, draw an elegant, centered radar sweeping indicator
                val center = Offset(width / 2f, height / 2f)
                val radialLimit = (width.coerceAtMost(height) / 2.2f)
                val currentSweep = pulseSweepRadius.coerceAtMost(radialLimit)

                // Draw radiating safety scanner lines
                drawCircle(
                    color = SafePurple.copy(alpha = 0.15f),
                    radius = center.x.coerceAtMost(center.y) * 0.8f,
                    center = center,
                    style = Stroke(width = 2f)
                )
                drawCircle(
                    color = SafePurple.copy(alpha = 0.05f),
                    radius = currentSweep,
                    center = center
                )
                drawCircle(
                    color = SafePurple,
                    radius = 8f,
                    center = center
                )
            }
        }
    }
}
