package com.example.localbusinesspromotionapp.data.models

data class AppNotification(
    val id: String = "",
    val targetUid: String = "all",
    val title: String = "",
    val desc: String = "",
    val icon: String = "⚡",
    val timestamp: Long = System.currentTimeMillis(),
    val isUnread: Boolean = true,
    val type: String = "deal",
    val targetRoute: String = ""
)
