# Mobile Application Development Design Document
## StockSense – AMI Inventory Management System

**Project Name:** StockSense – AMI Inventory Management System  
**Organization:** Air Magic India (AMI)  
**Platform:** Android (Native Kotlin + Jetpack Compose)  
**Backend:** Google Firebase (Authentication, Cloud Firestore, Firebase Hosting)  
**Repository:** [github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager)  
**Prepared By:** Priyanshi (`@Priyanshi810`), Divya (`@Divya4f`), and Priyanshi Patel (`@PriyanshiPatel3015`)  

---

## 1. Introduction

### 1.1 Overview of the Project and Its Goals
**StockSense** is a native Android Manufacturing Resource Planning (MRP) and real-time inventory management application built for **Air Magic India (AMI)**. AMI manufactures and distributes fragrance-based consumer products across four core product lines and 30 fragrance variants (120 finished SKUs):
* **Air Freshener (`AF` – 200 ml):** 30 scents (`AMI-Air-01` to `AMI-Air-30`)
* **Air Freshener Refill (`AFR` – 200 ml):** 30 scents (`AMI-Air-Ref-01` to `AMI-Air-Ref-30`)
* **Car Perfume (`CF` – 35 ml):** 30 scents (`AMI-Car-01` to `AMI-Car-30`)
* **Car Perfume Refill (`CFR` – 35 ml):** 30 scents (`AMI-Car-Ref-01` to `AMI-Car-Ref-30`)

Prior to StockSense, factory floor tracking relied on manual registers and disconnected spreadsheets, causing stock discrepancies between raw chemicals, packaging materials, and ready-to-ship finished goods.

**Primary Project Goals:**
1. **End-to-End Material & Product Traceability:** Track 25 common packaging/base materials, 30 fragrance oils, 60 intermediate ready-made liquids, and 120 finished products in real time.
2. **Accurate Two-Tier Manufacturing:** Enforce standardized chemical mixing formulas (`AF/AFR`: 6% Fragrance Oil, 62.67% Sarvonol, 31.33% Heavy Water; `CF/CFR`: 15% Fragrance Oil, 42.50% Sarvonol, 42.50% Heavy Water) and atomic Bill of Materials (BOM) deductions when packing finished products.
3. **Strict Stock Integrity:** Prevent negative stock and double-selling through atomic Cloud Firestore transactions with zero bypasses.
4. **Role-Separated Workflows:** Provide focused interfaces for `ADMIN`, `PRODUCTION`, and `INVENTORY` staff.
5. **Actionable Analytics:** Deliver built-in visual charts (`Reports` tab) for top-selling products, category sales share, 7-day sales vs. production trends, inventory health, and material consumption.

### 1.2 Purpose of the Mobile Application Development Design Document
This document defines the complete technical, architectural, UI/UX, data, testing, and deployment design of **StockSense**. It serves as the blueprint for the engineering team during development, testing, maintenance, and future Phase 2 feature expansion.

### 1.3 Scope and Assumptions of the Mobile Application Development Process
**Scope:**
* Native Android mobile application (`minSdk = 26` / Android 8.0 Oreo through `targetSdk = 37`).
* Multi-user real-time synchronization backed by Firebase Authentication and Cloud Firestore.
* Role-based access control (`ADMIN`, `PRODUCTION`, `INVENTORY`), password reset via Android App Links, multi-item stock entry, order dispatch and cancellation/restoration, BOM configuration, audit logging, and management analytics.

**Assumptions:**
* Factory and warehouse staff use Android smartphones running Android 8.0 or higher with Wi-Fi or mobile data connectivity.
* Every staff member registers with a unique email address and password meeting the security policy (minimum 8 characters with letters, numbers, and at least one special character).
* All finished product formulations follow AMI's standardized two-tier liquid and BOM specifications unless updated by an `ADMIN` in `BOM Configuration`.

---

## 2. User Interface Design

### 2.1 Wireframes and Mockups of the User Interface

StockSense uses a high-clarity, **pure-white (`#FFFFFF`)**, **ink-black (`#111111`)**, and **emerald-green (`#16A34A`)** interface inspired by modern industrial inventory tools, branded with the **Air Magic India** logo.

