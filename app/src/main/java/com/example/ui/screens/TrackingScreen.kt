package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.OrderEntity
import com.example.data.model.SupportMessage
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import com.example.ui.theme.TertiaryGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    activeOrder: OrderEntity,
    chatMessages: List<SupportMessage>,
    onSendChatMessage: (String) -> Unit,
    onSubmitReview: (String, Int, String) -> Unit,
    onCloseTracking: () -> Unit
) {
    var showChatSheet by remember { mutableStateOf(false) }

    // State for star rating selection on feedback
    var selectedStars by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    val statusIndex = remember(activeOrder.status) {
        when (activeOrder.status) {
            "PLACED" -> 0
            "PREPARING" -> 1
            "OUT_FOR_DELIVERY" -> 2
            "ARRIVED" -> 3
            "DELIVERED" -> 4
            else -> 0
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tracking_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header stats
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryOrange)
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tracking Order #${activeOrder.id}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Estd. Arrival: Within 15 minutes",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }

                    IconButton(
                        onClick = onCloseTracking,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                    }
                }
            }

            // Interactive Map GPS Canvas Radar (Draws moving parts of driver)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE2E8F0)) // Slate Map background
                ) {
                    MapRadarCanvas(
                        statusIndex = statusIndex,
                        riderLat = activeOrder.riderLatitude,
                        riderLng = activeOrder.riderLongitude
                    )

                    // Mode labels overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "Live GPS Simulator Map",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bottom info ticker
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Rider: ${activeOrder.riderName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }

            // Status Progress Horizontal bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = when (activeOrder.status) {
                        "PLACED" -> "Order accepted, printing ticket"
                        "PREPARING" -> "Premium chef preparing delicious selection"
                        "OUT_FOR_DELIVERY" -> "Speedy dispatch on the highway"
                        "ARRIVED" -> "Rider has arrived outside your building!"
                        "DELIVERED" -> "Enjoy your meal! Let's submit feedback."
                        else -> "Processing status update"
                    }
                    Text(
                        text = "Current Status",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )

                    Text(
                        text = statusText.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TertiaryGreen
                    )
                }

                // Sequential timeline bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val steps = listOf("Placed", "Kitchen", "On Way", "Arrived", "Served")
                    steps.forEachIndexed { idx, title ->
                        val isFilled = statusIndex >= idx
                        val col = if (isFilled) TertiaryGreen else MaterialTheme.colorScheme.surfaceVariant
                        
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(col)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = title,
                                fontSize = 10.sp,
                                fontWeight = if (isFilled) FontWeight.Bold else FontWeight.Normal,
                                color = if (isFilled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Footer Interactions (Loyalty points notice, Chat button, Feedback fields)
            if (activeOrder.status == "DELIVERED") {
                // If delivered, display full Feedback Form
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Rate Your Experience 🍕",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )

                        Text(
                            "Your payment of ${String.format("$%.2f", activeOrder.totalAmount)} was completed. How was the taste and rider service?",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        // Stars selection Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            (1..5).forEach { star ->
                                val selected = selectedStars >= star
                                IconButton(
                                    onClick = { selectedStars = star },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (selected) SecondaryGold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        // Feedback message text block
                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            placeholder = { Text("What did you think of the restaurant's flavors?", fontSize = 13.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onSubmitReview(activeOrder.id, selectedStars, feedbackText) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Submit Review & Claim Points", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Active courier panel and support chat trigger
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryOrange.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🛵", fontSize = 24.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = activeOrder.riderName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Speedy Dispatch Courier",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Support chat trigger button
                        Button(
                            onClick = { showChatSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chat", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- Simulated Customer Rider Live Support Chat bottom sheet dialog ---
        if (showChatSheet) {
            SupportRiderChatDialog(
                riderName = activeOrder.riderName,
                messages = chatMessages,
                onSendMessage = onSendChatMessage,
                onDismiss = { showChatSheet = false }
            )
        }
    }
}

@Composable
fun MapRadarCanvas(
    statusIndex: Int,
    riderLat: Float,
    riderLng: Float
) {
    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val w = size.width
        val h = size.height

        // Define map anchor nodes
        val restaurantPos = Offset(w * 0.25f, h * 0.65f)
        val customerPos = Offset(w * 0.75f, h * 0.35f)

        // Draw simple stylized road grids
        val gridGridPaint = Color.White.copy(alpha = 0.7f)
        // Horizontal roads
        drawLine(gridGridPaint, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 16f)
        drawLine(gridGridPaint, Offset(0f, h * 0.65f), Offset(w, h * 0.65f), strokeWidth = 16f)
        // Vertical roads
        drawLine(gridGridPaint, Offset(w * 0.25f, 0f), Offset(w * 0.25f, h), strokeWidth = 16f)
        drawLine(gridGridPaint, Offset(w * 0.75f, 0f), Offset(w * 0.75f, h), strokeWidth = 16f)

        // Draw dotted route between restaurant and home
        val dashPathEff = Stroke(width = 4f)
        drawLine(Color(0xFF64748B), restaurantPos, customerPos, strokeWidth = 4f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))

        // Draw locations icons
        // Customer spot
        drawCircle(Color(0xFFE64A19), center = customerPos, radius = 10f)
        drawCircle(Color(0xFFE64A19).copy(alpha = 0.2f), center = customerPos, radius = 24f, style = Stroke(width = 4f))

        // Restaurant spot
        drawCircle(Color(0xFF00B074), center = restaurantPos, radius = 10f)
        drawCircle(Color(0xFF00B074).copy(alpha = 0.2f), center = restaurantPos, radius = 24f, style = Stroke(width = 4f))

        // Draw moving driver node
        val riderPos = when (statusIndex) {
            0, 1 -> restaurantPos // Still in restaurant prepping
            2 -> {
                // Out for delivery model simulation coordinates
                // Check relative movement factor based on coordinate updates
                // Or map it dynamically based on riderLat, riderLng
                val latFactor = ((riderLat - 40.7128f) / (40.7250f - 40.7128f)).coerceIn(0f, 1f)
                val currentX = restaurantPos.x + (customerPos.x - restaurantPos.x) * latFactor
                val currentY = restaurantPos.y + (customerPos.y - restaurantPos.y) * latFactor
                Offset(currentX, currentY)
            }
            else -> customerPos // Arrived or Delivered
        }

        // Draw Radar expanding ripple rings when OUT FOR DELIVERY
        if (statusIndex == 2) {
            drawCircle(Color(0xFFFFB300).copy(alpha = 0.25f), center = riderPos, radius = 30f)
        }

        drawCircle(Color(0xFFFFB300), center = riderPos, radius = 12f)
        drawCircle(Color.White, center = riderPos, radius = 4f)
    }
}

@Composable
fun SupportRiderChatDialog(
    riderName: String,
    messages: List<SupportMessage>,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var chatText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Slide down list on changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top header bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryOrange)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💬", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Chat with $riderName",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    "Connected - Active Order Delivery",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                        }
                    }
                }

                // Chat bubble list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(12.dp)
                ) {
                    items(messages) { msg ->
                        ChatBubbleRow(msg = msg)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                // Text dispatch input box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatText,
                        onValueChange = { chatText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text")
                            .height(52.dp),
                        placeholder = { Text("Send message to courier...", fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (chatText.trim().isNotEmpty()) {
                                onSendMessage(chatText.trim())
                                chatText = ""
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PrimaryOrange)
                            .size(46.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubbleRow(msg: SupportMessage) {
    val isMe = msg.isOutgoing
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
        ) {
            // Sender name tag
            Text(
                text = msg.senderName,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                fontWeight = FontWeight.Bold
            )

            // Bubble body
            Card(
                shape = RoundedCornerShape(
                    topStart = 12.dp,
                    topEnd = 12.dp,
                    bottomStart = if (isMe) 12.dp else 2.dp,
                    bottomEnd = if (isMe) 2.dp else 12.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isMe) PrimaryOrange else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = msg.content,
                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
