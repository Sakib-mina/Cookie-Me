package com.shajin.cookieme.data.model

import java.io.Serializable

data class GiftHistoryModel(
    val id: String = "",
    val senderUid: String = "",
    val senderEmail: String = "",
    val recipientUid: String = "",
    val recipientEmail: String = "",
    val amount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable