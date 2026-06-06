package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.ISPViewModel
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PingScreen(
    viewModel: ISPViewModel
) {
    val isRunning by viewModel.speedTestRunning.collectAsStateWithLifecycle()
    val phase by viewModel.speedTestPhase.collectAsStateWithLifecycle()
    val progress by viewModel.speedProgress.collectAsStateWithLifecycle()
    val ping by viewModel.pingMs.collectAsStateWithLifecycle()
    val jitter by viewModel.jitterMs.collectAsStateWithLifecycle()
    val download by viewModel.downloadMbps.collectAsStateWithLifecycle()
    val upload by viewModel.uploadMbps.collectAsStateWithLifecycle()

    // Determine gauge sweep angle based on speed
    val targetDialSpeed = when (phase) {
        "DOWNLOAD" -> download
        "UPLOAD" -> upload
        else -> 0f
    }

    // Smooth indicator needle transition
    val animateNeedleAngle by animateFloatAsState(
        targetValue = targetDialSpeed,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "needle_multiplier"
    )

    Scaffold(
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
            // Dashboard Title
            Text(
                text = "Internet Speed & Ping Analyzer",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C3E50),
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Text(
                text = "সাতক্ষীরা সদর Future Tech লোকাল ক্যাশ সার্ভার পিং টেস্ট",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 20.dp),
                textAlign = TextAlign.Center
            )

            // Speed gauge card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Gauge container
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .testTag("speed_gauge_canvas"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val center = Offset(w / 2, h / 2)
                            val radius = w / 2 - 12.dp.toPx()

                            // Draw baseline arc segment (from 140 to 400 degrees)
                            drawArc(
                                color = Color(0xFFEEEEEE),
                                startAngle = 140f,
                                sweepAngle = 260f,
                                useCenter = false,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2),
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Highlight active speed color arc
                            val activeSweep = (animateNeedleAngle / 50f).coerceIn(0f, 1f) * 260f
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color(0xFF2ECC71).copy(alpha = 0.5f), Color(0xFF2A5C9B))
                                ),
                                startAngle = 140f,
                                sweepAngle = activeSweep,
                                useCenter = false,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2),
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Needle Line trigonometric calculation and rendering
                            val maxAngleVal = 140f + ((animateNeedleAngle / 50f).coerceIn(0f, 1f) * 260f)
                            val angleRad = Math.toRadians(maxAngleVal.toDouble())
                            val needleLen = radius - 15.dp.toPx()
                            val needleEnd = Offset(
                                x = (center.x + needleLen * cos(angleRad)).toFloat(),
                                y = (center.y + needleLen * sin(angleRad)).toFloat()
                            )

                            drawLine(
                                color = Color(0xFF2C3E50),
                                start = center,
                                end = needleEnd,
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Central dynamic indicator circle
                            drawCircle(
                                color = Color(0xFF2C3E50),
                                radius = 8.dp.toPx(),
                                center = center
                            )
                        }

                        // Text indicators inside Gauge center
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(modifier = Modifier.height(30.dp))
                            val displaySpeedVal = when (phase) {
                                "DOWNLOAD" -> download
                                "UPLOAD" -> upload
                                else -> 0f
                            }
                            Text(
                                text = String.format(Locale.ENGLISH, "%.1f", displaySpeedVal),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF333333)
                            )
                            Text(
                                text = "Mbps",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isRunning) phase else "SERVER PENDING",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2A5C9B),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF2A5C9B).copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isRunning) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color(0xFF2A5C9B),
                            trackColor = Color(0xFFE2E5EB),
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            // Results grid cards (Ping Jitter, Download Upload)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricSummaryCard(
                    title = "Latency (Ping)",
                    value = if (ping > 0) "$ping ms" else "--",
                    icon = Icons.Default.Wifi,
                    tint = Color(0xFF4A90E2),
                    modifier = Modifier.weight(1f)
                )

                MetricSummaryCard(
                    title = "Jitter Rate",
                    value = if (jitter > 0) String.format(Locale.ENGLISH, "%.1f ms", jitter) else "--",
                    icon = Icons.Default.Loop,
                    tint = Color(0xFF9B59B6),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricSummaryCard(
                    title = "Download Speed",
                    value = if (download > 0) String.format(Locale.ENGLISH, "%.1f Mbps", download) else "--",
                    icon = Icons.Default.ArrowDownward,
                    tint = Color(0xFF2ECC71),
                    modifier = Modifier.weight(1f)
                )

                MetricSummaryCard(
                    title = "Upload Speed",
                    value = if (upload > 0) String.format(Locale.ENGLISH, "%.1f Mbps", upload) else "--",
                    icon = Icons.Default.ArrowUpward,
                    tint = Color(0xFFE67E22),
                    modifier = Modifier.weight(1f)
                )
            }

            // Start test button
            Button(
                onClick = { viewModel.startSpeedTest() },
                enabled = !isRunning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_test_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5C9B)),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRunning) "পরীক্ষা চলমান..." else "START SPEED TEST",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun MetricSummaryCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(tint.copy(alpha = 0.1f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 15.sp, color = Color(0xFF333333), fontWeight = FontWeight.Bold)
        }
    }
}
