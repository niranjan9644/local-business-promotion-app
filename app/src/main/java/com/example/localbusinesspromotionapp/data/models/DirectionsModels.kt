package com.example.localbusinesspromotionapp.data.models

// ─────────────────────────────────────────────────────────────────────
// Routing / Directions Models
// All values come from real OSRM API responses — nothing is hardcoded.
// ─────────────────────────────────────────────────────────────────────

enum class TravelMode(val osrmProfile: String, val label: String) {
    DRIVING("car",  "Driving"),
    WALKING("foot", "Walking")
}

/**
 * Full result from a single OSRM /route/v1 call.
 * @param distanceMeters  total route distance in metres (from OSRM summary)
 * @param durationSeconds total travel time in seconds  (from OSRM summary)
 * @param polylineCoords  ordered list of (lat, lng) pairs decoded from GeoJSON geometry
 * @param steps           turn-by-turn maneuver steps from OSRM legs[0].steps
 */
data class DirectionsResult(
    val distanceMeters: Double,
    val durationSeconds: Double,
    val polylineCoords: List<Pair<Double, Double>>,
    val steps: List<DirectionStep>
)

/**
 * A single turn-by-turn maneuver step from OSRM.
 * @param instruction     human-readable instruction (HTML stripped)
 * @param distanceMeters  step distance in metres
 * @param durationSeconds step duration in seconds
 * @param lat             step start latitude
 * @param lng             step start longitude
 * @param maneuverType    OSRM maneuver type string (e.g. "turn", "straight", "arrive")
 * @param maneuverModifier OSRM modifier (e.g. "left", "right", "slight right")
 */
data class DirectionStep(
    val instruction: String,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val lat: Double,
    val lng: Double,
    val maneuverType: String = "",
    val maneuverModifier: String = ""
)

/** Formatted helpers */
fun Double.toDistanceString(): String = when {
    this >= 1000 -> String.format("%.1f km", this / 1000.0)
    else         -> "${this.toInt()} m"
}

fun Double.toDurationString(): String {
    val totalMin = (this / 60.0).toInt()
    return when {
        totalMin < 1  -> "< 1 min"
        totalMin < 60 -> "$totalMin min"
        else          -> "${totalMin / 60}h ${totalMin % 60}m"
    }
}
