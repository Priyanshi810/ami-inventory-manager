# Mobile Application Development Design Document
## StockSense – AMI Inventory Management System

**Project Name:** StockSense – AMI Inventory Management System  
**Organization:** Air Magic India (AMI)  
**Platform:** Android Mobile Application  
**Repository:** [github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager)  
**Prepared By:** Priyanshi, Divya, and Priyanshi Patel  

---

## 1. Introduction

### 1.1 Overview of the Project and Its Goals
**StockSense** is an Android mobile application designed for **Air Magic India (AMI)** to manage daily factory production, raw material stock, and customer order dispatches in one place.

AMI manufactures fragrance products across **4 product lines** and **30 fragrances** (120 finished products in total):
* **Air Freshener (`AF` – 200 ml)** — 30 fragrances
* **Air Freshener Refill (`AFR` – 200 ml)** — 30 fragrances
* **Car Perfume (`CF` – 35 ml)** — 30 fragrances
* **Car Perfume Refill (`CFR` – 35 ml)** — 30 fragrances

Previously, tracking raw chemicals, bottles, caps, boxes, and ready-to-sell stock was done on paper and spreadsheets, which easily led to stock mismatches and delays.

**Key Goals of StockSense:**
1. **Live Stock Visibility:** Show exact counts of all 120 finished products and 115 raw materials & bulk liquids in real time.
2. **Accurate Production Tracking:** Automatically deduct raw chemicals when mixing liquid batches and deduct bottles, caps, boxes, and liquid when packing finished products.
3. **Prevent Stock Mistakes:** Block orders or production runs if required items are out of stock, and allow cancelling an order to restore stock back automatically.
4. **Role-Based Access:** Give each staff member (`Admin`, `Production`, `Inventory`) only the screens they need for their job.
5. **Simple Business Reports:** Provide visual graphs so the Admin can immediately see top-selling products, category sales, and stock health.

### 1.2 Purpose of the Mobile Application Development Design Document
This document explains how **StockSense** is designed—covering its screens, user experience, system structure, data handling, testing, and deployment—so the team has a clear guide for building, reviewing, and maintaining the application.

### 1.3 Scope and Assumptions
**Scope:**
* Covers the complete Android mobile app for AMI staff, including login/registration, password recovery, product and material stock updates, liquid mixing, product manufacturing, order dispatch/cancellation, audit history, and visual reports.

**Assumptions:**
* Staff members use Android smartphones (Android 8.0 or newer) with an active Wi-Fi or mobile internet connection.
* Each staff member uses their own registered email and password to sign in.
* Standard recipes (Bill of Materials) and liquid mixing ratios remain consistent unless updated by the Admin.

---

## 2. User Interface Design