```text
+----------------------------------+     +----------------------------------+
|        [Air Magic Logo]          |     |  [Logo] StockSense  [ADMIN] [->] |
|           StockSense             |     +----------------------------------+
|  [  Sign In  | Register Staff ]  |     |  Search product or SKU...   [##] |
|                                  |     |  [All] [AF] [AFR] [CF] [CFR]     |
|  [ Email Address              ]  |     | +------------------------------+ |
|  [ Password              (o)  ]  |     | | Amber Bakhoor(AF)          > | |
|                Forgot Password?  |     | | AMI-Air-06 • AF              | |
|                                  |     | | [READY]             50 units | |
|  [          SIGN IN           ]  |     | +------------------------------+ |
+----------------------------------+     | +------------------------------+ |
                                         | | Aqua Marine(CF)            > | |
                                         | | AMI-Car-01 • CF              | |
                                         | | [LOW STOCK]         32 units | |
                                         | +------------------------------+ |
                                         |                   [+ ADD STOCK ] |
                                         | [ FILTER: ALL ]  [ SORT: A-Z   ] |
                                         +----------------------------------+
                                         | Prod | Ord | Prod | Mat | Rep|Ov |
                                         +----------------------------------+
```

```text
+----------------------------------+     +----------------------------------+
|           OVERVIEW               |     |           ANALYTICS              |
|  Hello, Priyanshi   [6000 READY] |     |  Reports & Graphs [12 ORD|180 u] |
|  [120 SKUs] [115 Mat] [0 Low]    |     | +------------------------------+ |
| +--------------+ +-------------+ |     | | [Icon] Top Selling Products >| |
| |   [Icon]     | |   [Icon]    | |     | | Amber Bakhoor(AF) (40 u)     | |
| |   PRODUCTS   | |RAW MATERIALS| |     | +------------------------------+ |
| +--------------+ +-------------+ |     | +------------------------------+ |
| +--------------+ +-------------+ |     | | [Icon] Sales by Category    >| |
| |   [Icon]     | |   [Icon]    | |     | | AF vs AFR vs CF vs CFR       | |
| | SALES ORDERS | |  MAKE & MIX | |     | +------------------------------+ |
| +--------------+ +-------------+ |     | +------------------------------+ |
| +--------------+ +-------------+ |     | | [Icon] 7-Day Sales vs Prod  >| |
| |   [Icon]     | |   [Icon]    | |     | | Daily comparison bar chart   | |
| |  BOM CONFIG  | |  AUDIT LOGS | |     | +------------------------------+ |
+----------------------------------+     +----------------------------------+
```

### 2.2 User Experience (UX) Design
* **Minimal Cognitive Load:** Pure white backgrounds with `1.dp` `#E5E7EB` borders and pastel status pills (`READY` green, `LOW STOCK` amber, `OUT OF STOCK` red) make stock health readable at a glance.
* **Short, Natural Nomenclature:** Finished products display in the concise format `Amber Bakhoor(AF)` instead of verbose category prefixes; production tabs use plain English (`Make Products` and `Mix Liquid`).
* **Fast Multi-Item Workflows:** Both `Products → ADD STOCK`, `Materials → ADD STOCK`, and `Orders → Create Order` provide a searchable list with `- / Qty / +` controls per item so staff can update dozens of SKUs or dispatch multi-product orders in a single submission.
* **Sequential Order Numbering:** `Orders` automatically increments from the latest order (e.g., `Order 1` → `Order 2`) while keeping the field editable for custom invoice numbers.
* **Modal Bottom Sheets:** Tapping any product, material, order receipt, or Forgot Password opens a black-header, white-body `ModalBottomSheet` rather than cramped popup dialogs.

### 2.3 Responsive Design for Different Screen Sizes
* **Flexible Layouts:** Screens use `Modifier.fillMaxSize()`, `Modifier.weight(1f)` proportions, and `LazyColumn` / `LazyVerticalGrid(GridCells.Fixed(2))` so lists and 2-column grids adapt seamlessly across compact and large Android displays.
* **Scrollable Filter Strips:** Category chips (`All`, `AF`, `AFR`, `CF`, `CFR`) and segmented button rows sit inside `horizontalScroll(rememberScrollState())` containers to prevent clipping on narrow phones.
* **Single-Line Truncation:** Search placeholders and card titles use `maxLines = 1` / `maxLines = 2` with `TextOverflow.Ellipsis` to avoid multi-line layout shifts.
* **Edge-to-Edge Window Insets:** `MainActivity` enables `enableEdgeToEdge()`, and `MainAppScaffold` delegates `innerPadding` cleanly without nested `Scaffold` double-padding.

