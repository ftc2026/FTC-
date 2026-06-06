package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ISPDao {
    @Query("SELECT * FROM subscriber_account WHERE id = 1 LIMIT 1")
    fun getSubscriberAccount(): Flow<SubscriberAccount?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSubscriber(subscriberAccount: SubscriberAccount)

    @Query("SELECT * FROM payment_history ORDER BY id DESC")
    fun getPaymentHistory(): Flow<List<PaymentHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentHistory)

    @Query("SELECT * FROM support_tickets ORDER BY id DESC")
    fun getSupportTickets(): Flow<List<SupportTicket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicket)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}