### 2.1 Wireframes and Mockups of the User Interface
The app uses a clean **pure white** background with **black** action buttons and **green / amber / red** status badges so staff can read stock levels quickly even in a busy warehouse.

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
| +--------------+ +-------------+ |     | | Top Selling Products       > | |
| |   PRODUCTS   | |RAW MATERIALS| |     | | Amber Bakhoor(AF) (40 u)     | |
| +--------------+ +-------------+ |     | +------------------------------+ |
| +--------------+ +-------------+ |     | | Sales by Category          > | |
| | SALES ORDERS | |  MAKE & MIX | |     | | AF vs AFR vs CF vs CFR       | |
| +--------------+ +-------------+ |     | +------------------------------+ |
| +--------------+ +-------------+ |     | | 7-Day Sales vs Production  > | |
| |  BOM CONFIG  | |  AUDIT LOGS | |     | | Daily comparison bar chart   | |
| +--------------+ +-------------+ |     | +------------------------------+ |
+----------------------------------+     +----------------------------------+
```

### 2.2 User Experience (UX) Design
* **Easy-to-Read Names:** Products are shown in short form like `Amber Bakhoor(AF)` instead of long text, and factory tabs use simple words like **Make Products** and **Mix Liquid**.
* **Fast Bulk Entry:** Instead of updating one product at a time, staff can tap **Add Stock** (or **Create Order**), search or switch between `AF`, `AFR`, `CF`, and `CFR`, enter different quantities for multiple items, and save everything with one tap.
* **Automatic Order Numbers:** Order numbers automatically continue in sequence (`Order 1`, `Order 2`, `Order 3`) while still letting staff type a custom number if needed.
* **Clean Pop-up Sheets:** Tapping any product, material, or past order opens a neat bottom sheet with quick buttons rather than cluttering the main screen.

### 2.3 Responsive Design for Different Screen Sizes
* Lists and 2-column product grids automatically stretch to fit both small and large Android phones.
* Category filter chips scroll horizontally so they never get cut off on narrower screens.
* Search placeholders and product titles stay on clean single or double lines without breaking the layout.

### 2.4 Accessibility Features for Users with Disabilities
* **Clear Contrast & Labels:** Dark text on a pure white background makes everything easy to read. Status badges always show both a **color** and a **word** (`READY`, `LOW STOCK`, `OUT OF STOCK`), helping users with color blindness.
* **Screen Reader Support:** Icons and logos include descriptive labels so Android TalkBack can read buttons aloud.
* **Comfortable Tap Areas:** Buttons are sized generously for easy tapping, and text scales cleanly with the phone's font size settings.

---

## 3. Mobile Application Architecture

### 3.1 Architecture Pattern (MVVM)
StockSense uses the **MVVM (Model–View–ViewModel)** pattern to keep the design organized and easy to maintain:

```mermaid
graph LR
    UI["App Screens<br/>(What the user sees)"] --> VM["ViewModels<br/>(Handles screen actions & state)"]
    VM --> Repo["Repository<br/>(Business rules & stock checks)"]
    Repo --> Cloud["Firebase Cloud<br/>(Login & Live Database)"]
