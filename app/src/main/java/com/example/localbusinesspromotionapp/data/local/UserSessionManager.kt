package com.example.localbusinesspromotionapp.data.local

import android.content.Context
import android.content.SharedPreferences

object UserSessionManager {
    private const val PREF_NAME = "localboost_user_session"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_ROLE = "user_role"
    private const val KEY_USER_LOCATION = "user_location"
    private const val KEY_PROFILE_PHOTO_BASE64 = "profile_photo_base64"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveSession(context: Context, email: String, name: String = "", role: String = "shopper") {
        getPreferences(context).edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_EMAIL, email)
            if (name.isNotBlank()) {
                putString(KEY_USER_NAME, name)
            }
            putString(KEY_USER_ROLE, role)
            apply()
        }
    }

    fun setUserRole(context: Context, role: String) {
        getPreferences(context).edit().putString(KEY_USER_ROLE, role).apply()
    }

    fun saveProfilePhoto(context: Context, base64Photo: String?) {
        if (!base64Photo.isNullOrBlank()) {
            getPreferences(context).edit().putString(KEY_PROFILE_PHOTO_BASE64, base64Photo).apply()
        }
    }

    fun getProfilePhoto(context: Context): String? {
        return getPreferences(context).getString(KEY_PROFILE_PHOTO_BASE64, null)
    }

    fun saveUserLocation(context: Context, locationName: String, lat: Double = 0.0, lng: Double = 0.0) {
        if (locationName.isNotBlank()) {
            val editor = getPreferences(context).edit()
            editor.putString(KEY_USER_LOCATION, locationName)
            if (lat != 0.0 && lng != 0.0) {
                editor.putFloat("user_lat", lat.toFloat())
                editor.putFloat("user_lng", lng.toFloat())
            }
            editor.apply()
        }
    }

    fun getUserLocation(context: Context): String {
        return getPreferences(context).getString(KEY_USER_LOCATION, "Central District, Chennai") ?: "Central District, Chennai"
    }

    fun getUserCoordinates(context: Context): Pair<Double, Double> {
        val prefs = getPreferences(context)
        val lat = prefs.getFloat("user_lat", 13.0827f).toDouble() // Default Chennai lat
        val lng = prefs.getFloat("user_lng", 80.2707f).toDouble() // Default Chennai lng
        return Pair(lat, lng)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserEmail(context: Context): String {
        return getPreferences(context).getString(KEY_USER_EMAIL, "") ?: ""
    }

    fun getUserName(context: Context): String {
        return getPreferences(context).getString(KEY_USER_NAME, "") ?: ""
    }

    fun getUserRole(context: Context): String {
        val role = getPreferences(context).getString(KEY_USER_ROLE, "customer") ?: "customer"
        return if (role.equals("shopper", ignoreCase = true)) "customer" else role
    }

    fun addRecentlyViewedBusiness(context: Context, businessId: String) {
        if (businessId.isBlank()) return
        val current = getRecentlyViewedBusinesses(context).toMutableList()
        current.remove(businessId)
        current.add(0, businessId)
        val trimmed = current.take(10).joinToString(",")
        getPreferences(context).edit().putString("recently_viewed_biz", trimmed).apply()
    }

    fun getRecentlyViewedBusinesses(context: Context): List<String> {
        val raw = getPreferences(context).getString("recently_viewed_biz", "") ?: ""
        return if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }
    }

    fun isFavorite(context: Context, businessId: String): Boolean {
        if (businessId.isBlank()) return false
        val favs = getFavoriteIds(context)
        return favs.contains(businessId)
    }

    fun getFavoriteIds(context: Context): Set<String> {
        val raw = getPreferences(context).getString("favorite_business_ids", "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split(",").filter { it.isNotBlank() }.toSet()
    }

    fun hasModifiedFavorites(context: Context): Boolean {
        return getPreferences(context).getBoolean("has_modified_favorites", false)
    }

    fun toggleFavorite(context: Context, businessId: String, name: String = "", desc: String = "", icon: String = "🏪"): Boolean {
        if (businessId.isBlank()) return false
        val favSet = getFavoriteIds(context).toMutableSet()
        val isFavNow: Boolean
        if (favSet.contains(businessId)) {
            favSet.remove(businessId)
            isFavNow = false
        } else {
            favSet.add(businessId)
            isFavNow = true
        }
        getPreferences(context).edit()
            .putString("favorite_business_ids", favSet.joinToString(","))
            .putBoolean("has_modified_favorites", true)
            .apply()
        saveFavoriteDetails(context, businessId, name, desc, icon, isFavNow)

        try {
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                val docRef = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("users").document(uid).collection("saved").document(businessId)
                if (isFavNow) {
                    val map = hashMapOf(
                        "name" to name,
                        "desc" to desc,
                        "icon" to icon,
                        "iconBgHex" to "#0A1128",
                        "badge" to "FAVOURITE"
                    )
                    docRef.set(map)
                } else {
                    docRef.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return isFavNow
    }

    private fun saveFavoriteDetails(context: Context, id: String, name: String, desc: String, icon: String, isFav: Boolean) {
        try {
            val prefs = getPreferences(context)
            val raw = prefs.getString("favorite_business_models", "[]") ?: "[]"
            val array = org.json.JSONArray(raw)
            val list = mutableListOf<org.json.JSONObject>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                if (obj.optString("id") != id) {
                    list.add(obj)
                }
            }
            if (isFav && name.isNotBlank()) {
                val newObj = org.json.JSONObject().apply {
                    put("id", id)
                    put("name", name)
                    put("desc", desc)
                    put("icon", icon)
                    put("iconBgHex", "#0A1128")
                }
                list.add(0, newObj)
            }
            val newArray = org.json.JSONArray()
            list.forEach { newArray.put(it) }
            prefs.edit().putString("favorite_business_models", newArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getFavoriteModels(context: Context): List<com.example.localbusinesspromotionapp.data.models.SavedItemModel> {
        val list = mutableListOf<com.example.localbusinesspromotionapp.data.models.SavedItemModel>()
        try {
            val raw = getPreferences(context).getString("favorite_business_models", "[]") ?: "[]"
            val array = org.json.JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    com.example.localbusinesspromotionapp.data.models.SavedItemModel(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        desc = obj.optString("desc"),
                        badge = "FAVOURITE",
                        icon = obj.optString("icon", "🏪"),
                        iconBgHex = obj.optString("iconBgHex", "#0A1128")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun shouldShowWelcomeToday(context: Context): Boolean {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val lastDate = getPreferences(context).getString("last_welcome_date", "") ?: ""
        return lastDate != today
    }

    fun markWelcomeShownToday(context: Context) {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        getPreferences(context).edit().putString("last_welcome_date", today).apply()
    }

    fun setGeofenceNotification(context: Context, enabled: Boolean) {
        getPreferences(context).edit().putBoolean("geofence_deals_notify", enabled).apply()
    }

    fun isGeofenceNotificationEnabled(context: Context): Boolean {
        return getPreferences(context).getBoolean("geofence_deals_notify", false)
    }

    fun clearSession(context: Context) {
        getPreferences(context).edit().clear().apply()
    }
}
