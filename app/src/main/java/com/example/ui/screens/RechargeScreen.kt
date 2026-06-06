package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.ISPViewModel
import java.util.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RechargeScreen(
    viewModel: ISPViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val subscriberState by viewModel.subscriberState.collectAsStateWithLifecycle()
    
    val dues = subscriberState?.monthlyBill ?: 500.00
    
    var rechargeAmount by remember { mutableStateOf(dues.toInt().toString()) }
    var selectedMethod by remember { mutableStateOf("bKash") }
    
    var showOtpDialog by remember { mutableStateOf(false) }
    var inputOtp by remember { mutableStateOf("") }
    var inputPin by remember { mutableStateOf("") }
    
    var showSuccessDialog by remember { mutableStateOf(false) }
    var finalTrxId by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recharge & Pay Bill", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("recharge_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2A5C9B))
            )
        },
        containerColor = Color(0xFFF4F7FC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Outstanding Bill Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "আপনার মাসিক বকেয়া বিল",
                            fontSize = 13.sp,
                            color = Color(0xFF1E88E5),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${String.format(Locale.ENGLISH, "%.2f", dues)}",
                            fontSize = 26.sp,
                            color = Color(0xFF1565C0),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Button(
                        onClick = { rechargeAmount = dues.toInt().toString() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("সবটুকু পরিশোধ", fontSize = 11.sp, color = Color.White)
                    }
                }
            }

            // Input Amount Layout
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "পরিশোধের পরিমাণ লিখুন (টাকা)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rechargeAmount,
                        onValueChange = { rechargeAmount = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amount_input"),
                        leadingIcon = {
                            Text("৳", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2A5C9B),
                            unfocusedBorderColor = Color(0xFFDDDDDD)
                        )
                    )
                }
            }

            // Choose Payment Method Layout
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "পেমেন্ট গেটওয়ে সিলেক্ট করুন",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    MethodSelector(
                        name = "bKash (বিকাশ)",
                        desc = "instant activation via bKash payment helper",
                        icon = Icons.Default.Payments,
                        iconBg = Color(0xFFE91E63),
                        isSelected = selectedMethod == "bKash",
                        onClick = { selectedMethod = "bKash" }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MethodSelector(
                        name = "Nagad (নগদ)",
                        desc = "safe and simple Nagad mobile checkout",
                        icon = Icons.Default.Payments,
                        iconBg = Color(0xFFFF5722),
                        isSelected = selectedMethod == "Nagad",
                        onClick = { selectedMethod = "Nagad" }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MethodSelector(
                        name = "Rocket (রকেট)",
                        desc = "DBBL Rocket automatic integration banking",
                        icon = Icons.Default.Payments,
                        iconBg = Color(0xFF8E24AA),
                        isSelected = selectedMethod == "Rocket",
                        onClick = { selectedMethod = "Rocket" }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MethodSelector(
                        name = "Credit / Debit Card",
                        desc = "Visa, Mastercard, Amex, DBBL Nexus etc.",
                        icon = Icons.Default.CreditCard,
                        iconBg = Color(0xFF009688),
                        isSelected = selectedMethod == "Card",
                        onClick = { selectedMethod = "Card" }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pay Button
            Button(
                onClick = {
                    val amt = rechargeAmount.toDoubleOrNull()
                    if (amt == null || amt <= 0) {
                        Toast.makeText(context, "সঠিক টাকার পরিমাণ লিখুন!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Open OTP verification
                        showOtpDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pay_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5C9B)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = "৳ $rechargeAmount বিল পরিশোধ করুন",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // OTP and PIN Simulation Dialog
    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { showOtpDialog = false },
            title = {
                Text(
                    text = "$selectedMethod পেমেন্ট গেটওয়ে",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF333333)
                )
            },
            text = {
                Column {
                    Text(
                        text = "আপনার $selectedMethod নম্বর বসিয়ে পেমেন্ট ভেরিফাই করুন।",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inputOtp,
                        onValueChange = { inputOtp = it },
                        label = { Text("মোবাইল নম্বর / কার্ড নম্বর") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("otp_number_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputPin,
                        onValueChange = { inputPin = it },
                        label = { Text("গোপন পিন কোড") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("otp_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputOtp.isNotBlank() && inputPin.isNotBlank()) {
                            val amt = rechargeAmount.toDoubleOrNull() ?: 500.00
                            finalTrxId = selectedMethod.uppercase().take(3) + (100000..999999).random()
                            
                            viewModel.makePayment(
                                amount = amt,
                                method = selectedMethod,
                                transactionId = finalTrxId
                            )
                            
                            showOtpDialog = false
                            showSuccessDialog = true
                            inputOtp = ""
                            inputPin = ""
                        } else {
                            Toast.makeText(context, "সবগুলো ইনপুট সঠিকভাবে পূরণ করুন!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5C9B)),
                    modifier = Modifier.testTag("otp_confirm_button")
                ) {
                    Text("অনুমোদন করুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Success Screen Dialogue
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { 
                showSuccessDialog = false
                onNavigateBack()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2ECC71),
                    modifier = Modifier.size(64.dp)
                )
            },
            title = {
                Text(
                    text = "বিল পরিশোধ সফল হয়েছে!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF2ECC71),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "৳ $rechargeAmount টাকা আপনার গ্রাহক অ্যাকাউন্টে সফলভাবে রিচার্জ হয়েছে। ইন্টারনেট সংযোগ সাথে সাথেই একটিভ হয়ে গেছে।",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF1F8E9), shape = RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "TrxID: $finalTrxId",
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF33691E)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71)),
                    modifier = Modifier.fillMaxWidth().testTag("payment_success_done")
                ) {
                    Text("ধন্যবাদ", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun MethodSelector(
    name: String,
    desc: String,
    icon: ImageVector,
    iconBg: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF2A5C9B) else Color(0xFFEEEEEE),
                shape = RoundedCornerShape(8.dp)
            )
            .background(
                color = if (isSelected) Color(0xFF2A5C9B).copy(alpha = 0.04f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconBg, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
            Text(text = desc, fontSize = 10.sp, color = Color.Gray)
        }

        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF2A5C9B))
        )
    }
}
