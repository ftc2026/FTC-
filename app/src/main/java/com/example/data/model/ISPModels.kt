package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriber_account")
data class SubscriberAccount(
    @PrimaryKey val id: Int = 1,
    val name: String = "mithu",
    val clientCode: String = "0057",
    val status: String = "Connected",
    val monthlyBill: Double = 500.00,
    val paid: Double = 0.00,
    val packageName: String = "Govt_Shared(8:1)-5Mbps",
    val expireDate: String = "01-Jul-2026",
    val uploadUsed: String = "2.2 Gb",
    val downloadUsed: String = "15.7 Gb",
    val uptime: String = "3d 13h 5m 6s",
    val location: String = "সাতক্ষীরা সদর",
    val supportPhone: String = "01610485050",
    val routerWifiName: String = "FutureTech_2G/5G",
    val routerPassword: String = "futuretech2026"
)

@Entity(tableName = "payment_history")
data class PaymentHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val date: String,
    val method: String,
    val transactionId: String,
    val status: String = "Success"
)

@Entity(tableName = "support_tickets")
data class SupportTicket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val status: String = "Open"
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val sender: String, // "User" or "Support"
    val timestamp: Long = System.currentTimeMillis()
)