```

* **Screens (View):** Display lists, forms, buttons, and charts.
* **ViewModels:** Hold screen data safely and run background tasks when buttons are tapped.
* **Repository & Models:** Contain all business rules (liquid formulas, BOM deductions, order rules) and talk to Firebase.

### 3.2 Mobile Operating System Selection
* **Selected OS:** **Android** (supports Android 8.0 Oreo and all newer versions up to the latest Android).
* **Why Android:** All factory and warehouse staff already use Android smartphones, making testing, installation, and daily use simple and cost-effective.

### 3.3 Mobile Application Development Frameworks
* **Programming Language:** **Kotlin** (modern, safe, official language for Android).
* **UI Toolkit:** **Jetpack Compose** with **Material 3** (lets us build clean, reactive screens and custom charts quickly).

### 3.4 APIs and Server-Side Integration
* **Firebase Authentication:** Handles staff login, registration, and password reset emails.
* **Cloud Firestore:** Stores all products, raw materials, recipes (BOMs), orders, user roles, and activity logs in the cloud with instant updates.
* **Firebase Hosting & App Links:** Hosts the verification file so clicking a "Reset Password" email link on a phone opens directly inside the StockSense app.

---

## 4. Component Design

### 4.1 Component Hierarchy and Dependencies
* **Main Entry (`MainActivity`):** Checks if a staff member is logged in or opening a password-reset link.
  * If **not logged in** → shows the **Login & Register** screen (with Forgot Password).
  * If **logged in** → opens the **Main Navigation** with tabs based on the user's role:
    * **Admin:** `Products`, `Orders`, `Produce`, `Materials`, `Reports`, `Overview` (plus `BOM Config` and `Audit Logs`).
    * **Production:** `Products`, `Produce`, `Materials`.
    * **Inventory:** `Products`, `Orders`, `Materials`.

### 4.2 Component Libraries and Reusable Modules
* Standard **Material 3** components (cards, search bars, chips, segmented buttons, bottom sheets).
* **Reusable Custom Blocks:**
  * **Dashboard Action Boxes** (icon + label cards on the Overview screen).
  * **Product & Material Cards** (consistent white cards with status pills and quantities).
  * **Chart Cards & Bar Rows** (reusable graph blocks used across all 5 reports).

### 4.3 Best Practices for Designing and Implementing Components
* **Keep Screens Simple:** Screens only show data and send user actions; all math and database rules live in one central place.
* **Consistent Naming & Rules:** Product short names (`Amber Bakhoor(AF)`) and low-stock checks are defined once on the data model so every screen shows the exact same numbers and labels.

### 4.4 State Management for Components
* Live lists from the cloud automatically update the screen whenever data changes.
* Temporary screen inputs—like search text, selected category tabs, and quantities typed across multiple tabs—are kept cleanly in memory until the user taps **Save** or **Dispatch**.

---

## 5. Data Management

### 5.1 Local Storage and Caching
* **Offline Cache:** Cloud Firestore automatically keeps a local copy of recently viewed data on the phone so staff can still view lists if Wi-Fi briefly drops.
* **In-Memory State:** Loaded lists stay ready in memory while using the app, making tab switching instant.

### 5.2 Data Retrieval and Manipulation
* **Live Updates:** The app listens to Firebase continuously, so any stock change made on one phone appears on all other phones within a second.
* **Safe Multi-Step Updates:** Operations like dispatching an order, cancelling an order, mixing liquid, or packing products happen as a single all-or-nothing step—either every material and product updates together, or nothing changes.

### 5.3 Data Synchronization and Conflict Resolution
* Multiple staff members can use StockSense at the same time on different phones.
* If two staff members try to dispatch the same last few units at the exact same moment, Firebase processes one first and blocks the second with a clear *"Insufficient finished stock"* message so inventory never goes negative.

### 5.4 Client-Side Data Validation
* **Password Security:** New accounts and password resets require at least **8 characters**, including a **letter**, a **number**, a **special character**, and a matching **Confirm Password**.
* **Stock Checks:** Dispatching orders, mixing liquids, and making products are strictly blocked if any required bottle, cap, box, chemical, or finished unit is missing.

---

## 6. Testing and Debugging

### 6.1 Automated Testing Frameworks
* **JUnit 4:** Automated unit tests verify product short naming (`AF`, `AFR`, `CF`, `CFR`), finished goods and raw material low-stock limits, and liquid mixing percentages (`6% / 62.67% / 31.33%` for AF and `15% / 42.5% / 42.5%` for CF).
* **UI Testing Setup:** Espresso and Compose UI test libraries are configured in the project for screen-level verification.

### 6.2 Debugging Tools
* **Android Studio & Logcat:** Used for inspecting app logs, layout previews, and build output.
* **USB Debugging (ADB):** Used to install and test the app directly on physical Android smartphones.
* **Firebase Console:** Used to verify user accounts, database records, and security rules in real time.

### 6.3 Manual Testing and User Acceptance Testing
* **End-to-End Checks on Phone:** Tested login/registration, Forgot Password reset flow, multi-item stock addition, liquid mixing, BOM product making, sequential order dispatch, order cancellation (stock restoration), and all 5 Admin reports.

### 6.4 Error and Exception Handling
* All database and login actions are wrapped in safe error handlers.
* If something goes wrong (such as wrong password, missing stock, or network issue), the app shows a clear, friendly message banner instead of crashing.

---

## 7. Build and Deployment

### 7.1 Build Tools
* **Android Studio & Gradle:** Compiles Kotlin code, packages resources, and generates the installable Android APK/App Bundle.
* **Firebase CLI:** Deploys the hosting files used for password reset and App Links verification.

### 7.2 Deployment Strategies
* **Factory & Team Testing:** Installed directly onto staff Android phones via APK / Android Studio USB deployment.
* **Production Release:** Can be packaged as a signed Android App Bundle (`.aab`) for Google Play or internal company distribution, paired with authenticated-only Firestore security rules.

### 7.3 Optimization and Performance Monitoring
* **Smooth Scrolling:** Product and material lists only render items currently visible on screen, keeping scrolling smooth even with 120+ products.
* **Battery & Data Efficiency:** Live database listeners pause automatically when the app goes into the background.
* **Lightweight Graphics:** Built-in Compose canvas charts and vector icons keep the app fast and small in size without heavy external libraries.

---

## 8. Conclusion
The **StockSense – AMI Inventory Management System** design brings clarity, speed, and accuracy to Air Magic India's daily operations. By combining a clean white mobile interface, strict stock validation, role-based access, and live cloud synchronization, StockSense eliminates manual paperwork errors and gives management real-time visibility from raw materials to final dispatch.
