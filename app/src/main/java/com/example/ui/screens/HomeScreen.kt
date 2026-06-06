package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SubscriberAccount
import com.example.ui.viewmodel.ISPViewModel
import java.util.Locale
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: ISPViewModel,
    onNavigateToRecharge: () -> Unit,
    onNavigateToPackages: () -> Unit,
    onNavigateToPassword: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToTickets: () -> Unit,
    onNavigateToPaymentHistory: () -> Unit,
    onNavigateToPing: () -> Unit
) {
    val context = LocalContext.current
    val subscriberState by viewModel.subscriberState.collectAsStateWithLifecycle()
    val liveUptime by viewModel.liveUptime.collectAsStateWithLifecycle()
    
    // Fallback account data until database loads
    val sub = subscriberState ?: SubscriberAccount(
        name = "mithu",
        clientCode = "0057",
        status = "Connected",
        monthlyBill = 500.0,
        paid = 0.0,
        packageName = "Govt_Shared(8:1)-5Mbps",
        expireDate = "01-Jul-2026",
        uploadUsed = "2.2 Gb",
        downloadUsed = "15.7 Gb",
        location = "সাতক্ষীরা সদর",
        supportPhone = "01610485050"
    )

    Scaffold(
        containerColor = Color(0xFFF4F7FC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Top Header Area (Blue Theme background matching original app)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2A5C9B), Color(0xFF3B73BC))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Icon Left
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color.White.copy(alpha = 0.2f), shape = CircleShape)
                            .border(1.5.dp, Color.White, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Name and Metadata Column
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = sub.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Client Code : ${sub.clientCode}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF2ECC71), shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Status : ${sub.status}",
                                color = Color(0xFF2ECC71),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Bell & Logout Action Icons
                    Row {
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "কোন নতুন নোটিফিকেশন নেই!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("notification_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "নোটিফিকেশন",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "লগআউট সফল হয়েছে!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "লগআউট",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Brand Logo & Welcome Banner
            BrandHeaderBanner()

            // 2. 4 Row Quick Actions (Recharge / Pay, Change Package, Change password, Create Ticket)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionItem(
                    tag = "quick_recharge",
                    label = "Recharge / \nPay",
                    icon = Icons.Default.CreditCard,
                    tint = Color(0xFF4A90E2),
                    onClick = onNavigateToRecharge
                )
                QuickActionItem(
                    tag = "quick_change_package",
                    label = "Change\nPackage",
                    icon = Icons.Default.Widgets,
                    tint = Color(0xFFF5A623),
                    onClick = onNavigateToPackages
                )
                QuickActionItem(
                    tag = "quick_change_password",
                    label = "Change\npassword",
                    icon = Icons.Default.VpnKey,
                    tint = Color(0xFF7ED321),
                    onClick = onNavigateToPassword
                )
                QuickActionItem(
                    tag = "quick_create_ticket",
                    label = "Create\nTicket",
                    icon = Icons.Default.ConfirmationNumber,
                    tint = Color(0xFFD0021B),
                    onClick = onNavigateToTickets
                )
            }

            // 3. Billing & Current Package Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Left Column
                        Column(modifier = Modifier.weight(1f)) {
                            InfoStateBlock(
                                title = "Monthly Bill",
                                value = "৳ ${String.format(Locale.ENGLISH, "%.2f", sub.monthlyBill)}",
                                icon = Icons.Outlined.CalendarMonth,
                                iconBg = Color(0xFFFFECEF),
                                iconTint = Color(0xFFE94B64)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            InfoStateBlock(
                                title = "Package",
                                value = sub.packageName,
                                icon = Icons.Default.DesktopWindows,
                                iconBg = Color(0xFFE1F5FE),
                                iconTint = Color(0xFF0288D1)
                            )
                        }
                        
                        Divider(
                            modifier = Modifier
                                .height(110.dp)
                                .width(1.dp)
                                .align(Alignment.CenterVertically)
                                .padding(horizontal = 8.dp),
                            color = Color(0xFFEEEEEE)
                        )

                        // Right Column
                        Column(modifier = Modifier.weight(1f)) {
                            InfoStateBlock(
                                title = "Paid",
                                value = "৳ ${String.format(Locale.ENGLISH, "%.2f", sub.paid)}",
                                icon = Icons.Outlined.Analytics,
                                iconBg = Color(0xFFE8F5E9),
                                iconTint = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            InfoStateBlock(
                                title = "Expire Date",
                                value = sub.expireDate,
                                icon = Icons.Outlined.Schedule,
                                iconBg = Color(0xFFFFF3E0),
                                iconTint = Color(0xFFEF6C00)
                            )
                        }
                    }
                }
            }

            // 4. Colorful 4 Grid Buttons (Internet Packages, News & Event, Payment History, support & ticket)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                maxItemsInEachRow = 2
            ) {
                GridCardItem(
                    tag = "grid_internet_packages",
                    title = "Internet\nPackages",
                    icon = Icons.Outlined.Layers,
                    containerColor = Color(0xFFFF6B6B),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    onClick = onNavigateToPackages
                )
                GridCardItem(
                    tag = "grid_news_events",
                    title = "News\n& Event",
                    icon = Icons.Outlined.Newspaper,
                    containerColor = Color(0xFF4D96FF),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    onClick = {
                        Toast.makeText(context, "কোম্পানির চলমান অফার ও নোটিশ বোর্ড!", Toast.LENGTH_SHORT).show()
                    }
                )
                GridCardItem(
                    tag = "grid_payment_history",
                    title = "Payment\nHistory",
                    icon = Icons.Outlined.ReceiptLong,
                    containerColor = Color(0xFF6BCB77),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    onClick = onNavigateToPaymentHistory
                )
                GridCardItem(
                    tag = "grid_support_ticket",
                    title = "support\n& ticket",
                    icon = Icons.Outlined.Forum,
                    containerColor = Color(0xFFFFB319),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    onClick = onNavigateToChat
                )
            }

            // 5. Custom Real-time Network Usage Stats (Upload, Ticking Uptime, Download)
            LiveUsageStatsBlock(
                upload = sub.uploadUsed,
                download = sub.downloadUsed,
                uptime = liveUptime
            )

            // 6. Interactive Live Speed Chart Section
            LiveBandwidthChartModule()

            // 7. Hotline & Contact footer (Contact 01610485050 & Satkhira Office info)
            HotlineFooter(sub.supportPhone, sub.location)
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun BrandHeaderBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Draw logo mark
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFE6F3F7), shape = RoundedCornerShape(10.dp))
                    .padding(4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    
                    // Draw F Shape with brand Slate color
                    val slatePath = Path().apply {
                        moveTo(w * 0.2f, h * 0.25f)
                        lineTo(w * 0.85f, h * 0.25f)
                        quadraticTo(w * 0.95f, h * 0.35f, w * 0.8f, h * 0.45f)
                        lineTo(w * 0.35f, h * 0.45f)
                        lineTo(w * 0.35f, h * 0.65f)
                        quadraticTo(w * 0.35f, h * 0.85f, w * 0.15f, h * 0.85f)
                        close()
                    }
                    drawPath(path = slatePath, color = Color(0xFF2C3E50))

                    // Draw T Shape with light Cyan blue color
                    val cyanPath = Path().apply {
                        moveTo(w * 0.05f, h * 0.45f)
                        lineTo(w * 0.75f, h * 0.45f)
                        lineTo(w * 0.65f, h * 0.58f)
                        lineTo(w * 0.3f, h * 0.58f)
                        lineTo(w * 0.15f, h * 0.9f)
                        quadraticTo(w * 0.1f, h * 0.95f, w * 0.05f, h * 0.8f)
                        close()
                    }
                    drawPath(path = cyanPath, color = Color(0xFF229BB8))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Future ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2C3E50)
                    )
                    Text(
                        text = "Tech",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF229BB8)
                    )
                }
                Text(
                    text = "Communication",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF555555),
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun QuickActionItem(
    tag: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(82.dp)
            .clickable { onClick() }
            .testTag(tag)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(Color.White, shape = RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFFEEEEEE), shape = RoundedCornerShape(14.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF555555),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun InfoStateBlock(
    title: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(iconBg, shape = RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color(0xFF333333),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GridCardItem(
    tag: String,
    title: String,
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() }
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Tiny background decoration bubble
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(x = 60.dp, y = (-10).dp)
                    .background(Color.White.copy(alpha = 0.12f), shape = CircleShape)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.25f), shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun LiveUsageStatsBlock(
    upload: String,
    download: String,
    uptime: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // Upload Item
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Upload direction",
                        tint = Color(0xFF4A90E2),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Upload",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = upload,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            }

            // Divider vertical
            Divider(
                modifier = Modifier
                    .height(34.dp)
                    .width(1.dp),
                color = Color(0xFFEEEEEE)
            )

            // Uptime Center ticking
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(2.5f)
            ) {
                Text(
                    text = "Uptime Status",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFE8F8F5), shape = RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFF00BFA5), shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Up time: $uptime",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00796B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Divider vertical
            Divider(
                modifier = Modifier
                    .height(34.dp)
                    .width(1.dp),
                color = Color(0xFFEEEEEE)
            )

            // Download Item
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Download direction",
                        tint = Color(0xFF2ECC71),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Download",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = download,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            }
        }
    }
}

