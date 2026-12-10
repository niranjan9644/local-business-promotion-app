package com.example.localbusinesspromotionapp.data

import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL
import java.net.URLEncoder

/**
 * Repository for Nominatim OSM geocoding (address → lat/lng).
 *
 * Usage policy compliance:
 * - Max 1 request per second (enforced via delay)
 * - Descriptive User-Agent header identifying the app
 * - No bulk-geocoding in tight loops
 * - Only called during business registration, not on every app load
 *
 * See: https://operations.osmfoundation.org/policies/nominatim/
 */
class NominatimRepository {

    private val BASE_URL = "https://nominatim.openstreetmap.org/search"
    // Required by Nominatim usage policy — update email to a real contact before production
    private val USER_AGENT = "LocalBoostApp/1.0 (localboost-support@example.com)"

    /**
     * Convert a text address to [GeoPoint].
     * Returns null if the address cannot be geocoded.
     *
     * Enforces a 1.1s minimum delay per request to respect Nominatim rate limits.
     * Do NOT call this in a loop for many addresses simultaneously.
     */
    suspend fun geocodeAddress(address: String): GeoPoint? = withContext(Dispatchers.IO) {
        try {
            val encoded = URLEncoder.encode(address, "UTF-8")
            val url = "$BASE_URL?q=$encoded&format=json&limit=1&countrycodes=in"

            // Enforce rate limit — Nominatim allows max 1 req/sec
            delay(1_100)

            val response = URL(url)
                .openConnection()
                .apply {
                    connectTimeout = 10_000
                    readTimeout    = 10_000
                    setRequestProperty("User-Agent", USER_AGENT)
                    setRequestProperty("Accept-Language", "en")
                }
                .getInputStream()
                .bufferedReader()
                .readText()

            val results = JSONArray(response)
            if (results.length() == 0) return@withContext null

            val first = results.getJSONObject(0)
            val lat   = first.getDouble("lat")
            val lng   = first.getDouble("lon")
            GeoPoint(lat, lng)
        } catch (e: Exception) {
            null
        }
    }
}
