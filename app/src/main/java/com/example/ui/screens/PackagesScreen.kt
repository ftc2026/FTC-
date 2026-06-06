package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.ISPViewModel
import java.util.*

data class ISPPlan(
    val name: String,
    val speed: String,
    val price: Double,
    val isSuggested: Boolean = false,
    val details: List<String>
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PackagesScreen(
    viewModel: ISPViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val subscriberState by viewModel.subscriberState.collectAsStateWithLifecycle()
    val activePackage = subscriberState?.packageName ?: "Govt_Shared(8:1)-5Mbps"

    val plans = listOf(
        ISPPlan(
            name = "Govt_Shared(8:1)-5Mbps",
            speed = "5 Mbps",
            price = 500.00,
            details = listOf("সরাসরি ফাইবার অপটিক সংযোগ", "রিয়েল আইপি (অন-ডিমান্ড)", "২৪/৭ টেকনিক্যাল সাপোর্ট", "বাংলালিংক ক্যাশব্যাক অফার")
        ),
        ISPPlan(
            name = "Govt_Shared(8:1)-10Mbps",
            speed = "10 Mbps",
            price = 800.00,
            isSuggested = true,
            details = listOf("১০ মেগাবিট হাই স্পিড ব্রডব্যান্ড", "আইপিটিভি ও ডিস চ্যানেল ফ্রি", "বাফার-মুক্ত ইউটিউব ও ফেসবুক বাফারিং", "সাতক্ষীরা ফুল স্পিড ক্যাশ গেটওয়ে")
        ),
        ISPPlan(
            name = "Premium_Active-15Mbps",
            speed = "15 Mbps",
            price = 1000.00,
            details = listOf("১৫ মেগাবিট ডেডিকেটেড ক্যাবল সংযোগ", "আইপিটিভি ফ্রি অ্যাপ ট্রায়াল", "অনলাইন গেমিং লো পিং ক্যাটাগরি", "অগ্রাধিকার সাপোর্ট টিকিট টিম")
        ),
        ISPPlan(
            name = "Premium_Active-25Mbps",
            speed = "25 Mbps",
            price = 1500.00,
            details = listOf("২৫ মেগাবিট কর্পোরেট ও হোম স্পেশাল", "ফ্রি ডাবল ব্যান্ড ওয়াইফাই রাউটার", "রিয়েল আইপি সম্পূর্ণ ফ্রি", "২৪/৭ কাস্টমার চ্যাট সরাসরি অফিসার কল")
        ),
        ISPPlan(
            name = "Ultra_Fast-50Mbps",
            speed = "500 Mbps Super Ultra",
            price = 2500.00,
            details = listOf("৫০ মেগাবিট আল্ট্রা ফাস্ট ইন্টারনেট", "আনলিমিটেড ডাটা কন্টেন্ট শেয়ার", "অনলিমিটেড বিডিআইএক্স গেমিং টরেন্ট", "অন-সাইট সাতক্ষীরা সদর ফ্রি হার্ডওয়্যার সাপোর্ট")
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Internet Packages", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("packages_back_button")) {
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
                .padding(16.dp)
        ) {
            Text(
                text = "আমাদের চলমান আকর্ষণীয় ইন্টারনেট প্যাকেজ সমূহ",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C3E50),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            plans.forEach { plan ->
                val isActive = plan.name == activePackage
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .border(
                            width = if (isActive) 2.dp else 0.dp,
                            color = if (isActive) Color(0xFF2ECC71) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = plan.speed,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF2A5C9B)
                                    )
                                    if (plan.isSuggested) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFFECEF), shape = RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "সেরা অফার",
                                                color = Color(0xFFE94B64),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = plan.name,
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "৳ ${String.format(Locale.ENGLISH, "%.0f", plan.price)}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF333333)
                                )
                                Text(
                                    text = "/মাসিক বিল",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))

                        // Plan details column
                        plan.details.forEach { detail ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Included",
                                    tint = Color(0xFF2ECC71),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = detail,
                                    fontSize = 12.sp,
                                    color = Color(0xFF555555)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Subscribe / Active Button
                        if (isActive) {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = Color(0xFFE8F8F5),
                                    disabledContentColor = Color(0xFF00796B)
                                ),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("এই প্যাকেজটি বর্তমানে একটিভ আছে", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.changePackage(plan.name, plan.price)
                                    Toast.makeText(
                                        context,
                                        "${plan.speed} প্যাকেজ আপগ্রেড সফলভাবে শুরু হয়েছে!",
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("subscribe_pkg_${plan.speed.replace(" ", "_")}"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5C9B)),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Text("প্যাকেজ পরিবর্তন করুন", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
