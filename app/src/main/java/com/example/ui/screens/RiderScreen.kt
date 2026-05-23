package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderEntity
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import com.example.ui.theme.TertiaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderScreen(
    riderName: String,
    isDutyActive: Boolean,
    onDutyToggle: (Boolean) -> Unit,
    assignedOrders: List<OrderEntity>,
    onAcceptOrder: (String) -> Unit,
    onStepDelivery: (String) -> Unit,
    earningsToday: Double,
    earningsTotal: Double,
    tripsCompleted: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("rider_screen")
    ) {
        // Top Banner stats
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                    )
                )
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Rider: $riderName",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isDutyActive) "🟢 ACTIVE ON DUTY" else "🔴 OFF DUTY SHIFT",
                            fontSize = 11.sp,
                            color = if (isDutyActive) TertiaryGreen else Color.White.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Switch(
                        checked = isDutyActive,
                        onCheckedChange = onDutyToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = TertiaryGreen, checkedTrackColor = TertiaryGreen.copy(alpha = 0.4f))
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Earnings Dashboard values metrics cards widgets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Daily Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("EARNED TODAY", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                            Text(String.format("$%.2f", earningsToday), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TertiaryGreen)
                        }
                    }

                    // Completed Trips Stats
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TRIPS DONE", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                            Text("$tripsCompleted trips", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SecondaryGold)
                        }
                    }

                    // Total Earnings
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TOTAL EARNINGS", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                            Text(String.format("$%.2f", earningsTotal), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Active delivery dispatch sections
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Text(
                    text = "Your Assigned Deliveries (${assignedOrders.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (!isDutyActive) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("😴", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "You are currently Off Duty!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "Toggle the switch above to mark yourself Online and receive active incoming orders.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (assignedOrders.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📦", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Waiting for Incoming Orders",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "BiteSwift algorithms are actively monitoring nearby restaurant kitchens. Please remain active.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                items(assignedOrders) { order ->
                    RiderOrderCard(
                        order = order,
                        onAccept = { onAcceptOrder(order.id) },
                        onStep = { onStepDelivery(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RiderOrderCard(
    order: OrderEntity,
    onAccept: () -> Unit,
    onStep: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.id}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (order.status) {
                                "PLACED" -> PrimaryOrange.copy(alpha = 0.15f)
                                "PREPARING" -> SecondaryGold.copy(alpha = 0.15f)
                                "OUT_FOR_DELIVERY" -> TertiaryGreen.copy(alpha = 0.15f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = when (order.status) {
                            "PLACED" -> PrimaryOrange
                            "PREPARING" -> SecondaryGold
                            "OUT_FOR_DELIVERY" -> TertiaryGreen
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Restaurant, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pick up at: ${order.restaurantName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = TertiaryGreen, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Deliver to: ${order.deliveryAddress}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("GUARANTEED FEE", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$8.50 delivery fee", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TertiaryGreen)
                }

                // Stage dispatch state button toggler
                if (order.status == "PLACED") {
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Accept Delivery", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                } else if (order.status == "DELIVERED") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TertiaryGreen.copy(alpha = 0.1f))
                            .padding(8.dp)
                    ) {
                        Text("COMPLETED 🎉", color = TertiaryGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    val labelText = when (order.status) {
                        "PREPARING" -> "Pick Up Order"
                        "OUT_FOR_DELIVERY" -> "Mark Arrived"
                        else -> "Complete Delivery"
                    }

                    Button(
                        onClick = onStep,
                        colors = ButtonDefaults.buttonColors(containerColor = TertiaryGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(labelText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
