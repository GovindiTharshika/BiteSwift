package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import com.example.ui.theme.TertiaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    restaurantId: String,
    onBack: () -> Unit,
    onAddToCart: (FoodItem, String, Int) -> Unit,
    cartItemCount: Int,
    onGoToCart: () -> Unit
) {
    val restaurant = remember(restaurantId) {
        FoodMockData.sampleRestaurants.firstOrNull { it.id == restaurantId } 
            ?: FoodMockData.sampleRestaurants[0]
    }

    var menuSearchQuery by remember { mutableStateOf("") }
    var selectedItemForDetail by remember { mutableStateOf<FoodItem?>(null) }

    // Filtered menu list based on dynamic search
    val filteredMenu = remember(menuSearchQuery, restaurant) {
        restaurant.menuItems.filter { item ->
            menuSearchQuery.isEmpty() || 
                    item.name.contains(menuSearchQuery, ignoreCase = true) || 
                    item.description.contains(menuSearchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = restaurant.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable(onClick = onGoToCart)
                    ) {
                        IconButton(
                            onClick = onGoToCart,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Active Cart",
                                tint = Color.White
                            )
                        }

                        if (cartItemCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-2).dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$cartItemCount",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = PrimaryOrange,
                    scrolledContainerColor = PrimaryOrange
                )
            )
        },
        modifier = Modifier.testTag("restaurant_detail_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Stats details block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryOrange, MaterialTheme.colorScheme.background)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "⭐️ ${restaurant.rating} Rating (${restaurant.ratingCount}+ reviews)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryGold
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TertiaryGreen.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    restaurant.category.uppercase(),
                                    color = TertiaryGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(restaurant.address, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Delivery Time", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${restaurant.deliveryTimeMin} mins", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Estimated fee", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (restaurant.deliveryFee == 0.0) "Free" else "$${restaurant.deliveryFee}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TertiaryGreen)
                            }
                        }
                    }
                }
            }

            // Interactive Searching inside Menu
            OutlinedTextField(
                value = menuSearchQuery,
                onValueChange = { menuSearchQuery = it },
                placeholder = { Text("Filter items in ${restaurant.name}...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, tint = PrimaryOrange) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Menu Items List view
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (filteredMenu.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🍲", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No items in this restaurant match your keyword!",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredMenu) { food ->
                        FoodMenuItemRow(
                            item = food,
                            onSelect = { selectedItemForDetail = food }
                        )
                    }
                }
            }
        }

        // Custom customizations Dialog / Bottom Sheet simulation
        if (selectedItemForDetail != null) {
            FoodCustomizationDetailDialog(
                item = selectedItemForDetail!!,
                onDismiss = { selectedItemForDetail = null },
                onAddConfirmed = { customizationSummary, qty ->
                    onAddToCart(selectedItemForDetail!!, customizationSummary, qty)
                    selectedItemForDetail = null
                }
            )
        }
    }
}

@Composable
fun FoodMenuItemRow(
    item: FoodItem,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable(onClick = onSelect)
            .testTag("food_item_row_${item.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Content of Food details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.isPopular) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SecondaryGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Popular", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Text(
                        text = item.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$${item.price}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
            }

            // Right visual representation of food
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PrimaryOrange.copy(alpha = 0.2f), SecondaryGold.copy(alpha = 0.2f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                val emoji = when (item.id) {
                    "f1", "f2", "f3" -> "🍔"
                    "f4" -> "🥗"
                    "f5", "f6", "f7" -> "🍕"
                    "f8", "f9", "f10" -> "🍜"
                    "f11", "f12", "f13" -> "🍰"
                    else -> "🥗"
                }

                Text(emoji, fontSize = 36.sp)
            }
        }
    }
}

@Composable
fun FoodCustomizationDetailDialog(
    item: FoodItem,
    onDismiss: () -> Unit,
    onAddConfirmed: (String, Int) -> Unit
) {
    var quantity by remember { mutableIntStateOf(1) }
    
    // Store index selections for customization options
    val selectedCustomizations = remember { mutableStateMapOf<Int, String>() }

    // Initialize defaults
    LaunchedEffect(item) {
        item.customizations.forEachIndexed { index, option ->
            selectedCustomizations[index] = option.selections.firstOrNull()?.let { "${it.name} (+$${it.price})" } ?: ""
        }
    }

    // Dynamic price calculation
    val customCost = remember(selectedCustomizations, quantity) {
        var extraFees = 0.0
        item.customizations.forEachIndexed { index, option ->
            val selection = selectedCustomizations[index] ?: ""
            if (selection.isNotEmpty()) {
                val match = option.selections.firstOrNull { selection.startsWith(it.name) }
                if (match != null) extraFees += match.price
            }
        }
        (item.price + extraFees) * quantity
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                .testTag("food_custom_dialog"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Display text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom options selectors loop
                item.customizations.forEachIndexed { index, option ->
                    Text(
                        text = option.groupName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange,
                        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                    )

                    option.selections.forEach { selectionItem ->
                        val textOption = "${selectionItem.name} (+$${selectionItem.price})"
                        val isSelected = selectedCustomizations[index] == textOption

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedCustomizations[index] = textOption }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                selectionItem.name,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (selectionItem.price > 0.0) {
                                    Text(
                                        "+$${selectionItem.price}  ",
                                        fontSize = 12.sp,
                                        color = SecondaryGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedCustomizations[index] = textOption },
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryOrange)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stepper quantity modifier count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Determine quantity",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                        }

                        Text(
                            text = "$quantity",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        IconButton(
                            onClick = { quantity++ },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // CTA Confirm Action btn
                Button(
                    onClick = {
                        val finalCustoms = selectedCustomizations.values.filter { it.isNotEmpty() }.joinToString(", ")
                        onAddConfirmed(finalCustoms, quantity)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("food_confirm_add"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Add item(s) to Cart",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Text(
                            String.format("$%.2f", customCost),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