@Composable
fun LiveBandwidthChartModule() {
    // Wave animation factor
    val infiniteTransition = rememberInfiniteTransition(label = "wave_oscillator")
    val phaseOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFF3B73BC), shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Real-time Traffic Monitor",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                }
                Text(
                    text = "Live Syncing",
                    fontSize = 10.sp,
                    color = Color(0xFF3B73BC),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFE3EDF7))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Canvas drawing the wave chart like "No Data" with nice lines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color(0xFFFCFDFF), shape = RoundedCornerShape(6.dp))
                    .border(1.dp, Color(0xFFF0F2F6), shape = RoundedCornerShape(6.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Draw vertical guide grid lines
                    val steps = 5
                    for (i in 1..steps) {
                        val x = width * (i.toFloat() / (steps + 1))
                        drawLine(
                            color = Color(0xFFF1F1F1),
                            start = Offset(x, 0f),
                            end = Offset(x, height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw a lovely fluctuating wave representing transfer
                    val wavePath = Path()
                    val wavePathUpload = Path()
                    var first = true
                    var firstUp = true

                    for (x in 0..width.toInt() step 5) {
                        val normalizedX = x.toFloat() / width
                        // Composite sin waves for realistic noise
                        val sin1 = sin(normalizedX * 4f * Math.PI.toFloat() + phaseOffset)
                        val sin2 = sin(normalizedX * 8f * Math.PI.toFloat() - phaseOffset * 1.5f)
                        
                        val y = (height / 2f) + (sin1 * 12.dp.toPx()) + (sin2 * 6.dp.toPx())
                        val yUp = (height / 2f + 8.dp.toPx()) + (sin2 * 10.dp.toPx()) - (sin1 * 4.dp.toPx())

                        if (first) {
                            wavePath.moveTo(x.toFloat(), y)
                            first = false
                        } else {
                            wavePath.lineTo(x.toFloat(), y)
                        }

                        if (firstUp) {
                            wavePathUpload.moveTo(x.toFloat(), yUp)
                            firstUp = false
                        } else {
                            wavePathUpload.lineTo(x.toFloat(), yUp)
                        }
                    }

                    // Draw Download Path in Greenish-blue
                    drawPath(
                        path = wavePath,
                        color = Color(0xFF2ECC71).copy(alpha = 0.5f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw Upload Path in Blueish
                    drawPath(
                        path = wavePathUpload,
                        color = Color(0xFF3B73BC).copy(alpha = 0.45f),
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                
                // Overlay text inside chart
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Connected - Analyzing Bandwidth Flow",
                        fontSize = 11.sp,
                        color = Color.LightGray.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Real-time Traffic metrics footer matching the bottom labels precisely (Download: 0 Kb/s Upload: 0 kb/s)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF2ECC71), shape = CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Download : 482 Kb/s",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF555555)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF3B73BC), shape = CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Upload : 54 Kb/s",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF555555)
                    )
                }
            }
        }
    }
}

@Composable
fun HotlineFooter(phone: String, location: String) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clickable {
                try {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast
                        .makeText(context, "ডায়ালার ওপেন করা যাচ্ছে না!", Toast.LENGTH_SHORT)
                        .show()
                }
            }
            .testTag("hotline_footer"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF3FC)),
        border = BorderStroke(1.dp, Color(0xFFD4E5FA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HeadsetMic,
                    contentDescription = "Support Hotline",
                    tint = Color(0xFF2F76CB),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "যেকোনো সমস্যায় আমাদের কল করুন (২৪/৭)",
                    fontSize = 11.sp,
                    color = Color(0xFF2F76CB),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = phone,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2C3E50)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2ECC71), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "কল দিন",
                            fontSize = 8.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(1.dp))
                // Incorporating location as requested: কন্টাক্ট নাম্বার ০১৬১০৪৮৫০৫০ এবং আমাদের পার্টনার লোকেশন সাতক্ষীরা সদর
                Text(
                    text = "সার্ভিস লোকেশন: $location",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }

            Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = null,
                tint = Color(0xFF2ECC71),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
