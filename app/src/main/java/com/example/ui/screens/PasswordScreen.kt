package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.ISPViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreen(
    viewModel: ISPViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val subscriberState by viewModel.subscriberState.collectAsStateWithLifecycle()
    
    val currentSsid = subscriberState?.routerWifiName ?: "FutureTech_2G/5G"
    val currentPass = subscriberState?.routerPassword ?: "futuretech2026"

    var inputSsid by remember { mutableStateOf("") }
    var inputPass by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Synchronize inputs with state once loaded
    LaunchedEffect(currentSsid, currentPass) {
        if (inputSsid.isEmpty() && currentSsid.isNotEmpty()) {
            inputSsid = currentSsid
        }
        if (inputPass.isEmpty() && currentPass.isNotEmpty()) {
            inputPass = currentPass
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wifi Settings", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("password_back_button")) {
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
            // Visual Router Graphic Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFFEAF2F8), shape = RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = null,
                            tint = Color(0xFF2A5C9B),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "আপনার জিপিওন ওয়াইফাই রাউটার",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF333333)
                        )
                        Text(
                            text = "GPON ONT Dual Band High Speed Router",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Input Fields Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ওয়াইফাই সেটিংস আপডেট করুন",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2A5C9B),
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    // Wifi Name field
                    Text(
                        text = "ওয়াইফাই নেটওয়ার্কের নাম (SSID)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF555555),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = inputSsid,
                        onValueChange = { inputSsid = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("ssid_input"),
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Wifi, contentDescription = null, tint = Color.Gray)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2A5C9B),
                            unfocusedBorderColor = Color(0xFFDDDDDD)
                        )
                    )

                    // Wifi Password field
                    Text(
                        text = "ওয়াইফাই পাসওয়ার্ড / সিকিউরিটি কী",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF555555),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = inputPass,
                        onValueChange = { inputPass = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("wifi_password_input"),
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.Gray)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান",
                                    tint = Color.Gray
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2A5C9B),
                            unfocusedBorderColor = Color(0xFFDDDDDD)
                        )
                    )
                    Text(
                        text = "ন্যূনতম ৮ অক্ষরের পাসওয়ার্ড দিন। ওয়াইফাই নাম বা কি পরিবর্তন সেভ করার সাথে সাথে রাউটার রি-স্টার্ট নেবে এবং ওয়াইফাই সংযোগ বিচ্ছিন্ন হবে। আপনাকে পুনরায় নতুন পাসওয়ার্ড দিয়ে যুক্ত হতে হবে।",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Save Settings button
            Button(
                onClick = {
                    if (inputSsid.isBlank() || inputPass.length < 8) {
                        Toast.makeText(context, "সঠিক SSID এবং ন্যূনতম ৮ অক্ষরের পাসওয়ার্ড দিন!", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.updateWifiSettings(inputSsid, inputPass)
                        Toast.makeText(
                            context,
                            "ওয়াইফাই সেটিংস আপডেট হয়েছে! রাউটার রিবুট করা হচ্ছে। নতুন পাসওয়ার্ড দিয়ে সংযুক্ত হোন।",
                            Toast.LENGTH_LONG
                        ).show()
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_wifi_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5C9B)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("সেটিংস সংরক্ষণ করুন", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
