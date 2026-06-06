package com.example.data.repository

import com.example.data.dao.ISPDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ISPRepository(private val ispDao: ISPDao) {
    val subscriberState: Flow<SubscriberAccount?> = ispDao.getSubscriberAccount()
    val paymentHistory: Flow<List<PaymentHistory>> = ispDao.getPaymentHistory()
    val supportTickets: Flow<List<SupportTicket>> = ispDao.getSupportTickets()
    val chatMessages: Flow<List<ChatMessage>> = ispDao.getChatMessages()

    suspend fun prepopulateIfEmpty() {
        val current = subscriberState.firstOrNull()
        if (current == null) {
            // Prepopulate Subscriber
            ispDao.insertOrUpdateSubscriber(
                SubscriberAccount(
                    id = 1,
                    name = "mithu",
                    clientCode = "0057",
                    status = "Connected",
                    monthlyBill = 500.00,
                    paid = 0.00,
                    packageName = "Govt_Shared(8:1)-5Mbps",
                    expireDate = "01-Jul-2026",
                    uploadUsed = "2.2 Gb",
                    downloadUsed = "15.7 Gb",
                    uptime = "3d 13h 5m 6s",
                    location = "সাতক্ষীরা সদর",
                    supportPhone = "01610485050",
                    routerWifiName = "FutureTech_2G/5G",
                    routerPassword = "futuretech2026"
                )
            )

            // Prepopulate some historic payments
            ispDao.insertPayment(
                PaymentHistory(
                    amount = 500.00,
                    date = "01-May-2026",
                    method = "bKash",
                    transactionId = "BKSH723DXM90"
                )
            )
            ispDao.insertPayment(
                PaymentHistory(
                    amount = 500.00,
                    date = "01-Apr-2026",
                    method = "Nagad",
                    transactionId = "NGD1923KSP72"
                )
            )

            // Prepopulate some historic support tickets
            ispDao.insertTicket(
                SupportTicket(
                    title = "Wifi Signal Issue in Bed Room",
                    description = "Signals are a bit low in the third room. Our router is single band.",
                    date = "15-May-2026",
                    status = "Resolved"
                )
            )

            // Prepopulate custom initial chat support greetings in Bengali since the request of the user is in Bengali
            ispDao.insertChatMessage(
                ChatMessage(
                    text = "আসসালামু আলাইকুম! Future Tech Communication এ স্বাগতম। আমি আপনাকে কীভাবে সাহায্য করতে পারি? আপনার পেমেন্ট, প্যাকেজ পরিবর্তন বা নেটওয়ার্ক সাপোর্ট সংক্রান্ত যেকোনো প্রশ্ন এখানে করতে পারেন।",
                    sender = "Support",
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 5 // 5 minutes ago
                )
            )
        }
    }

    suspend fun updateSubscriber(account: SubscriberAccount) {
        ispDao.insertOrUpdateSubscriber(account)
    }

    suspend fun addPayment(payment: PaymentHistory) {
        ispDao.insertPayment(payment)
        // Also update the subscriber's paid amount locally
        val current = subscriberState.firstOrNull() ?: SubscriberAccount()
        val newPaid = current.paid + payment.amount
        ispDao.insertOrUpdateSubscriber(current.copy(paid = newPaid))
    }

    suspend fun addTicket(ticket: SupportTicket) {
        ispDao.insertTicket(ticket)
    }

    suspend fun addChatMessage(message: ChatMessage) {
        ispDao.insertChatMessage(message)
    }

    suspend fun clearChat() {
        ispDao.clearChatHistory()
        // Insert greeting again
        ispDao.insertChatMessage(
            ChatMessage(
                text = "আসসালামু আলাইকুম! Future Tech Communication এ স্বাগতম। আমি আপনাকে কীভাবে সাহায্য করতে পারি? আপনার পেমেন্ট, প্যাকেজ পরিবর্তন বা নেটওয়ার্ক সাপোর্ট সংক্রান্ত যেকোনো প্রশ্ন এখানে করতে পারেন।",
                sender = "Support",
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
