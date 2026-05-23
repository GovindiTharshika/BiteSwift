package com.example.data.model

data class CuisineCategory(
    val id: String,
    val name: String,
    val iconName: String // Material Icons name or emoji
)

data class CustomizationOption(
    val groupName: String,
    val maxSelection: Int,
    val selections: List<CustomizationItem>
)

data class CustomizationItem(
    val name: String,
    val price: Double
)

data class FoodItem(
    val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val isPopular: Boolean,
    val customizations: List<CustomizationOption> = emptyList()
)

data class Restaurant(
    val id: String,
    val name: String,
    val category: String,
    val rating: Double,
    val ratingCount: Int,
    val deliveryTimeMin: Int,
    val deliveryFee: Double,
    val address: String,
    val promoMessage: String?,
    val bannerUrl: String,
    val latitude: Float,
    val longitude: Float,
    val menuItems: List<FoodItem> = emptyList()
)

data class PromoOffer(
    val code: String,
    val title: String,
    val discountPercent: Double,
    val minOrderAmount: Double,
    val description: String,
    val imageUrl: String
)

data class Review(
    val id: String,
    val username: String,
    val avatarLetters: String,
    val rating: Int,
    val timestamp: Long,
    val comment: String
)

data class SupportMessage(
    val senderName: String,
    val content: String,
    val isOutgoing: Boolean,
    val timestamp: Long
)

// Seed Data helper to make the UI look immediately amazing like UberEats/DoorDash
object FoodMockData {
    val categories = listOf(
        CuisineCategory("1", "Burgers", "🍔"),
        CuisineCategory("2", "Pizza", "🍕"),
        CuisineCategory("3", "Asian", "🍜"),
        CuisineCategory("4", "Desserts", "🍰"),
        CuisineCategory("5", "Health", "🥗"),
        CuisineCategory("6", "Coffee", "☕"),
        CuisineCategory("7", "Tacos", "🌮"),
        CuisineCategory("8", "Chicken", "🍗")
    )

    val burgerOptions = listOf(
        CustomizationOption(
            "Select Size", 1, listOf(
                CustomizationItem("Regular Sized", 0.0),
                CustomizationItem("Double Patty Feast", 3.49),
                CustomizationItem("Triple Stack Giant", 5.99)
            )
        ),
        CustomizationOption(
            "Add Ons", 3, listOf(
                CustomizationItem("Extra Aged Cheddar", 0.99),
                CustomizationItem("Crispy Maple Bacon", 1.49),
                CustomizationItem("Smoked Jalapenos", 0.79),
                CustomizationItem("Truffle Aioli", 1.25)
            )
        )
    )

    val pizzaOptions = listOf(
        CustomizationOption(
            "Crust Style", 1, listOf(
                CustomizationItem("Classic Hand-Tossed", 0.0),
                CustomizationItem("Thin & Crispy Roman", 1.00),
                CustomizationItem("Mozzarella Stuffed Crust", 2.99)
            )
        ),
        CustomizationOption(
            "Toppings", 4, listOf(
                CustomizationItem("Extra Pepperoni", 1.89),
                CustomizationItem("Wild Forest Mushrooms", 1.25),
                CustomizationItem("Sweet Honey Glazed Ham", 1.50),
                CustomizationItem("Fresh Italian Burrata", 2.49)
            )
        )
    )

