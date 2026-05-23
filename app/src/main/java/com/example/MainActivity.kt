package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.screens.*
import com.example.ui.theme.BiteSwiftTheme
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryGold
import com.example.ui.viewmodel.BiteSwiftViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BiteSwiftTheme {
                BiteSwiftAppShell()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiteSwiftAppShell() {
    val model: BiteSwiftViewModel = viewModel()

    // Observe App Stateflows
    val onboardingCompleted by model.onboardingCompleted.collectAsStateWithLifecycle()
    val isLoggedIn by model.isLoggedIn.collectAsStateWithLifecycle()
    val authRole by model.authRole.collectAsStateWithLifecycle()
    val authLoading by model.authLoading.collectAsStateWithLifecycle()

    val userProfile by model.userProfile.collectAsStateWithLifecycle()
    val savedCards by model.savedCards.collectAsStateWithLifecycle()
    val cartItems by model.cartItems.collectAsStateWithLifecycle()
    val orderHistory by model.orderHistory.collectAsStateWithLifecycle()
    val activeTrackingOrder by model.activeTrackingOrder.collectAsStateWithLifecycle()
    val supportChatMessages by model.supportChatMessages.collectAsStateWithLifecycle()

    val geminiLoading by model.geminiLoading.collectAsStateWithLifecycle()
    val geminiRecommendation by model.geminiRecommendation.collectAsStateWithLifecycle()

    val searchQuery by model.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by model.selectedCuisineCategory.collectAsStateWithLifecycle()
    val selectedRestaurantId by model.selectedRestaurantId.collectAsStateWithLifecycle()
    val appliedPromoCode by model.appliedPromoCode.collectAsStateWithLifecycle()

    // Firestore Simulation
    val firestoreUsers by model.firestoreUsers.collectAsStateWithLifecycle()
    val firestoreRestaurants by model.firestoreRestaurants.collectAsStateWithLifecycle()
    val firestoreCarts by model.firestoreCarts.collectAsStateWithLifecycle()

    // Rider states
    val riderDutyState by model.riderDutyState.collectAsStateWithLifecycle()
    val riderEarningsToday by model.riderEarningsToday.collectAsStateWithLifecycle()
    val riderEarningsTotal by model.riderEarningsTotal.collectAsStateWithLifecycle()
    val riderCompletedTrips by model.riderCompletedTrips.collectAsStateWithLifecycle()
    val assignedRiderOrders by model.assignedRiderOrders.collectAsStateWithLifecycle()

    // Customer Navigation state
    var currentTab by remember { mutableStateOf("home") } // home, cart, tracking, profile
    var showSplash by remember { mutableStateOf(true) }

    // Check initial boot splash
    if (showSplash) {
        SplashScreen(onSplashFinished = { showSplash = false })
        return
    }

    // Check onboarding completion
    if (!onboardingCompleted) {
        OnboardingScreen(onFinished = { model.completeOnboarding() })
        return
    }

    // Check credentials authentication status
    if (!isLoggedIn) {
        AuthScreen(
            isLoading = authLoading,
            onLoginSuccess = { email, name, role ->
                model.completeLogin(email, name, role)
            }
        )
        return
    }

    // --- Core Shell Structure ---
    Scaffold(
        bottomBar = {
            // Display Bottom Navigation Bar based on active role
            if (authRole == "customer") {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("customer_bottom_nav")
                ) {
                    // Home
                    NavigationBarItem(
                        selected = currentTab == "home" && selectedRestaurantId == null,
                        onClick = {
                            model.selectRestaurant(null)
                            currentTab = "home"
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PrimaryOrange,
                            indicatorColor = PrimaryOrange
                        )
                    )

                    // Cart
                    NavigationBarItem(
                        selected = currentTab == "cart",
                        onClick = { currentTab = "cart" },
                        icon = {
                            Box {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                                if (cartItems.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 8.dp, y = (-4).dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryOrange),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "${cartItems.sumOf { it.quantity }}",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        },
                        label = { Text("Cart", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PrimaryOrange,
                            indicatorColor = PrimaryOrange
                        )
                    )

                    // Track active order
                    NavigationBarItem(
                        selected = currentTab == "tracking",
                        onClick = { currentTab = "tracking" },
                        icon = {
                            Box {
                                Icon(Icons.Default.DirectionsBike, contentDescription = "Track")
                                if (activeTrackingOrder != null && activeTrackingOrder?.status != "DELIVERED") {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 6.dp, y = (-2).dp)
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color.Green)
                                    )
                                }
                            }
                        },
                        label = { Text("Track", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PrimaryOrange,
                            indicatorColor = PrimaryOrange
                        )
                    )

                    // Profile settings account
                    NavigationBarItem(
                        selected = currentTab == "profile",
                        onClick = { currentTab = "profile" },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PrimaryOrange,
                            indicatorColor = PrimaryOrange
                        )
                    )
                }
            } else {
                // If in Delivery Rider or Admin view, show simple Switch-Back Role Ribbon
                BottomAppBar(
                    containerColor = Color(0xFF0F172A),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.height(64.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (authRole == "rider") "🏍️ Delivery Rider Console" else "🛠️ Firestore DB Manager",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = { model.switchRole("customer") },
                            colors = ButtonDefaults.textButtonColors(contentColor = SecondaryGold)
                        ) {
                            Text("Switch back to Customer Pro", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- Screen Routing Dispatch logic ---
            if (authRole == "rider") {
                // RIDER SHIFT mode
                RiderScreen(
                    riderName = userProfile?.username ?: "Courier",
                    isDutyActive = riderDutyState,
                    onDutyToggle = { model.setRiderDuty(it) },
                    assignedOrders = assignedRiderOrders,
                    onAcceptOrder = { model.riderAcceptOrder(it) },
                    onStepDelivery = { model.riderStepDelivery(it) },
                    earningsToday = riderEarningsToday,
                    earningsTotal = riderEarningsTotal,
                    tripsCompleted = riderCompletedTrips
                )
            } else if (authRole == "admin") {
                // ADMIN mode
                AdminScreen(
                    usersList = firestoreUsers,
                    restaurantsList = firestoreRestaurants,
                    cartsList = firestoreCarts,
                    onAddRestaurant = { name, cat, fee, addr ->
                        model.addAdminMockRestaurant(name, cat, fee, addr)
                    }
                )
            } else {
                // CUSTOMER mode tabs
                when {
                    selectedRestaurantId != null -> {
                        // Restaurant detail screen
                        RestaurantDetailScreen(
                            restaurantId = selectedRestaurantId!!,
                            onBack = { model.selectRestaurant(null) },
                            onAddToCart = { food, customs, qty ->
                                model.addFoodToCart(food, customs, qty)
                            },
                            cartItemCount = cartItems.sumOf { it.quantity },
                            onGoToCart = {
                                model.selectRestaurant(null)
                                currentTab = "cart"
                            }
                        )
                    }
                    currentTab == "home" -> {
                        HomeScreen(
                            userName = userProfile?.username ?: "Alex",
                            userAddress = userProfile?.address ?: "Downtown",
                            loyaltyPoints = userProfile?.loyaltyPoints ?: 250,
                            searchQuery = searchQuery,
                            onSearchChange = { model.updateSearchQuery(it) },
                            selectedCategory = selectedCategory,
                            onCategorySelect = { model.selectCuisineCategory(it) },
                            onRestaurantClick = { model.selectRestaurant(it) },
                            geminiLoading = geminiLoading,
                            geminiRecommendation = geminiRecommendation,
                            onAskGemini = { diet, craving -> model.askGeminiChef(diet, craving) },
                            onClearGemini = { model.clearGeminiChef() }
                        )
                    }
                    currentTab == "cart" -> {
                        CartScreen(
                            cartItems = cartItems,
                            appliedPromo = appliedPromoCode,
                            onUpdateQty = { id, qty -> model.updateCartQuantity(id, qty) },
                            onApplyPromo = { model.applyPromoCode(it) },
                            onRemovePromo = { model.removePromoCode() },
                            onNavigateBack = { currentTab = "home" },
                            onPlaceOrder = { method, addr ->
                                model.submitCheckoutOrder(method, addr)
                                currentTab = "tracking"
                            }
                        )
                    }
                    currentTab == "tracking" -> {
                        if (activeTrackingOrder != null) {
                            TrackingScreen(
                                activeOrder = activeTrackingOrder!!,
                                chatMessages = supportChatMessages,
                                onSendChatMessage = { model.sendChatMessage(it) },
                                onSubmitReview = { id, stars, text ->
                                    model.submitRating(id, stars, text)
                                },
                                onCloseTracking = { model.clearCart() }
                            )
                        } else {
                            // Show orders history list
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("🛵", fontSize = 64.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("No Active Deliveries", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Place order checkout on custom pizzas, burgers, or noodles to observe interactive radar canvas animations.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 8.dp)
                                )

                                if (orderHistory.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Text(
                                        "Past Order History count: ${orderHistory.size}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryOrange
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            orderHistory.take(2).forEach {
                                                Text(
                                                    "Order #${it.id}: From ${it.restaurantName} ($${String.format("%.2f", it.totalAmount)})",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    currentTab == "profile" -> {
                        ProfileScreen(
                            profile = userProfile,
                            savedCards = savedCards,
                            onUpdateProfile = { name, email, addr -> model.updateProfileInfo(name, email, addr) },
                            onToggleNotifications = { model.toggleNotification(it) },
                            onAddCard = { name, num, exp, type -> model.addSavedCard(name, num, exp, type) },
                            onLogout = { model.logout() }
                        )

                        // Role Selector button shortcut in customer tab
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.82f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    "Role Previews:",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )

                                Button(
                                    onClick = { model.switchRole("rider") },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryGold),
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Rider", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { model.switchRole("admin") },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Admin", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
