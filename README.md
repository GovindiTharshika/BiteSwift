# ⚡ BiteSwift

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI--Framework-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design--System-Material%203-FF5722?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![Room](https://img.shields.io/badge/Database-Room-00ACC1?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Gemini](https://img.shields.io/badge/Generative--AI-Gemini%203.5--Flash-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://ai.google.dev/)

> **Feast Instantly • Live Swiftly.**
> 
> A sleek, high-performance food delivery platform centering real-time order tracking, sandbox payment, multi-role interactions, and AI-powered recommendations.

---

## 🎨 Visual Identity & Core Theme
BiteSwift leverages a customized **Dark Cosmic Slate Theme** and the **Material 3 Dynamic Color System** to deliver a visually engaging, eye-safe mobile experience.
* **Primary Palette**: Vibrant *Primary Orange* (`#FF5722`) contrasted with warm *Secondary Gold* accents.
* **Canvas Design**: Utilizes generous negative space, sophisticated gradient grids, and fluid custom animations.
* **Iconography & Typography**: Elegant Space Grotesk-styled typography combined with filled Material Symbols.

---

## 🚀 Key Functional Modules

```
                    ┌──────────────────────────┐
                    │       BiteSwift          │
                    │      (Main Entry)        │
                    └────────────┬─────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         ▼                       ▼                       ▼
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Customer Role  │     │   Rider Role    │     │   Admin Role    │
├─────────────────┤     ├─────────────────┤     ├─────────────────┤
│ • AI Advisor    │     │ • Duty Control  │     │ • Queue Manager │
│ • Cuisine Grid  │     │ • Telemetry     │     │ • Live States   │
│ • Cart & Promo  │     │ • Safe Transit  │     │ • Global Override│
│ • Live Radar    │     │ • Speed Records │     │ • System Logs   │
└─────────────────┘     └─────────────────┘     └─────────────────┘
```

### 1. Unified Multi-Role Simulator
The application features a fully dynamic multi-role environment allowing seamless toggling between three distinct roles:
* **Customer Interface**: Full-fledged navigation including dynamic search, detailed restaurant portfolios, customized toppings options, real-time checkout with coupon discounts, and map-guided delivery tracking.
* **Rider Console**: Integrated interactive deliveries control panel with dynamic active maps, duty state toggles, visual speed counters, completed trips, and structured earnings dashboards.
* **Admin Control Center**: Integrated system dashboard containing a global queue of active orders, mock databases live logs, and manual states override panels.

### 2. High-Tech Splash & Onboarding
* **Interactive Onboarding Pager**: Experience smooth horizontal pages highlighting key value propositions. Fully equipped with an *Infinite Spring-Pulsing Glow*, micro-badges, and animated selector dots.
* **Diagnostic Loader Splash**: Displays an elegant circular glowing brand icon alongside rotating high-tech mock diagnostic messages simulating background setup steps.

### 3. Generative Cooking Advisor (Gemini API)
Integrated with the power of `gemini-3.5-flash`:
* Users specify dietary constraints (e.g., Vegan, Keto, Spicy, Halal) and craving keywords (cheese, light, savory).
* The AI Chef generates custom dish suggestions tailored with localized mock listings, presented directly inside an elegant UI card.

### 4. Robust Local Room Persistence
All persistent cart details, user profile stats, payment configurations, and completed order summaries are tracked safely via local SQLite tables powered by **Room**.

---

## 🛠️ Technological Architecture
The implementation strictly follows the modern **MVVM (Model-View-ViewModel)** architectural pattern:

* **Presentation Layer (`UI & Composables`)**: Built entirely with Jetpack Compose, emphasizing performance, fluid transitions (`AnimatedContent`), and accessibility labels.
* **Business Logic (`ViewModel & States`)**: Unified `BiteSwiftViewModel` manages centralized state transformations and broadcasts them securely using `MutableStateFlow` (observed safely in UI with `.collectAsStateWithLifecycle()`).
* **Data Layer (`Room SQLite & Retrofit Service`)**:
  * `BiteSwiftDatabase` organizes structural local data persistence:
    * `CartItemEntity` → Stored in `"cart_items"`
    * `OrderEntity` → Stored in `"orders"`
    * `UserProfileEntity` → Stored in `"user_profile"`
    * `SavedPaymentCardEntity` → Stored in `"payment_cards"`
  * `GeminiService` implements secure remote communication with Google Generative API endpoints.

---

## ⚙️ Fast Command Console

### Compile and Build Applet
To build the application and produce valid compilable builds:
```bash
gradle assembleDebug
```

### Run Local JVM Unit & Robolectric Tests
BiteSwift comes packaged with powerful local tests for fast verification of core layout resources, content strings, and view components:
```bash
gradle :app:testDebugUnitTest
```

### Visual Regression (Roborazzi Screenshots)
To record reference layouts or verify interface consistency against Visual Slop:
* **Verify**: `gradle :app:verifyRoborazziDebug`
* **Record**: `gradle :app:recordRoborazziDebug`

---

## 🔒 Configuration & Secrets Management
API Keys and sensitive coordinates are managed cleanly through `BuildConfig` and the **AI Studio Secrets Panel**:

1. Open the **Secrets panel** in the AI Studio environment.
2. Add your custom credentials using key `GEMINI_API_KEY`.
3. Build files auto-generate access coordinates at compile-time:
```kotlin
val apiKey = BuildConfig.GEMINI_API_KEY
```