### 2.4 Accessibility Features for Users with Disabilities
* **High-Contrast Color System:** `#111111` text/buttons on `#FFFFFF` surfaces exceed WCAG AAA contrast standards; status badges pair text labels (`READY`, `LOW STOCK`, `OUT OF STOCK`, `CANCELLED`) with color coding so color-blind users never rely on color alone.
* **Content Descriptions:** All meaningful icons and brand images (`Air Magic India Logo`, `Back`, `Sign Out`, `Decrease`, `Increase`) define explicit `contentDescription` strings for TalkBack screen readers.
* **Touch Targets & Typography:** Primary action buttons use `46.dp–50.dp` heights (meeting Material `48dp` target guidelines), and typography uses scalable `sp` units that respect system font-size settings.
* **Inline Error Feedback:** Password mismatches and invalid inputs display immediate `supportingText` and high-contrast error banners.

---

## 3. Mobile Application Architecture

### 3.1 Architecture Patterns (MVVM)
StockSense follows the **Model–View–ViewModel (MVVM)** architectural pattern with unidirectional data flow:

```mermaid
graph LR
    UI["Jetpack Compose Screens<br/>(View Layer)"] -->|User Events| VM["AuthViewModel &<br/>InventoryViewModel"]
    VM -->|Exposes StateFlow| UI
    VM -->|Suspend Calls| Repo["InventoryRepository<br/>(Data & Domain Layer)"]
    Repo -->|Auth & Tokens| Auth["Firebase Authentication"]
    Repo -->|Real-time Streams &<br/>Atomic Transactions| FS["Cloud Firestore"]
```

* **View (`ui/screens/`):** Declarative `@Composable` screens observe `StateFlow` via `collectAsState()` and emit user intents.
* **ViewModel (`ui/viewmodel/`):** `AuthViewModel` and `InventoryViewModel` survive configuration changes, execute coroutines in `viewModelScope`, and manage loading/error UI states.
* **Model & Repository (`data/models/`, `data/repository/`):** `Models.kt` defines domain data classes (`RawMaterial`, `FinishedProduct`, `BillOfMaterials`, `SalesOrder`, `StockLog`, `UserProfile`), and `InventoryRepository.kt` encapsulates all Firebase operations.

### 3.2 Mobile Operating System Selection
* **Target Platform:** **Android** (`minSdk = 26` / Android 8.0 Oreo, `targetSdk = 37`).
* **Rationale:** Android devices are widely deployed across AMI's factory floor and dispatch teams, supporting USB debugging, adaptive icons, and verified App Links without iOS hardware dependencies.

### 3.3 Mobile Application Development Frameworks
* **Language:** Kotlin 2.2.10 (null safety, data classes, coroutines, extension properties).
* **UI Framework:** Jetpack Compose with Material 3 (`androidx.compose.material3`).
* **Concurrency & Reactive Streams:** Kotlin Coroutines + `StateFlow` / `callbackFlow`.

### 3.4 APIs and Integration with Server-Side Components
* **Firebase Authentication:** Email/password sign-in, staff registration, password reset emails (`sendPasswordResetEmail`), and in-app reset verification (`verifyPasswordResetCode`, `confirmPasswordReset`).
* **Cloud Firestore:** NoSQL document database organized into 6 collections (`users`, `raw_materials`, `finished_products`, `boms`, `sales_orders`, `stock_logs`), secured with `allow read, write: if request.auth != null;`.
* **Firebase Hosting & Android App Links:** Hosts `/.well-known/assetlinks.json` and `reset-password.html` on `ami-inventory-manager.firebaseapp.com` so password reset links open directly inside the StockSense app via `android:autoVerify="true"`.

---

## 4. Component Design

### 4.1 Component Hierarchy and Dependencies

```mermaid
graph TD
    MA["MainActivity"] --> MAE["MainAppEntry"]
    MAE -->|Unauthenticated| LS["LoginScreen<br/>(+ Forgot Password Sheet)"]
    MAE -->|Authenticated| MAS["MainAppScaffold"]
    MAS --> FGS["FinishedGoodsScreen<br/>(Grid/List + Add Stock Sheet)"]
    MAS --> OS["OrdersScreen<br/>(Create Order + Recent Orders)"]
    MAS --> PS["ProductionScreen<br/>(Make Products + Mix Liquid)"]
    MAS --> IS["InventoryScreen<br/>(Materials + Add Stock Sheet)"]
    MAS --> RS["ReportsScreen<br/>(5 Live Canvas Charts)"]
    MAS --> ADS["AdminDashboardScreen"]
    ADS --> BCS["BomConfigScreen"]
    ADS --> SLS["StockLogsScreen"]
```

