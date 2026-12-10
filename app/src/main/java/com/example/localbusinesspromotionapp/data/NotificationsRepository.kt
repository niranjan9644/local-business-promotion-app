package com.example.localbusinesspromotionapp.data

import android.content.Context
import android.util.Log
import com.example.localbusinesspromotionapp.data.models.AppNotification
import com.example.localbusinesspromotionapp.utils.NotificationHelper
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotificationsRepository {
    private val db = Firebase.firestore
    private val TAG = "NotificationsRepository"

    /**
     * Real-time Cloud Firestore snapshot listener flow.
     * Listens for changes in "notifications" collection and triggers system notifications on new items!
     */
    fun getNotificationsRealtimeFlow(context: Context, userUid: String = ""): Flow<List<AppNotification>> = callbackFlow {
        NotificationHelper.createNotificationChannel(context)

        var isInitialLoad = true

        val query = db.collection("notifications")
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val listener: ListenerRegistration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Error in real-time notifications listener: ${error.message}", error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val notifications = snapshot.documents.mapNotNull { doc ->
                    val id = doc.id
                    val targetUid = doc.getString("targetUid") ?: "all"
                    val title = doc.getString("title") ?: ""
                    val desc = doc.getString("desc") ?: ""
                    val icon = doc.getString("icon") ?: "⚡"
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val isUnread = doc.getBoolean("isUnread") ?: true
                    val type = doc.getString("type") ?: "deal"
                    val targetRoute = doc.getString("targetRoute") ?: ""

                    if (targetUid == "all" || targetUid == userUid || userUid.isBlank()) {
                        AppNotification(id, targetUid, title, desc, icon, timestamp, isUnread, type, targetRoute)
                    } else null
                }

                // Fire System Push Notification on new real-time items
                if (!isInitialLoad) {
                    for (dc in snapshot.documentChanges) {
                        if (dc.type == DocumentChange.Type.ADDED) {
                            val title = dc.document.getString("title") ?: "New Alert"
                            val desc = dc.document.getString("desc") ?: "You have a new notification"
                            NotificationHelper.showSystemNotification(context, title, desc, dc.document.id.hashCode())
                        }
                    }
                }
                isInitialLoad = false

                trySend(notifications)
            }
        }

        awaitClose {
            Log.d(TAG, "Closing real-time notifications listener")
            listener.remove()
        }
    }

    suspend fun markAsRead(id: String) {
        try {
            db.collection("notifications").document(id).update("isUnread", false).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to mark notification read: ${e.message}")
        }
    }

    suspend fun markAllAsRead() {
        try {
            val snapshot = db.collection("notifications").whereEqualTo("isUnread", true).get().await()
            val batch = db.batch()
            for (doc in snapshot.documents) {
                batch.update(doc.reference, "isUnread", false)
            }
            batch.commit().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to mark all read: ${e.message}")
        }
    }

    suspend fun sendNotification(title: String, desc: String, icon: String = "⚡", type: String = "deal"): Result<Unit> {
        return try {
            val docRef = db.collection("notifications").document()
            val notificationData = hashMapOf(
                "id" to docRef.id,
                "targetUid" to "all",
                "title" to title,
                "desc" to desc,
                "icon" to icon,
                "timestamp" to System.currentTimeMillis(),
                "isUnread" to true,
                "type" to type
            )
            docRef.set(notificationData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send notification: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun seedInitialNotificationsIfEmpty() {
        try {
            val snapshot = db.collection("notifications").limit(1).get().await()
            if (snapshot.isEmpty) {
                val sampleNotifications = listOf(
                    AppNotification(
                        title = "Flash deal nearby! ⚡",
                        desc = "Brew & Bloom: 20% off all drinks for the next 2 hours.",
                        icon = "⚡",
                        timestamp = System.currentTimeMillis() - 1000 * 60 * 15,
                        isUnread = true,
                        type = "deal"
                    ),
                    AppNotification(
                        title = "New review reply ★",
                        desc = "Pizzeria Roma replied to your review: \"Thanks for the kind words!\"",
                        icon = "★",
                        timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
                        isUnread = true,
                        type = "review"
                    ),
                    AppNotification(
                        title = "3 new spots near you 📍",
                        desc = "A bookstore, a salon and a bakery just joined LocalBoost!",
                        icon = "📍",
                        timestamp = System.currentTimeMillis() - 1000 * 60 * 240,
                        isUnread = false,
                        type = "merchant"
                    )
                )

                for (n in sampleNotifications) {
                    val doc = db.collection("notifications").document()
                    doc.set(
                        hashMapOf(
                            "id" to doc.id,
                            "targetUid" to "all",
                            "title" to n.title,
                            "desc" to n.desc,
                            "icon" to n.icon,
                            "timestamp" to n.timestamp,
                            "isUnread" to n.isUnread,
                            "type" to n.type
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to seed notifications: ${e.message}")
        }
    }
}
