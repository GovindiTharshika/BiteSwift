package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class BiteSwiftViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "BiteSwiftViewModel"
    private val db = BiteSwiftDatabase.getDatabase(application)
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val userProfileDao = db.userProfileDao()
    private val paymentCardDao = db.paymentCardDao()

    // --- Onboarding & Auth Navigation Flows ---
    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authRole = MutableStateFlow("customer") // "customer", "rider", "admin"
    val authRole: StateFlow<String> = _authRole.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    // --- User Profile & Database Persistence ---
    val userProfile: StateFlow<UserProfileEntity?> = userProfileDao.getUserProfileFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val savedCards: StateFlow<List<SavedPaymentCardEntity>> = paymentCardDao.getAllCardsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Cart Persistence ---
    val cartItems: StateFlow<List<CartItemEntity>> = cartDao.getCartItemsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Order History Persistence ---
    val orderHistory: StateFlow<List<OrderEntity>> = orderDao.getAllOrdersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Favorites State ---
    private val _favoriteFoods = MutableStateFlow<Set<String>>(emptySet())
    val favoriteFoods: StateFlow<Set<String>> = _favoriteFoods.asStateFlow()

    // --- Active Customer Tracking Order Flows ---
    private val _activeTrackingOrder = MutableStateFlow<OrderEntity?>(null)
    val activeTrackingOrder: StateFlow<OrderEntity?> = _activeTrackingOrder.asStateFlow()

    private val _supportChatMessages = MutableStateFlow<List<SupportMessage>>(emptyList())
    val supportChatMessages: StateFlow<List<SupportMessage>> = _supportChatMessages.asStateFlow()

    // --- Gemini Recommender state ---
    private val _geminiLoading = MutableStateFlow(false)
    val geminiLoading: StateFlow<Boolean> = _geminiLoading.asStateFlow()

    private val _geminiRecommendation = MutableStateFlow<String?>(null)
    val geminiRecommendation: StateFlow<String?> = _geminiRecommendation.asStateFlow()

    // --- Search & Listing Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCuisineCategory = MutableStateFlow<CuisineCategory?>(null)
    val selectedCuisineCategory: StateFlow<CuisineCategory?> = _selectedCuisineCategory.asStateFlow()

    private val _selectedRestaurantId = MutableStateFlow<String?>(null)
    val selectedRestaurantId: StateFlow<String?> = _selectedRestaurantId.asStateFlow()

    // --- Active Promo Code State ---
    private val _appliedPromoCode = MutableStateFlow<PromoOffer?>(null)
    val appliedPromoCode: StateFlow<PromoOffer?> = _appliedPromoCode.asStateFlow()

    // --- Dynamic Notifications Cache ---
    private val _notifications = MutableStateFlow<List<String>>(
        listOf(
            "Welcome to BiteSwift! Get 50% discount on your first order with code FAST30.",
            "Green Leaf Nourish Bar added a new Açai Bowl. Try it today!"
        )
    )
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    // --- Admin-Ready Backend Data Collections Simulation ---
    // In memory store of mock collections representing Firebase Firestore live tables.
    private val _firestoreUsers = MutableStateFlow<List<String>>(emptyList())
    val firestoreUsers: StateFlow<List<String>> = _firestoreUsers.asStateFlow()

    private val _firestoreRestaurants = MutableStateFlow<List<String>>(emptyList())
    val firestoreRestaurants: StateFlow<List<String>> = _firestoreRestaurants.asStateFlow()

    private val _firestoreCarts = MutableStateFlow<List<String>>(emptyList())
    val firestoreCarts: StateFlow<List<String>> = _firestoreCarts.asStateFlow()

    private val _firestoreRiders = MutableStateFlow<List<String>>(emptyList())
    val firestoreRiders: StateFlow<List<String>> = _firestoreRiders.asStateFlow()

    // --- Delivery Rider Simulation State ---
    private val _riderDutyState = MutableStateFlow(true)
    val riderDutyState: StateFlow<Boolean> = _riderDutyState.asStateFlow()

    private val _riderEarningsToday = MutableStateFlow(0.0)
    val riderEarningsToday: StateFlow<Double> = _riderEarningsToday.asStateFlow()

    private val _riderEarningsTotal = MutableStateFlow(145.80)
    val riderEarningsTotal: StateFlow<Double> = _riderEarningsTotal.asStateFlow()

    private val _riderCompletedTrips = MutableStateFlow(12)
    val riderCompletedTrips: StateFlow<Int> = _riderCompletedTrips.asStateFlow()

    private val _assignedRiderOrders = MutableStateFlow<List<OrderEntity>>(emptyList())
    val assignedRiderOrders: StateFlow<List<OrderEntity>> = _assignedRiderOrders.asStateFlow()

    init {
        // Safe asynchronous initialize
        viewModelScope.launch(Dispatchers.IO) {
            // Seed profile if not exists
            val existing = userProfileDao.getUserProfile()
            if (existing == null) {
                userProfileDao.insertProfile(
                    UserProfileEntity(
                        id = 1,
                        username = "Alex Dev",
                        email = "govindiedirisinghe@gmail.com",
                        avatarUri = "avatar_default",
                        address = "456 University Boulevard, Sector 12",
                        loyaltyPoints = 250,
                        balance = 52.40,
                        isRiderDuty = false,
                        notificationEnabled = true
                    )
                )
            }

            // Seed sample payment card
            paymentCardDao.insertCard(
                SavedPaymentCardEntity(
                    cardHolder = "Alex Dev",
                    cardNumber = "**** **** **** 4890",
                    expiry = "12/28",
                    cardType = "Visa"
                )
            )

            // Sync mock Firestore lists
            syncFirestoreSimulation()
        }
    }

    // --- Authentication Actions ---
    fun completeOnboarding() {
        _onboardingCompleted.value = true
    }

    fun completeLogin(email: String, name: String, role: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _authLoading.value = true
            delay(1200) // Realistic server delay
            _authRole.value = role

            // Update user profile record based on logged in name
            val profile = userProfileDao.getUserProfile()
            if (profile != null) {
                userProfileDao.insertProfile(
                    profile.copy(email = email, username = name)
                )
            }

            _isLoggedIn.value = true
            _authLoading.value = false
            syncFirestoreSimulation()
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _activeTrackingOrder.value = null
    }

    fun switchRole(newRole: String) {
        _authRole.value = newRole
        viewModelScope.launch(Dispatchers.IO) {
            val profile = userProfileDao.getUserProfile()
            if (profile != null) {
                userProfileDao.insertProfile(profile.copy(isRiderDuty = (newRole == "rider")))
            }
            syncFirestoreSimulation()
        }
    }

    // --- Favorites Control ---
    fun toggleFavorite(foodId: String) {
        val current = _favoriteFoods.value
        _favoriteFoods.value = if (current.contains(foodId)) {
            current - foodId
        } else {
            current + foodId
        }
    }

    // --- Cart Actions ---
    fun addFoodToCart(item: FoodItem, customizations: String, quantity: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = cartDao.getCartItems()
            val existing = items.firstOrNull { it.foodId == item.id && it.customizations == customizations }

            val r = FoodMockData.sampleRestaurants.firstOrNull { it.id == item.restaurantId }
            val rName = r?.name ?: "BiteSwift Diner"

            if (existing != null) {
                cartDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
            } else {
                cartDao.insertCartItem(
                    CartItemEntity(
                        foodId = item.id,
                        name = item.name,
                        price = item.price,
                        quantity = quantity,
                        imageUrl = item.imageUrl,
                        restaurantId = item.restaurantId,
                        restaurantName = rName,
                        customizations = customizations
                    )
                )
            }
            syncFirestoreSimulation()
        }
    }

    fun updateCartQuantity(cartItemId: Int, newQuantity: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            if (newQuantity <= 0) {
                val dbItem = cartDao.getCartItems().firstOrNull { it.id == cartItemId }
                if (dbItem != null) cartDao.deleteCartItem(dbItem)
            } else {
                val dbItem = cartDao.getCartItems().firstOrNull { it.id == cartItemId }
                if (dbItem != null) {
                    cartDao.updateCartItem(dbItem.copy(quantity = newQuantity))
                }
            }
            syncFirestoreSimulation()
        }
    }

    fun clearCart() {
        viewModelScope.launch(Dispatchers.IO) {
            cartDao.clearCart()
            _appliedPromoCode.value = null
            syncFirestoreSimulation()
        }
    }

    fun applyPromoCode(code: String): String {
        val promo = FoodMockData.samplePromos.firstOrNull { it.code.equals(code, ignoreCase = true) }
        return if (promo != null) {
            _appliedPromoCode.value = promo
            val desc = if (promo.discountPercent > 1.0) "$${promo.discountPercent.toInt()}" else "${(promo.discountPercent * 100).toInt()}%"
            "Promo code ${promo.code} successfully applied! Discount: $desc"
        } else {
            "Invalid Promo Code!"
        }
    }

    fun removePromoCode() {
        _appliedPromoCode.value = null
    }

    // --- Checkout & Payment Logic ---
    fun submitCheckoutOrder(paymentMethod: String, customAddress: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = cartDao.getCartItems()
            if (items.isEmpty()) return@launch

            val targetRestaurantId = items.first().restaurantId
            val r = FoodMockData.sampleRestaurants.firstOrNull { it.id == targetRestaurantId }
            val rName = r?.name ?: "BiteSwift Eatery"

            // Construct Summary json
            val itemsJson = JSONArray().apply {
                items.forEach {
                    val jobj = JSONObject()
                    jobj.put("name", it.name)
                    jobj.put("quantity", it.quantity)
                    jobj.put("price", it.price)
                    jobj.put("customizations", it.customizations)
                    put(jobj)
                }
            }.toString()

            val subtotal = items.sumOf { it.price * it.quantity }
            val discount = _appliedPromoCode.value?.let {
                if (it.discountPercent > 1.0) it.discountPercent else subtotal * it.discountPercent
            } ?: 0.0

            val deliveryFee = 2.99
            val tax = subtotal * 0.10
            val grandTotal = (subtotal + deliveryFee + tax - discount).coerceAtLeast(0.0)

            val riderName = FoodMockData.sampleRiders.random()

            val newOrder = OrderEntity(
                id = "order-" + UUID.randomUUID().toString().take(6),
                restaurantId = targetRestaurantId,
                restaurantName = rName,
                status = "PLACED",
                itemsJson = itemsJson,
                totalAmount = grandTotal,
                timestamp = System.currentTimeMillis(),
                deliveryAddress = customAddress.ifEmpty { userProfileDao.getUserProfile()?.address ?: "Default Address" },
                riderLatitude = r?.latitude ?: 40.7128f,
                riderLongitude = r?.longitude ?: -74.0060f,
                riderName = riderName
            )

            // Save to Local history
            orderDao.insertOrder(newOrder)

            // Increment profile points and deduct balance
            val currentProfile = userProfileDao.getUserProfile()
            if (currentProfile != null) {
                userProfileDao.insertProfile(
                    currentProfile.copy(
                        loyaltyPoints = currentProfile.loyaltyPoints + (subtotal.toInt() * 5),
                        balance = (currentProfile.balance - grandTotal).coerceAtLeast(0.0)
                    )
                )
            }

            // Set active tracking order
            _activeTrackingOrder.value = newOrder

            // Clear Cart and Promo
            cartDao.clearCart()
            _appliedPromoCode.value = null

            // Initial support message
            _supportChatMessages.value = listOf(
                SupportMessage("System", "Rider $riderName has been assigned to your order. Support chat has opened.", false, System.currentTimeMillis()),
                SupportMessage(riderName, "Hello there! I'm heading over to $rName to pick up your order. I will update you soon!", false, System.currentTimeMillis() + 1000)
            )

            // Trigger real-time tracking simulation
            startAnimatedTrackingSimulation(newOrder.id)
            syncFirestoreSimulation()
        }
    }

    private fun startAnimatedTrackingSimulation(orderId: String) {
        viewModelScope.launch {
            // PLACED -> PREPARING (8 seconds)
            delay(5000)
            var current = orderDao.getOrderById(orderId) ?: return@launch
            var updated = current.copy(status = "PREPARING")
            orderDao.insertOrder(updated)
            if (_activeTrackingOrder.value?.id == orderId) {
                _activeTrackingOrder.value = updated
                appendChat(updated.riderName, "Chef is preparing your fresh meal now! Almost ready.")
            }

            // OUT_FOR_DELIVERY (8 seconds) with moving coordinates simulation
            delay(6000)
            current = orderDao.getOrderById(orderId) ?: return@launch
            
            // Set starting point (restaurant coordinates) and end points (home targets)
            val startLat = 40.7128f
            val startLng = -74.0060f
            val endLat = 40.7250f 
            val endLng = -74.0200f

            updated = current.copy(status = "OUT_FOR_DELIVERY", riderLatitude = startLat, riderLongitude = startLng)
            orderDao.insertOrder(updated)
            if (_activeTrackingOrder.value?.id == orderId) {
                _activeTrackingOrder.value = updated
                appendChat(updated.riderName, "I have picked up your order and I'm on my way! Please see my location on the map.")
            }

            // Micro steps to move the rider
            val steps = 5
            for (i in 1..steps) {
                delay(3000)
                val currentOrder = orderDao.getOrderById(orderId) ?: break
                if (currentOrder.status != "OUT_FOR_DELIVERY") break

                val factor = i.toFloat() / steps.toFloat()
                val currentLat = startLat + (endLat - startLat) * factor
                val currentLng = startLng + (endLng - startLng) * factor

                updated = currentOrder.copy(riderLatitude = currentLat, riderLongitude = currentLng)
                orderDao.insertOrder(updated)
                if (_activeTrackingOrder.value?.id == orderId) {
                    _activeTrackingOrder.value = updated
                }
            }

            // ARRIVED (5 seconds)
            delay(3000)
            current = orderDao.getOrderById(orderId) ?: return@launch
            updated = current.copy(status = "ARRIVED", riderLatitude = endLat, riderLongitude = endLng)
            orderDao.insertOrder(updated)
            if (_activeTrackingOrder.value?.id == orderId) {
                _activeTrackingOrder.value = updated
                appendChat(updated.riderName, "I've arrived outside your building! See you soon.")
            }

            // DELIVERED
            delay(5000)
            current = orderDao.getOrderById(orderId) ?: return@launch
            updated = current.copy(status = "DELIVERED")
            orderDao.insertOrder(updated)
            if (_activeTrackingOrder.value?.id == orderId) {
                _activeTrackingOrder.value = updated
                appendChat("System", "Order delivered successfully. Thank you for using BiteSwift!", false)
            }
            syncFirestoreSimulation()
        }
    }

    fun submitRating(orderId: String, stars: Int, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                orderDao.insertOrder(order.copy(rating = stars, review = text))
            }
            _activeTrackingOrder.value = null // Close tracking overlay
            syncFirestoreSimulation()
        }
    }

    // --- Simulated Support Chat with Rider ---
    fun sendChatMessage(text: String) {
        val active = _activeTrackingOrder.value ?: return
        val currentMsg = _supportChatMessages.value.toMutableList()
        val userMsg = SupportMessage("Me", text, true, System.currentTimeMillis())
        currentMsg.add(userMsg)
        _supportChatMessages.value = currentMsg

        // Auto automated response from driver after delay
        viewModelScope.launch {
            delay(2000)
            val driverMsg = when {
                text.contains("gate", ignoreCase = true) || text.contains("code", ignoreCase = true) -> "Got it! Thanks for the code. Coming up."
                text.contains("utensils", ignoreCase = true) || text.contains("napkins", ignoreCase = true) -> "I'll double check with the server before exiting. Thanks!"
                text.contains("where", ignoreCase = true) || text.contains("location", ignoreCase = true) -> "I'm passing the central park main avenue now, traffic is moderate. Be there in 5 mins."
                else -> "Perfect, thank you! Be there soon."
            }
            appendChat(active.riderName, driverMsg)
        }
    }

    private fun appendChat(sender: String, message: String, isOutgoing: Boolean = false) {
        val currentMsg = _supportChatMessages.value.toMutableList()
        currentMsg.add(SupportMessage(sender, message, isOutgoing, System.currentTimeMillis()))
        _supportChatMessages.value = currentMsg
    }

    // --- Search & Category Controls ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCuisineCategory(category: CuisineCategory?) {
        _selectedCuisineCategory.value = category
    }

    fun selectRestaurant(restaurantId: String?) {
        _selectedRestaurantId.value = restaurantId
    }

    // --- Chef Gemini Recommender Call ---
    fun askGeminiChef(dietaryType: String, cravingKeyword: String) {
        viewModelScope.launch {
            _geminiLoading.value = true
            _geminiRecommendation.value = null
            try {
                val profile = userProfileDao.getUserProfile()
                val addr = profile?.address ?: "Downtown Metro"
                val result = GeminiService.getPersonalizedRecommendations(dietaryType, cravingKeyword, addr)
                _geminiRecommendation.value = result
            } catch (e: Exception) {
                _geminiRecommendation.value = "Chef was unable to connect. Please ensure you have configured your model correctly."
            } finally {
                _geminiLoading.value = false
            }
        }
    }

    fun clearGeminiChef() {
        _geminiRecommendation.value = null
    }

    // --- Delivery Rider Actions ---
    fun setRiderDuty(working: Boolean) {
        _riderDutyState.value = working
        viewModelScope.launch {
            val history = orderHistory.value
            if (working && history.isNotEmpty()) {
                // Assign a simulate delivery route to Rider
                val pending = history.filter { it.status == "PLACED" || it.status == "PREPARING" }
                _assignedRiderOrders.value = pending.take(2)
            } else {
                _assignedRiderOrders.value = emptyList()
            }
        }
    }

    fun riderAcceptOrder(orderId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                val updated = order.copy(status = "PREPARING")
                orderDao.insertOrder(updated)
                // Refresh list
                setRiderDuty(true)
            }
        }
    }

    fun riderStepDelivery(orderId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                val nextStatus = when (order.status) {
                    "PREPARING" -> "OUT_FOR_DELIVERY"
                    "OUT_FOR_DELIVERY" -> "ARRIVED"
                    else -> "DELIVERED"
                }
                val updated = order.copy(status = nextStatus)
                orderDao.insertOrder(updated)

                if (nextStatus == "DELIVERED") {
                    _riderCompletedTrips.value += 1
                    _riderEarningsToday.value += 8.50
                    _riderEarningsTotal.value += 8.50
                    // Trigger push notification update
                    val currentNotify = _notifications.value.toMutableList()
                    currentNotify.add(0, "Earnings Update: You earned ${"$"}8.50 for delivering order ${order.id}.")
                    _notifications.value = currentNotify
                }
                setRiderDuty(true)
                syncFirestoreSimulation()
            }
        }
    }

    // --- Profile Editing Updates ---
    fun updateProfileInfo(username: String, email: String, address: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = userProfileDao.getUserProfile() ?: return@launch
            userProfileDao.insertProfile(
                profile.copy(username = username, email = email, address = address)
            )
            syncFirestoreSimulation()
        }
    }

    fun toggleNotification(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = userProfileDao.getUserProfile() ?: return@launch
            userProfileDao.insertProfile(profile.copy(notificationEnabled = enabled))
        }
    }

    fun addSavedCard(cardHolder: String, number: String, expiry: String, type: String) {
        viewModelScope.launch(Dispatchers.IO) {
            paymentCardDao.insertCard(
                SavedPaymentCardEntity(
                    cardHolder = cardHolder,
                    cardNumber = number,
                    expiry = expiry,
                    cardType = type
                )
            )
        }
    }

    // --- Admin-Ready Backend Data Sync ---
    // Helper to simulate pulling schema records in Firestore database live Collections
    private suspend fun syncFirestoreSimulation() {
        val profile = userProfileDao.getUserProfile()
        val cartLocal = cartDao.getCartItems()
        val ordersLocal = orderDao.getAllOrdersFlow().firstOrNull() ?: emptyList()

        // Sync Firestore tables lists representation
        _firestoreUsers.value = listOf(
            "User profile: ID=1, name=${profile?.username ?: "Alex"}, email=${profile?.email ?: "alex@dev.com"}",
            "Local Saved addresses: [${profile?.address ?: ""}]",
            "Loyalty balance: ${profile?.loyaltyPoints ?: 250} points"
        )

        _firestoreRestaurants.value = FoodMockData.sampleRestaurants.map {
            "Restaurant: ${it.name}, Cuisine: ${it.category}, Rating: ${it.rating} (${it.ratingCount} reviews)"
        }

        _firestoreCarts.value = if (cartLocal.isEmpty()) {
            listOf("Active Carts: [] (Empty)")
        } else {
            cartLocal.map {
                "Cart Item: ${it.name}, Restaurant: ${it.restaurantName}, Quantity: ${it.quantity}, CUSTOMIZATIONS: ${it.customizations}"
            }
        }

        val ordersSimulatedList = ordersLocal.map {
            "Order Doc: ID=${it.id}, Total=${it.totalAmount}, Status=${it.status}, DestAddress=${it.deliveryAddress}"
        }
        _assignedRiderOrders.value = ordersLocal.filter { it.status == "PLACED" || it.status == "PREPARING" || it.status == "OUT_FOR_DELIVERY" }
    }

    fun addAdminMockRestaurant(restaurantName: String, category: String, fee: Double, address: String) {
        // Mocking direct Firestore writing schema additions
        val id = "r-" + UUID.randomUUID().toString().take(4)
        val newRestaurant = Restaurant(
            id = id,
            name = restaurantName,
            category = category,
            rating = 4.5,
            ratingCount = 1,
            deliveryTimeMin = 18,
            deliveryFee = fee,
            address = address,
            promoMessage = "Admin Added Feast Promo",
            bannerUrl = "burgers_banner",
            latitude = 40.7128f,
            longitude = -74.0060f,
            menuItems = listOf(
                FoodItem(id + "-f1", id, "Special Chef Specialty Combo", "Signature creation made premium for testing the ordering console.", 15.99, "burger_truffle", "Popular", true)
            )
        )
        // Simulate writing into our collections
        val currentRestaurants = _firestoreRestaurants.value.toMutableList()
        currentRestaurants.add(0, "Restaurant: ${newRestaurant.name} [LIVE MOCK], Cuisine: ${newRestaurant.category}, Rating: 4.5")
        _firestoreRestaurants.value = currentRestaurants
    }
}