    val sampleRestaurants = listOf(
        Restaurant(
            id = "r1",
            name = "Gourmet Craft Burgers",
            category = "Burgers",
            rating = 4.8,
            ratingCount = 340,
            deliveryTimeMin = 15,
            deliveryFee = 1.99,
            address = "54 Main Heights, Downtown Metro",
            promoMessage = "Buy 1 Get 1 Free on Signature Baconator",
            bannerUrl = "burgers_banner",
            latitude = 40.7128f,
            longitude = -74.0060f,
            menuItems = listOf(
                FoodItem("f1", "r1", "Smoky Truffle Burger", "Aged beef patty, caramelized wild mushrooms, white cheddar, and rich truffle emulsion sauce.", 12.99, "burger_truffle", "Popular", true, burgerOptions),
                FoodItem("f2", "r1", "The Fiery Bacon Burger", "Spicy pepper jack, jalapeno crisp, crispy bacon, house habanero BBQ relish.", 13.49, "burger_fiery", "Burgers", false, burgerOptions),
                FoodItem("f3", "r1", "Steakhouse BBQ Masterpiece", "Crispy onion strings, smoked provolone, homemade Kentucky bourbon glaze.", 14.25, "burger_bbq", "Burgers", true, burgerOptions),
                FoodItem("f4", "r1", "Avocado Green Salad", "Organic avocados, garden spinach, crumbled goat cheese, pine nuts, lemon zesty dressing.", 8.99, "burger_salad", "Salads", false)
            )
        ),
        Restaurant(
            id = "r2",
            name = "Verona Woodfired Pizzeria",
            category = "Pizza",
            rating = 4.9,
            ratingCount = 512,
            deliveryTimeMin = 22,
            deliveryFee = 2.49,
            address = "12 Little Italy Lane, Metro East",
            promoMessage = "$5 Off On Orders Over $30 with code FAST30",
            bannerUrl = "pizza_banner",
            latitude = 40.7180f,
            longitude = -74.0120f,
            menuItems = listOf(
                FoodItem("f5", "r2", "Truffle Prosciutto Pizza", "San Marzano marinara, sweet organic prosciutto, wild mushrooms, fresh burrata, drizzled white truffle oil.", 18.99, "pizza_prosciutto", "Popular", true, pizzaOptions),
                FoodItem("f6", "r2", "The Smoky Pepperoni Fest", "Double artisanal cups of spicy Calabrese pepperoni, house marinara, garlic-infused oils.", 16.50, "pizza_pepperoni", "Pizza", true, pizzaOptions),
                FoodItem("f7", "r2", "Caprese Garden Classic", "Sweet cherry heirloom tomatoes, freshly sliced buffalo mozzarella, organic basil, aged balsamic glaze.", 14.99, "pizza_caprese", "Pizza", false, pizzaOptions)
            )
        ),
        Restaurant(
            id = "r3",
            name = "Tokyo Zen Fusion Ramen",
            category = "Asian",
            rating = 4.7,
            ratingCount = 289,
            deliveryTimeMin = 28,
            deliveryFee = 3.99,
            address = "78 Sakura Boulevard, West District",
            promoMessage = "Free Miso Soup with every Ramen bowl",
            bannerUrl = "ramen_banner",
            latitude = 40.7090f,
            longitude = -74.0040f,
            menuItems = listOf(
                FoodItem("f8", "r3", "Tonnkotsu Imperial Bowl", "24-hr rich pork broth, slow-braised chashu pork, soy-marinated soft boiled egg, local bamboo shoot, charred nori sheet.", 15.99, "asian_ramen", "Popular", true),
                FoodItem("f9", "r3", "Avocado Crispy Bao Trio", "Fluffy steamed lotus buns stacked with sweet glazed spicy pork belly, crisp slaw, and dynamic wasabi mayo.", 11.49, "asian_bao", "Sides", false),
                FoodItem("f10", "r3", "Sweet Honey Sesame Chicken", "Wok-fired crunchy bite-sized chicken, sticky local honey glaze, roasted white sesame seeds.", 14.25, "asian_chicken", "Rice Bowls", true)
            )
        ),
        Restaurant(
            id = "r4",
            name = "Patisserie Royale & Sweet Cafe",
            category = "Desserts",
            rating = 4.6,
            ratingCount = 176,
            deliveryTimeMin = 12,
            deliveryFee = 0.99,
            address = "90 Sugar Way, Central Galleria",
            promoMessage = "Loyalty Special: Double points on Pistachio Choux",
            bannerUrl = "desserts_banner",
            latitude = 40.7150f,
            longitude = -74.0090f,
            menuItems = listOf(
                FoodItem("f11", "r4", "Decadent Valrhona Fondant", "Rich lava heart chocolate cake, Madagascan vanilla bean pod gelato scoop.", 7.99, "desserts_lava", "Popular", true),
                FoodItem("f12", "r4", "Matcha Berry Mill-Feuille", "Layers of flaky roasted pastry, Kyoto matcha chantilly cream, wild raspberries.", 8.49, "desserts_matcha", "Desserts", false),
                FoodItem("f13", "r4", "Pistachio Croissant Master", "Warmed artisanal butter croissant filed to the brim with rich pistachio praline paste.", 5.95, "desserts_croissant", "Bakery", true)
            )
        ),
        Restaurant(
            id = "r5",
            name = "Green Leaf Nourish Bar",
            category = "Health",
            rating = 4.5,
            ratingCount = 98,
            deliveryTimeMin = 18,
            deliveryFee = 2.99,
            address = "21 Vitality Street, Uptown Green",
            promoMessage = "10% off your healthy meal with code ALIVE10",
            bannerUrl = "health_banner",
            latitude = 40.7200f,
            longitude = -74.0020f,
            menuItems = listOf(
                FoodItem("f14", "r5", "Açai Berry Superbowl", "Raw Brazilian açai blend, coconut flakes, gluten-free almond granola, sweet fresh organic fruits.", 9.50, "health_acai", "Popular", true),
                FoodItem("f15", "r5", "Nourishing Sesame Crispy Tofu", "Roasted organic tofu, warm organic tri-color quinoa, pickled edamame, and fiery peanut ginger squeeze.", 12.49, "health_bowl", "Bowls", false),
                FoodItem("f16", "r5", "Green Glow cold press juice", "Hydrating juice from organic celery, golden honeycrisp apple, organic ginger root, cucumber, and lemon juice.", 6.50, "health_juice", "Drinks", true)
            )
        )
    )

    val samplePromos = listOf(
        PromoOffer("FAST30", "$5 OFF", 5.0, 30.0, "Get $5 off on Verona Pizzeria woodfired specials", "promo_pizzas"),
        PromoOffer("BOGO50", "50% OFF", 0.5, 20.0, "Receive 50% discount on second burger combo", "promo_burgers"),
        PromoOffer("SWEET15", "15% DISCOUNT", 0.15, 15.0, "A lovely 15% discount for Patisserie Royale sweet treats", "promo_sweet")
    )

    val sampleReviews = listOf(
        Review("v1", "Amelia Stone", "AS", 5, System.currentTimeMillis() - 86400000, "Absolutely phenomenal smoky truffle burger! Speed of delivery was mind blowing, packed beautifully in heat-sealed paper bags. A staple for my Sunday nights!"),
        Review("v2", "Jackson Lee", "JL", 5, System.currentTimeMillis() - 250000000, "The hand-tossed Roman crust pizza on Verona is to die for. Searing wood-fired flavor with sweet, fresh, gooey burrata. Strongly recommended."),
        Review("v3", "Sophia Parker", "SP", 4, System.currentTimeMillis() - 400000000, "Delicious Tonkotsu! Broth was incredibly rich and thick. Took around 30 minutes to arrive in outer Metro, but it was well worth the wait.")
    )

    val sampleRiders = listOf("Rider Max", "Rider Sean", "Rider Leo", "Rider Elena")
}