### 4.2 Component Libraries and Reusable Modules
* **Jetpack Compose BOM & Material 3:** `OutlinedTextField`, `ModalBottomSheet`, `SingleChoiceSegmentedButtonRow`, `FilterChip`, `SuggestionChip`, `LazyVerticalGrid`, `LazyColumn`.
* **Material Icons Extended:** Domain-specific icons (`PrecisionManufacturing`, `LocalShipping`, `Science`, `BarChart`, `SettingsSuggest`, `History`).
* **Custom Reusable Components:**
  * `DribbbleActionBox` & `KpiMiniPill` (`AdminDashboardScreen.kt`)
  * `FinishedProductDribbbleCard` & `FinishedProductGridTile` (`FinishedGoodsScreen.kt`)
  * `RawMaterialCard` (`InventoryScreen.kt`)
  * `ReportCardShell`, `HorizontalBarRow`, `HealthStackedSection`, `LegendDot` (`ReportsScreen.kt`)

### 4.3 Best Practices for Designing and Implementing Components
* **Single Source of Truth:** Computed display helpers (`FinishedProduct.shortTag`, `FinishedProduct.shortDisplayName`, `RawMaterial.isLowStock`) live on the domain models in `Models.kt` so every screen renders identical formatting and thresholds.
* **Separation of Concerns:** UI screens never call Firebase APIs directly; all database mutations flow through `InventoryViewModel` → `InventoryRepository`.
* **Memoized Computations:** Expensive list filtering, sorting, and chart aggregations are wrapped in `remember(...)` keyed on state inputs.

### 4.4 State Management for Components
* **Global Reactive Streams:** `InventoryViewModel` converts Firestore `callbackFlow` listeners into hot `StateFlow`s via `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())`.
* **Local UI State:** Transient inputs (search queries, active category chips, bottom sheet visibility, and multi-item quantity maps using `mutableStateMapOf<String, String>()`) are scoped to the screen composable so entered quantities persist when switching category tabs.

---

## 5. Data Management

### 5.1 Local Storage and Caching
* **Firestore Offline Persistence:** Cloud Firestore caches queried collections locally on the device, allowing staff to browse products, materials, and BOMs even during brief factory Wi-Fi drops.
* **In-Memory StateFlow Cache:** Active collections remain cached in `InventoryViewModel` while the app is in the foreground, enabling instant tab switching and filtering with zero redundant network reads.

