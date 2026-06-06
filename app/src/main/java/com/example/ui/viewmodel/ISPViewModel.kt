package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.ISPRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ISPViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ISPRepository

    val subscriberState: StateFlow<SubscriberAccount?>
    val paymentHistory: StateFlow<List<PaymentHistory>>
    val supportTickets: StateFlow<List<SupportTicket>>
    val chatMessages: StateFlow<List<ChatMessage>>

    // Speed test states
    private val _speedTestRunning = MutableStateFlow(false)
    val speedTestRunning = _speedTestRunning.asStateFlow()

    private val _speedTestPhase = MutableStateFlow("IDLE") // "IDLE", "LATENCY", "DOWNLOAD", "UPLOAD", "COMPLETE"
    val speedTestPhase = _speedTestPhase.asStateFlow()

    private val _speedProgress = MutableStateFlow(0f)
    val speedProgress = _speedProgress.asStateFlow()

    private val _pingMs = MutableStateFlow(0)
    val pingMs = _pingMs.asStateFlow()

    private val _jitterMs = MutableStateFlow(0f)
    val jitterMs = _jitterMs.asStateFlow()

    private val _downloadMbps = MutableStateFlow(0f)
    val downloadMbps = _downloadMbps.asStateFlow()

    private val _uploadMbps = MutableStateFlow(0f)
    val uploadMbps = _uploadMbps.asStateFlow()

    // Real-time ticking Uptime State
    private val _liveUptime = MutableStateFlow("3d 13h 5m 6s")
    val liveUptime = _liveUptime.asStateFlow()

    private var uptimeTimerJob: Job? = null
    private var days = 3
    private var hours = 13
    private var minutes = 5
    private var seconds = 6

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ISPRepository(database.ispDao())

        subscriberState = repository.subscriberState.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        paymentHistory = repository.paymentHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        supportTickets = repository.supportTickets.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        chatMessages = repository.chatMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Prepopulate data if database is brand new
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
            
            // Extract baseline uptime counter if found (or use default 3d 13h 5m 6s)
            startUptimeCounter()
        }
    }

    private fun startUptimeCounter() {
        uptimeTimerJob?.cancel()
        uptimeTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                seconds++
                if (seconds >= 60) {
                    seconds = 0
                    minutes++
                    if (minutes >= 60) {
                        minutes = 0
                        hours++
                        if (hours >= 24) {
                            hours = 0
                            days++
                        }
                    }
                }
                _liveUptime.value = "${days}d ${hours}h ${minutes}m ${seconds}s"
            }
        }
    }

    fun makePayment(amount: Double, method: String, transactionId: String) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH)
            val currentDate = dateFormat.format(Date())
            
            val payment = PaymentHistory(
                amount = amount,
                date = currentDate,
                method = method,
                transactionId = transactionId.ifBlank { "FTC" + (100000..999999).random().toString() },
                status = "Success"
            )
            repository.addPayment(payment)
        }
    }

    fun changePackage(packageName: String, monthlyBill: Double) {
        viewModelScope.launch {
            val current = subscriberState.value ?: SubscriberAccount()
            repository.updateSubscriber(
                current.copy(
                    packageName = packageName,
                    monthlyBill = monthlyBill
                )
            )
        }
    }

    fun updateWifiSettings(ssid: String, pass: String) {
        viewModelScope.launch {
            val current = subscriberState.value ?: SubscriberAccount()
            repository.updateSubscriber(
                current.copy(
                    routerWifiName = ssid,
                    routerPassword = pass
                )
            )
        }
    }

    fun createTicket(title: String, description: String) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH)
            val currentDate = dateFormat.format(Date())
            
            val ticket = SupportTicket(
                title = title,
                description = description,
                date = currentDate,
                status = "Open"
            )
            repository.addTicket(ticket)
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val userMsg = ChatMessage(text = text, sender = "User")
            repository.addChatMessage(userMsg)
            
            // Trigger Smart Responder response delay
            delay(1200L)
            val responseText = generateSmartResponse(text)
            val operatorMsg = ChatMessage(text = responseText, sender = "Support")
            repository.addChatMessage(operatorMsg)
        }
    }

    fun resetChatHistory() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    private fun generateSmartResponse(userInput: String): String {
        val query = userInput.lowercase()
        return when {
            query.contains("পেমেন্ট") || query.contains("বিল") || query.contains("টাকা") || query.contains("পয়সা") || query.contains("pay") || query.contains("bill") -> {
                "পেমেন্ট করতে আমাদের অ্যাপের 'Recharge / Pay' অপশনটি বেছে নিন। সেখানে আপনি বিকাশ (bKash), রকেট (Rocket), নগদ (Nagad) অথবা যেকোনো কার্ডের মাধ্যমে নিরাপদ সংযোগে মাসিক ইন্টারনেট বিল পরিশোধ করতে পারবেন। বিল দেয়ার পর সাথে সাথেই আপনার অ্যাকাউন্ট একটিভ হয়ে যাবে।"
            }
            query.contains("প্যাকেজ") || query.contains("স্পিড") || query.contains("স্লো") || query.contains("slow") || query.contains("স্পীড") || query.contains("নেট") || query.contains("চলছে না") -> {
                "আপনার নেটওয়ার্ক স্পিড স্লো মনে হলে দয়া করে রাউটারটি ৫ সেকেন্ড বন্ধ করে পুনরায় চালু করুন। আমাদের অফার করা আকর্ষণীয় স্পিড প্যাকেজ দেখতে হোমপেইজের 'Internet Packages' বাটনে চাপ দিন। কোনো অভিযোগ থাকলে আপনি সরাসরি এপ্লিকেশনের 'Create Ticket' দিয়ে কমপ্লেন দাখিল করতে পারেন।"
            }
            query.contains("সাপোর্ট") || query.contains("কন্টাক্ট") || query.contains("নাম্বার") || query.contains("ফোন") || query.contains("মোবাইল") || query.contains("0161") || query.contains("নাম্বার") -> {
                "আমাদের অফিসিয়াল কাস্টমার কন্টাক্ট মোবাইল নাম্বার01610485050। আপনি সকাল ৮টা হতে রাত ১১টা পর্যন্ত সরাসরি ক্যাবল বা ইন্টারনেট সক্রান্ত তথ্যের জন্য কল করতে পারেন।"
            }
            query.contains("লোকেশন") || query.contains("সাতক্ষীরা") || query.contains("অফিস") || query.contains("ঠিকানা") || query.contains("সদর") || query.contains("satkhira") -> {
                "আমাদের প্রধান কার্যালয়ের ঠিকানা: সাতক্ষীরা সদর, সাতক্ষীরা জেলা। খুলনা বিভাগের গ্রাহকদের সেবায় সাতক্ষীরা সদরে আমরা ২৪/৭ নিরবচ্ছিন্ন সেবা প্রদানে বদ্ধপরিকর!"
            }
            query.contains("পাসওয়ার্ড") || query.contains("ওয়াইফাই") || query.contains("wifi") || query.contains("password") || query.contains("ssid") -> {
                "আপনার পাসওয়ার্ড বা ওয়াইফাই এর নাম পরিবর্তন করতে হোম পেজে 'Change Password' ক্লিক করুন। রাউটার সেটিংসে লগইন না করেই এখান থেকে সহজেই পরিবর্তন সেভ করতে পারবেন।"
            }
            else -> {
                "আপনার সুন্দর বার্তার জন্য ধন্যবাদ! সাতক্ষীরা সদর হেডকোয়ার্টার্স থেকে কোনো জরুরি ইন্টারনেট সহায়তার জন্য সরাসরি কল দিন আমাদের কাস্টমার হটলাইনেঃ 01610485050। আমরা আপনাদের সব সমস‍্যায় দ্রুততম টিম পাঠাতে প্রস্তুত।"
            }
        }
    }

    fun startSpeedTest() {
        if (_speedTestRunning.value) return
        _speedTestRunning.value = true
        _speedTestPhase.value = "LATENCY"
        _speedProgress.value = 0f
        _pingMs.value = 0
        _jitterMs.value = 0f
        _downloadMbps.value = 0f
        _uploadMbps.value = 0f

        viewModelScope.launch {
            // 1. Latency test phase
            for (i in 1..10) {
                delay(120L)
                _pingMs.value = (10..15).random()
                _jitterMs.value = (10..22).random().toFloat() / 10f
                _speedProgress.value = i / 10f * 0.2f
            }

            // 2. Download speed phase
            _speedTestPhase.value = "DOWNLOAD"
            val targetDownload = (15..32).random().toFloat() + ((1..9).random().toFloat() / 10f)
            val steps = 25
            for (i in 1..steps) {
                delay(100L)
                val progressRatio = i.toFloat() / steps.toFloat()
                _speedProgress.value = 0.2f + (progressRatio * 0.5f)
                
                // Add natural speed scale bounce
                val tempSpeed = targetDownload * (0.4f + (progressRatio * 0.6f)) + ((0..15).random().toFloat() / 10f - 0.75f)
                _downloadMbps.value = maxOf(0.1f, tempSpeed)
            }
            _downloadMbps.value = targetDownload // Lock in final speed

            // 3. Upload speed phase
            _speedTestPhase.value = "UPLOAD"
            val targetUpload = (12..25).random().toFloat() + ((1..9).random().toFloat() / 10f)
            for (i in 1..steps) {
                delay(100L)
                val progressRatio = i.toFloat() / steps.toFloat()
                _speedProgress.value = 0.7f + (progressRatio * 0.3f)
                
                // Add natural scale bounce
                val tempSpeed = targetUpload * (0.3f + (progressRatio * 0.7f)) + ((0..12).random().toFloat() / 10f - 0.6f)
                _uploadMbps.value = maxOf(0.1f, tempSpeed)
            }
            _uploadMbps.value = targetUpload // Lock in final speed

            // Complete
            _speedTestPhase.value = "COMPLETE"
            _speedProgress.value = 1.0f
            delay(500L)
            _speedTestRunning.value = false
        }
    }
}
