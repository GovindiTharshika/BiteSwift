package com.example.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodId: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String,
    val restaurantId: String,
    val restaurantName: String,
    val customizations: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val restaurantId: String,
    val restaurantName: String,
    val status: String, // PLACED, PREPARING, OUT_FOR_DELIVERY, ARRIVED, DELIVERED
    val itemsJson: String, // JSON serialization of cart items
    val totalAmount: Double,
    val timestamp: Long,
    val deliveryAddress: String,
    val riderLatitude: Float,
    val riderLongitude: Float,
    val riderName: String,
    val rating: Int = 0,
    val review: String = ""
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val email: String,
    val avatarUri: String,
    val address: String,
    val loyaltyPoints: Int,
    val balance: Double,
    val isRiderDuty: Boolean,
    val notificationEnabled: Boolean
)

@Entity(tableName = "payment_cards")
data class SavedPaymentCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cardHolder: String,
    val cardNumber: String,
    val expiry: String,
    val cardType: String // Visa, Mastercard, AMEX
)

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun getCartItemsFlow(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items")
    suspend fun getCartItems(): List<CartItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity)

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Delete
    suspend fun deleteCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrdersFlow(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Update
    suspend fun updateOrder(order: OrderEntity)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)
}

@Dao
interface PaymentCardDao {
    @Query("SELECT * FROM payment_cards")
    fun getAllCardsFlow(): Flow<List<SavedPaymentCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: SavedPaymentCardEntity)

    @Delete
    suspend fun deleteCard(card: SavedPaymentCardEntity)
}

@Database(
    entities = [CartItemEntity::class, OrderEntity::class, UserProfileEntity::class, SavedPaymentCardEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BiteSwiftDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun paymentCardDao(): PaymentCardDao

    companion object {
        @Volatile
        private var INSTANCE: BiteSwiftDatabase? = null

        fun getDatabase(context: Context): BiteSwiftDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiteSwiftDatabase::class.java,
                    "biteswift_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
