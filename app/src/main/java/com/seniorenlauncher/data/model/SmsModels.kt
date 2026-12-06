package com.seniorenlauncher.data.model

data class SmsMessage(
    val id: Long,
    val address: String,
    val body: String,
    val timestamp: Long,
    val isSent: Boolean,
    val isRead: Boolean,
    /** Local file of a Telegram photo in this message (downloaded), or null. */
    val imagePath: String? = null
)

data class Conversation(
    val address: String,
    val snippet: String,
    val date: Long,
    val contactName: String? = null,
    val threadId: Long = 0,
    val isRead: Boolean = true,
    val unreadCount: Int = 0
)
