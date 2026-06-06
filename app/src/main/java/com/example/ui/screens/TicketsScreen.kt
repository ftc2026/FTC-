package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SupportTicket
import com.example.ui.viewmodel.ISPViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    viewModel: ISPViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val tickets by viewModel.supportTickets.collectAsStateWithLifecycle()

    var showCreateForm by remember { mutableStateOf(false) }
    var ticketTitle by remember { mutableStateOf("") }
    var ticketDesc by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Support Tickets", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("tickets_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showCreateForm = !showCreateForm },
                        modifier = Modifier.testTag("toggle_create_ticket_btn")
                    ) {
                        Icon(
                            imageVector = if (showCreateForm) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = if (showCreateForm) "বন্ধ করুন" else "নতুন টিকিট",
                            tint = Color.White
                        )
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
                .padding(14.dp)
        ) {
            if (showCreateForm) {
                // Form to create ticket
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E5EB))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "নতুন সাপোর্ট টিকিট খুলুন",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2A5C9B),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Subject
                        Text(
                            text = "টিকিটের বিষয় / ক্যাটেগরি",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = ticketTitle,
                            onValueChange = { ticketTitle = it },
                            placeholder = { Text("যেমন: স্পিড সমস্যা, রাউটার রি-স্টার্ট ইত্যাদি") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("ticket_title_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2A5C9B),
                                unfocusedBorderColor = Color(0xFFDDDDDD)
                            )
                        )

                        // Description
                        Text(
                            text = "সমস্যার বিস্তারিত বিবরণ দিন",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = ticketDesc,
                            onValueChange = { ticketDesc = it },
                            placeholder = { Text("যেমন: সকাল থেকে ফাইবার তার কাটা গিয়েছে, অথবা ওয়াইফাই ফ্রিকোয়েন্সি অনেক ড্রপ করছে।") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .padding(bottom = 16.dp)
                                .testTag("ticket_desc_input"),
                            singleLine = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2A5C9B),
                                unfocusedBorderColor = Color(0xFFDDDDDD)
                            )
                        )

                        // Submit btn
                        Button(
                            onClick = {
                                if (ticketTitle.isBlank() || ticketDesc.isBlank()) {
                                    Toast.makeText(context, "ফর্মটি সঠিকভাবে পূরণ করুন!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.createTicket(ticketTitle, ticketDesc)
                                    ticketTitle = ""
                                    ticketDesc = ""
                                    showCreateForm = false
                                    Toast.makeText(
                                        context,
                                        "সাপোর্ট টিকিট সফলভাবে রেজিস্টার করা হয়েছে! সাতক্ষীরা সদর টেকনিক্যাল টিম আপনার সাথে যোগাযোগ করবে।",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("ticket_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5C9B)),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Text("টিকিট ডেসপ্যাচ করুন", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            Text(
                text = "আপনার পূর্ববর্তী কমপ্লেন টিকিটসমূহ (${tickets.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333),
                modifier = Modifier.padding(bottom = 10.dp)
            )

            if (tickets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "কোন কমপ্লেন টিকিট পাওয়া যায়নি।",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tickets) { ticket ->
                        TicketRowItem(ticket = ticket)
                    }
                }
            }
        }
    }
}

@Composable
fun TicketRowItem(ticket: SupportTicket) {
    val statusColor = when (ticket.status) {
        "Open" -> Color(0xFF2A5C9B)
        "Resolved" -> Color(0xFF2ECC71)
        else -> Color(0xFFE67E22)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ticket.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = ticket.status,
                        fontSize = 10.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = ticket.description,
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 16.sp
            )
            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFEEEEEE))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "তারিখ: ${ticket.date}",
                    fontSize = 10.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Ref: FTC" + ticket.id,
                    fontSize = 10.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
