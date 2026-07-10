package com.example.data.model

data class RouteSafetyResponse(
    val source: String,
    val destination: String,
    val overallSafetyScore: Int,
    val overallRiskAssessment: String,
    val safeRoute: RouteDetail,
    val alternativeRoute: RouteDetail?,
    val hotspots: List<HotspotDetail>
)

data class RouteDetail(
    val name: String,
    val description: String,
    val safetyScore: Int,
    val lightingRating: String,
    val crimeRiskText: String,
    val directions: List<String> = emptyList()
)

data class HotspotDetail(
    val name: String,
    val riskLevel: String, // High, Medium, Low
    val lighting: String, // Good, Fair, Poor
    val description: String,
    val latitudeOffset: Double,
    val longitudeOffset: Double
)
