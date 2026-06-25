package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AdminAnalytics(
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Heading Block
        Text(
            "Network Analytics",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Real-time overview of campus recovery operations.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Grid Analytics Metrics
        AnalyticsMetricsRow()

        Spacer(modifier = Modifier.height(24.dp))

        // Monthly Recovery Trend Graph Card
        MonthlyRecoveryTrendCard()

        Spacer(modifier = Modifier.height(24.dp))

        // Lost By Category progress bars Card
        LostByCategoryCard()

        Spacer(modifier = Modifier.height(24.dp))

        // Top Recovery Locations Card List
        TopRecoveryLocationsCard()

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun AnalyticsMetricsRow() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsMiniCard(
                title = "142",
                label = "Active Reports",
                changeText = "↑ 12%",
                isIncrease = true,
                modifier = Modifier.weight(1f)
            )
            AnalyticsMiniCard(
                title = "89",
                label = "Recovered",
                changeText = "↑ 5%",
                isIncrease = true,
                modifier = Modifier.weight(1f)
            )
        }

        AnalyticsMiniCard(
            title = "2.4 days",
            label = "Avg Recovery Time",
            changeText = "↓ 8% (Faster)",
            isIncrease = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AnalyticsMiniCard(
    title: String,
    label: String,
    changeText: String,
    isIncrease: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label.uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = changeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isIncrease && label != "Avg Recovery Time") Color(0xFFC62828) else Color(0xFF2E7D32)
                )
            }
        }
    }
}

@Composable
fun MonthlyRecoveryTrendCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Monthly Recovery Trend",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Custom Line Graph Area in Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(start = 24.dp, bottom = 24.dp)
            ) {
                // Background grid lines and labels are drawn via Canvas
                val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                val lineColor = MaterialTheme.colorScheme.primary
                val filledColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                val primaryColor = MaterialTheme.colorScheme.primary
                val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Draw vertical and horizontal grid lines
                    val stepY = height / 4
                    for (i in 0..4) {
                        val y = i * stepY
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Monthly Data points (x percentage, y percentage from top)
                    // Jan: 25, Feb: 45, Mar: 35, Apr: 70, May: 60, Jun: 90
                    // Convert values to y offset (0 value at bottom, 100 value at top)
                    val data = listOf(25f, 45f, 35f, 70f, 60f, 90f)
                    val points = data.mapIndexed { index, value ->
                        val x = index * (width / (data.size - 1))
                        val y = height - (value / 100f) * height
                        Offset(x, y)
                    }

                    // Create Area Path
                    val fillPath = Path().apply {
                        moveTo(0f, height)
                        lineTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                        lineTo(width, height)
                        close()
                    }

                    // Draw Area gradient
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.25f),
                                primaryColor.copy(alpha = 0.01f)
                            )
                        )
                    )

                    // Create Line Path
                    val linePath = Path().apply {
                        moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }

                    // Draw Line
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Draw Data point dots
                    points.forEach { point ->
                        drawCircle(
                            color = lineColor,
                            radius = 4.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = onPrimaryColor,
                            radius = 2.dp.toPx(),
                            center = point
                        )
                    }
                }

                // Left Y axis Labels (Overlay)
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .offset(x = (-24).dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("100", "75", "50", "25", "0").forEach { label ->
                        Text(
                            text = label,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.width(16.dp)
                        )
                    }
                }

                // Bottom X axis Labels (Overlay)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .offset(y = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun").forEach { label ->
                        Text(
                            text = label,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LostByCategoryCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Lost by Category",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            CategoryIndicator(name = "Electronics", percent = 0.45f, valueText = "45%", color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(10.dp))
            CategoryIndicator(name = "IDs & Wallets", percent = 0.30f, valueText = "30%", color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(10.dp))
            CategoryIndicator(name = "Personal Items", percent = 0.15f, valueText = "15%", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))
            CategoryIndicator(name = "Books", percent = 0.10f, valueText = "10%", color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun CategoryIndicator(name: String, percent: Float, valueText: String, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = valueText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percent },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
fun TopRecoveryLocationsCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Top Recovery Locations",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            LocationRowItem(name = "Student Union", subtitle = "Main Cafeteria Area", count = 32, icon = Icons.Default.LocalCafe)
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))
            LocationRowItem(name = "Main Library", subtitle = "2nd Floor Study Commons", count = 28, icon = Icons.Default.MenuBook)
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))
            LocationRowItem(name = "Campus Gym", subtitle = "Locker Rooms & Courts", count = 15, icon = Icons.Default.FitnessCenter)
        }
    }
}

@Composable
fun LocationRowItem(name: String, subtitle: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "$count", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Items", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline, fontWeight = FontWeight.SemiBold)
        }
    }
}