### 5.2 Data Retrieval and Manipulation Using APIs
* **Real-Time Retrieval:** `getRawMaterialsFlow()`, `getFinishedProductsFlow()`, `getSalesOrdersFlow()`, and `getStockLogsFlow()` stream live updates via Firestore `addSnapshotListener`.
* **Atomic Transactions:** `stockInMaterial`, `updateFinishedProductStock`, `fulfillSalesOrder`, `cancelSalesOrder`, `assembleFinishedProduct`, and `mixReadyMadeLiquid` execute inside `firestore.runTransaction { ... }` with **all reads strictly before any writes**.
* **Chunked Batch Writes:** `bulkUpdateFinishedProductStock` and `bulkStockInMaterials` chunk updates into batches of 200 items (400 Firestore operations per batch, within Firestore's 500-operation limit) using `FieldValue.increment` for race-free additions.

### 5.3 Data Synchronization and Conflict Resolution
* **Multi-User Real-Time Sync:** Changes committed by any logged-in device propagate automatically to all other connected devices via Firestore snapshot listeners.
* **Concurrency & Conflict Resolution:** Firestore transactions serialize conflicting writes automatically—if two users attempt to dispatch the same remaining finished stock simultaneously, the first succeeds and the second retries against the updated balance and is rejected cleanly with an `"Insufficient finished stock"` error.

### 5.4 Client-Side Data Validation
* **Authentication Validation (`AuthViewModel.kt`):**
  * Registration and password reset enforce **minimum 8 characters**, at least **1 letter**, at least **1 digit**, at least **1 special character**, and exact **Confirm Password** matching.
  * Switching between **Sign In** and **Register Staff** clears stale error states via `clearError()`.
* **Inventory & Manufacturing Validation:**
  * Numeric inputs strip/reject invalid non-numeric values; action buttons disable while `isOperating` is `true` to prevent duplicate submissions.
  * Zero negative-stock bypasses exist: `fulfillSalesOrder`, `assembleFinishedProduct`, and `mixReadyMadeLiquid` strictly require available stock `>=` required quantity.

---

## 6. Testing and Debugging

### 6.1 Automated Testing Frameworks
* **JUnit 4 (`app/src/test/java/com/ami/inventory/StockSenseUnitTest.kt`):**
  * Validates `FinishedProduct.shortTag` and `shortDisplayName` across `AF`, `AFR`, `CF`, and `CFR`.
  * Verifies Finished Goods low-stock criteria (`50+` = Ready, `1–49` = Low Stock, `0` = Out of Stock).
  * Verifies Raw Material low-stock criteria (`currentStock <= minStockThreshold`).
  * Verifies two-tier liquid mixing percentages (`6% / 62.67% / 31.33%` for AF/AFR; `15% / 42.5% / 42.5%` for CF/CFR).
* **Instrumentation Test Setup (`build.gradle.kts`):** Configured with `androidx.compose.ui:ui-test-junit4`, `androidx.test.espresso:espresso-core`, and `androidx.test.ext:junit`.

### 6.2 Debugging Tools
* **Android Studio & ADB:** USB debugging and deployment verified on physical Android hardware (`V2207`) via `adb devices` and `adb install -r`.
* **Gradle CLI & Signing Tools:** `gradlew.bat testDebugUnitTest assembleDebug` for build/test verification and `keytool` for SHA-1 / SHA-256 verification for Firebase Auth and Android App Links.
* **Firebase Console:** Authentication user monitoring, Cloud Firestore live data browser, and Security Rules simulator.

### 6.3 Manual Testing and User Acceptance Testing
* **Authentication & Deep Link Reset:** Verified Sign In, Register Staff with equal-width role buttons, error clearing on tab switch, Forgot Password email delivery, and App Link handling.
* **Inventory & Production Operations:** Verified multi-item `ADD STOCK` for both Products and Raw Materials, two-tier `Mix Liquid`, BOM-based `Make Products`, sequential `Orders` dispatch, and `Cancel & Restore Order`.
* **Reports & Role Isolation:** Verified that `Reports` (5 live charts excluding cancelled orders) and `Overview` appear only for `ADMIN`, while `PRODUCTION` and `INVENTORY` see only their designated tabs.

### 6.4 Error and Exception Handling
* **Repository-Level Wrapping:** Transactional operations return `Result<String>` (`Result.success(...)` / `Result.failure(e)`), translating `IllegalStateException` and Firebase exceptions into readable messages.
* **UI Error Banners:** ViewModels expose `actionMessage` and `AuthState.Error`, rendered inside dismissible high-contrast banners so failures never crash the app.

---

## 7. Build and Deployment

### 7.1 Build Tools
* **IDE & Build System:** Android Studio with Gradle Kotlin DSL (`app/build.gradle.kts`), Android Gradle Plugin, Kotlin Compose compiler plugin, and `com.google.gms.google-services`.
* **Optimization Rules:** `app/src/main/keepRules/rules.keep` and release build optimization (`packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")`) in `build.gradle.kts`.
* **Hosting CLI:** `firebase-tools` (`firebase.json`, `.firebaserc`) for deploying `assetlinks.json` and `reset-password.html`.

### 7.2 Deployment Strategies
* **Internal Factory Distribution:** Direct debug/release APK deployment via Android Studio or `adb install -r app-debug.apk`.
* **Google Play / Enterprise Distribution:** Signed Android App Bundle (`.aab`) with release keystore SHA-256 added to Firebase Console and `assetlinks.json`.
* **Backend & Rules Deployment:** Firestore Security Rules published in Firebase Console (`allow read, write: if request.auth != null;`) and Firebase Hosting deployed via `npx firebase-tools deploy --only hosting`.

### 7.3 Optimization and Performance Monitoring
* **Efficient Lists & Grids:** `LazyColumn` and `LazyVerticalGrid` use stable `key = { it.id }` identifiers to minimize recompositions across 120+ items.
* **Lifecycle-Aware Streams:** `SharingStarted.WhileSubscribed(5000)` automatically pauses Firestore flow collection 5 seconds after the UI goes to the background, conserving battery and Firestore reads.
* **Lightweight Vector & Canvas Graphics:** Adaptive launcher icon (`ic_launcher_foreground.png` + `ic_launcher_background.xml`) and custom Compose `Canvas` charts avoid heavy third-party charting libraries, keeping APK size small and rendering smooth at 60 fps.

---

## 8. Conclusion
The **StockSense – AMI Inventory Management System** Mobile Application Development Design Document establishes a cohesive, scalable, and production-oriented blueprint for AMI's inventory and manufacturing operations. Built with **Kotlin**, **Jetpack Compose**, **MVVM**, and **Google Firebase**, the application unifies role-based access control, two-tier chemical formulation, strict BOM auto-deduction, multi-item stock management, order dispatch and cancellation, and live analytical reporting into a responsive, high-contrast mobile experience.
