package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import com.example.ui.theme.TertiaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    usersList: List<String>,
    restaurantsList: List<String>,
    cartsList: List<String>,
    onAddRestaurant: (String, String, Double, String) -> Unit
) {
    var selectedCollection by remember { mutableStateOf("users") }
    
    // Dialog inputs
    var showAddDialog by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf("Signature Hot Grill Pizza") }
    var inputCategory by remember { mutableStateOf("Pizza") }
    var inputFee by remember { mutableStateOf(1.99) }
    var inputAddress by remember { mutableStateOf("91 Grill Plaza, Downtown") }

    val collectionCounts = remember(usersList, restaurantsList, cartsList) {
        mapOf(
            "users" to usersList.size.coerceAtLeast(1),
            "restaurants" to restaurantsList.size,
            "carts" to cartsList.size,
            "orders" to 2,
            "reviews" to 3,
            "rider_locations" to 4,
            "notifications" to 2
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("admin_screen")
    ) {
        // Stats banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFB300), Color(0xFFFF9100))
                    )
                )
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛠️", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Admin Firestore Console",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Live Active Firestore Database Simulated Tables",
                            fontSize = 11.sp,
                            color = Color.Black.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Document counts list
            item {
                Text(
                    text = "Live Firebase Schema Collections",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Grid of categories
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("users", "restaurants", "orders").forEach { col ->
                        val isSelected = selectedCollection == col
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedCollection = col },
                            colors = CardDefaults.cardColors(containerColor = if (isSelected) PrimaryOrange else MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = col.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${collectionCounts[col] ?: 0}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("carts", "reviews", "notifications").forEach { col ->
                        val isSelected = selectedCollection == col
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedCollection = col },
                            colors = CardDefaults.cardColors(containerColor = if (isSelected) PrimaryOrange else MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = col.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${collectionCounts[col] ?: 0}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Active list viewer header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Collection Document Registry: [$selectedCollection]",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (selectedCollection == "restaurants") {
                        TextButton(onClick = { showAddDialog = true }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(14.dp))
                                Text("Insert Restaurant", color = PrimaryOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            val targetList = when (selectedCollection) {
                "users" -> usersList
                "restaurants" -> restaurantsList
                "carts" -> cartsList
                "orders" -> listOf(
                    "Order: ID=order-5b892, Total=24.50, Status=DELIVERED, Date=2026-05-22",
                    "Order: ID=order-9fa2a, Total=18.99, Status=OUT_FOR_DELIVERY, Date=Today"
                )
                "reviews" -> listOf(
                    "Review: ID=v1, Author=Amelia Stone, Rating=5 stars, Comment=Perfect burgers!",
                    "Review: ID=v2, Author=Jackson Lee, Rating=5 stars, Comment=Great woodfired pizza."
                )
                "notifications" -> listOf(
                    "Notification: Welcome discount campaign coupon FAST30 of 50%.",
                    "Notification: Green Leaf added open healthy juice options."
                )
                else -> listOf("Locations collection listening for active rider updates.")
            }

            if (targetList.isEmpty()) {
                item {
                    Text(
                        "No documents active in this collection. Run ordering actions to populate.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                    )
                }
            } else {
                items(targetList) { itemDoc ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("📄", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = itemDoc,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Custom Dialog insertion ---
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Add Document Restaurant", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = inputName,
                            onValueChange = { inputName = it },
                            label = { Text("Restaurant Name") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = inputCategory,
                            onValueChange = { inputCategory = it },
                            label = { Text("Food Category") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = inputAddress,
                            onValueChange = { inputAddress = it },
                            label = { Text("Delivery Address Location") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showAddDialog = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Close")
                            }

                            Button(
                                onClick = {
                                    onAddRestaurant(inputName, inputCategory, inputFee, inputAddress)
                                    showAddDialog = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                            ) {
                                Text("Insert Live", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
