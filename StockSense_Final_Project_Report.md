# StockSense – AMI Inventory Management System 📦
## Final Project Report

**Project Name:** StockSense – AMI Inventory Management System  
**Submission Date:** 26 December 2026  
**Repository URL:** [https://github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager)  
**Project Status:** Completed & Deployed on Android Physical Device  

---

### Project Team & Role Division

| Member Name | GitHub Username | Functional Ownership & Key Contributions |
| :--- | :--- | :--- |
| **Priyanshi** *(Project Lead)* | [`@Priyanshi810`](https://github.com/Priyanshi810) | System architecture, Firebase Auth & Firestore security rules, App Links deep-link password reset, strong 8-char password policy, Admin Reports & Canvas charts, Air Magic India branding & app icon, unit tests, and documentation. |
| **Divya** | [`@Divya4f`](https://github.com/Divya4f) | Login & staff registration UI, Finished Goods catalog (Grid/List views, `< 50` low-stock filters, short `AF/AFR/CF/CFR` naming), 2-tab Orders module (multi-product cart, sequential order numbering, order dispatch, and Cancel & Restore stock). |
| **Priyanshi Patel** | [`@PriyanshiPatel3015`](https://github.com/PriyanshiPatel3015) | Raw Materials & bulk liquids tracking (segmented tabs, updated minimum thresholds, multi-item `ADD STOCK` sheets), Production module (`Make Products` via BOM & `Mix Liquid` two-tier formulations), BOM Configuration, and Audit Logs. |

---

## 1. Project Overview

### 1.1 Background
**Air Magic India (AMI)** manufactures and distributes fragrance products across **4 product lines** and **30 fragrance scents** (120 finished SKUs):
1. **Air Freshener (`AF` – 200ml)** (`AMI-Air-01` to `AMI-Air-30`)
2. **Air Freshener Refill (`AFR` – 200ml)** (`AMI-Air-Ref-01` to `AMI-Air-Ref-30`)
3. **Car Perfume (`CF` – 35ml)** (`AMI-Car-01` to `AMI-Car-30`)
4. **Car Perfume Refill (`CFR` – 35ml)** (`AMI-Car-Ref-01` to `AMI-Car-Ref-30`)

Before StockSense, inventory across mixing, packing, and dispatch was tracked on paper registers and static spreadsheets, leading to missing bottle/cap counts, unrecorded chemical usage, and order dispatch errors.

### 1.2 The Solution: StockSense
**StockSense** is a native Android Manufacturing Resource Planning (MRP) and real-time inventory management application built in **Kotlin** and **Jetpack Compose**, backed by **Google Firebase** (Authentication, Cloud Firestore, and Firebase Hosting). Designed with a clean pure-white, ink-black, and emerald-green interface branded with the **Air Magic India** logo, StockSense lets `ADMIN`, `PRODUCTION`, and `INVENTORY` staff manage raw materials, mix bulk liquids, pack finished goods with automatic Bill of Materials (BOM) deductions, dispatch or cancel customer orders, and view live analytics on Android smartphones simultaneously.

---

## 2. Project Objectives

1. **Automated Bill of Materials (BOM) Deduction:** Making finished products (`Make Products`) automatically verifies and deducts Ready-Made Liquid, bottles, caps, boxes, and shrinkage rolls in a single atomic transaction.
2. **Two-Tier Chemical Mixing Precision:** Enforce standardized mixing formulas (`AF/AFR`: 6% Fragrance Oil, 62.67% Sarvonol, 31.33% Heavy Water; `CF/CFR`: 15% Fragrance Oil, 42.50% Sarvonol, 42.50% Heavy Water).
3. **Strict Stock Integrity:** Eliminate negative-stock bypasses so no user can mix liquid, pack products, or dispatch orders without sufficient inventory.
4. **Multi-Item Fast Workflows:** Allow bulk stock updates across multiple finished products (`AF`, `AFR`, `CF`, `CFR`) and raw materials in a single screen.
5. **Reversible Order Dispatch:** Support sequential order numbering (`Order 1`, `Order 2`, ...) and safe order cancellation that restores dispatched units back to Finished Goods.
6. **Role-Based Access & Security:** Separate `ADMIN`, `PRODUCTION`, and `INVENTORY` views, enforce strong 8-character passwords, and secure Firestore for authenticated staff only.
7. **Management Analytics:** Provide interactive charts in the Admin `Reports` tab for top-selling products, category share, 7-day sales vs. production, inventory health, and material usage.

---

## 3. Technology Stack

```
+-------------------------------------------------------------------------+
|                              StockSense                                 |
+------------------------------------+------------------------------------+
| Frontend & Presentation            | Backend & Cloud Infrastructure     |
| - Android SDK (API 26 – 37)        | - Google Firebase Cloud Firestore  |
| - Kotlin 2.2.10                    | - Firebase Authentication (Email)  |
| - Jetpack Compose & Material 3     | - Firebase Hosting (App Links)     |
| - MVVM (ViewModel & StateFlow)     | - JUnit 4 Unit Testing             |
| - Compose Canvas Charts            | - Gradle (Kotlin DSL) & Git/GitHub |
+------------------------------------+------------------------------------+
```

---

## 4. System Architecture

StockSense follows the **MVVM (Model–View–ViewModel)** architecture separating UI rendering, state management, and Firebase cloud persistence.

### 4.1 High-Level Architecture Diagram

```mermaid
graph TD
    subgraph UI_Layer ["Jetpack Compose UI Layer (Pure White & Material 3)"]
        A[LoginScreen + Forgot Password]
        B[AdminDashboardScreen]
        C[FinishedGoodsScreen]
        D[ProductionScreen]
        E[InventoryScreen]
        F[OrdersScreen]
        G[ReportsScreen]
        H[BomConfigScreen & StockLogsScreen]
    end

    subgraph ViewModel_Layer ["ViewModel & State Layer"]
        AVM[AuthViewModel]
        IVM[InventoryViewModel]
    end

    subgraph Data_Layer ["Repository & Domain Logic"]
        Repo[InventoryRepository]
        Rules["Atomic Transactions, BOM & Mixing Engine"]
    end

    subgraph Cloud_Layer ["Google Firebase"]
        Auth[Firebase Authentication]
        Hosting["Firebase Hosting (App Links)"]
        Firestore[(Cloud Firestore)]
    end

    UI_Layer -->|User Actions| AVM & IVM
    AVM & IVM -->|StateFlow| UI_Layer
    AVM & IVM -->|Suspend Calls| Repo
    Repo --> Rules
    Rules -->|Read-Before-Write Transactions| Firestore
    AVM --> Auth
    Hosting -.->|Deep Link Reset| A
```

---

## 5. Modules and Features (Completed)

```mermaid
flowchart LR
    M1[1. Auth & Password Reset] --> M2[2. Products Catalog]
    M1 --> M3[3. Mix Liquid]
    M3 --> M4[4. Make Products]
    M4 --> M2
    M2 --> M5[5. Orders & Cancel]
    M1 --> M6[6. Materials & Bulk In]
    M1 --> M7[7. Reports & Audit Logs]
```

### Module 1: Authentication, Branding & Password Recovery
* **Air Magic India Branding:** Custom adaptive app launcher icon and brand logo displayed on Login and before `StockSense` in the TopBar.
* **Strong Password Policy:** Registration and password reset enforce **minimum 8 characters**, at least **1 letter**, **1 number**, **1 special character**, and matching **Confirm Password** (existing staff accounts continue signing in normally).
* **Role-Based Access Control (`RBAC`):** Equal-width role buttons (`ADMIN`, `PRODUCTION`, `INVENTORY`) with clean error clearing when switching between Sign In and Register Staff.
* **In-App Forgot Password (App Links):** Sends a reset email and opens the **Create New Password + Confirm Password** screen directly inside StockSense via verified `assetlinks.json`.

### Module 2: Products (`FinishedGoodsScreen`)
* **120 SKUs in Short Format:** Displays concise names like `Amber Bakhoor(AF)`, `Amber Bakhoor(AFR)`, `Amber Bakhoor(CF)`, `Amber Bakhoor(CFR)`.
* **Grid / List View & Filters:** Switch between 2-column Grid and List views, filter by `All`, `AF`, `AFR`, `CF`, `CFR`, or tap `FILTER: ALL` / `LOW ONLY` to view products below **`50` units** (`50+` = Ready, `1–49` = Low Stock, `0` = Out of Stock).
* **Multi-Product `ADD STOCK` Sheet:** Enter different quantities for multiple fragrances across `AF`, `AFR`, `CF`, and `CFR` and save them all together.

### Module 3: Produce — `Make Products` & `Mix Liquid` (`ProductionScreen`)
* **Mix Liquid:** Two-tier chemical formulation calculator with `1L`, `5L`, `10L`, `20L` presets:
  * **AF/AFR:** `6.00%` Fragrance Oil + `62.67%` Sarvonol + `31.33%` Heavy Water
  * **CF/CFR:** `15.00%` Fragrance Oil + `42.50%` Sarvonol + `42.50%` Heavy Water
* **Make Products:** BOM-based batch packing with `10 u`, `25 u`, `50 u`, `100 u` presets. Checks all components first and blocks production if any material is insufficient.

### Module 4: Orders (`OrdersScreen`)
* **2-Tab Split (`Create Order` | `Recent Orders`):**
  * **Create Order:** Editable sequential `Order #` (`Order 1`, `Order 2`, ...), multi-product cart with fragrance search and `- / Qty / +` controls, and atomic stock deduction on dispatch.
  * **Recent Orders:** Searchable history with `DISPATCHED` (green) and `CANCELLED` (red) pills. Tapping any dispatched order opens the receipt sheet with **`CANCEL ORDER`**, which restores all units back to Finished Goods and logs the reversal.

### Module 5: Raw Materials (`InventoryScreen`)
* **Segmented Tabs (`All` | `Liquids` | `Packaging` | `Low`):** Organizes 25 common materials, 30 fragrance oils, and 60 ready-made bulk liquids.
* **Updated Low-Stock Thresholds:** Liquids `2,000 ml`; Fragrance Oils `1,000 ml`; Sarvonol & Heavy Water `3,000 ml`; Bottles, Caps, Envelopes, Holding Trays, Hanging Tags `200 pcs`; Brown & Courier Boxes `100 pcs`; String `400 pcs`; Shrinkage Rolls `150 pcs`; Tape Roll & A4 Paper `30`; Printer Roll `10 pcs`.
* **Multi-Material `ADD STOCK` & `NEW MATERIAL`:** Bulk stock entry across materials plus custom material creation.

### Module 6: Admin Reports (`ReportsScreen` — Admin Only)
Dedicated **Reports** tab featuring **5 interactive Compose Canvas charts** (automatically excluding cancelled orders):
1. **Top Selling Products** (Horizontal Bar Chart)
2. **Sales by Category** (`AF` vs `AFR` vs `CF` vs `CFR` Donut Chart)
3. **7-Day Sales vs Production** (Grouped Bar Chart)
4. **Inventory Health** (Stacked Ready / Low / Out Bars)
5. **Fastest Used Materials** (Material Consumption Bar Chart)

### Module 7: Admin Overview, BOM Config & Audit Logs
* **Overview (`AdminDashboardScreen`):** Live KPI strip, 6 quick-navigation boxes, AMI Master Catalog Sync, and Critical Reorder Alerts.
* **BOM Config & Audit Logs:** Edit product BOM recipes and inspect chronological logs of every receipt, mix, production batch, dispatch, and order cancellation.

---

## 6. Data Design and Workflow

### 6.1 Database Schema (Cloud Firestore)
Secured with permanent authenticated rules (`allow read, write: if request.auth != null;`):

```mermaid
erDiagram
    RAW_MATERIALS ||--o{ BOM_ITEMS : "consumed by"
    FINISHED_PRODUCTS ||--|| BILL_OF_MATERIALS : "has recipe"
    BILL_OF_MATERIALS ||--|{ BOM_ITEMS : "contains"
    FINISHED_PRODUCTS ||--o{ ORDER_ITEMS : "fulfilled in"
    SALES_ORDERS ||--|{ ORDER_ITEMS : "comprises"
    USER_PROFILE ||--o{ STOCK_LOGS : "performs"
```

### 6.2 Key Operational Workflow: Order Dispatch vs. Cancel & Restore

```mermaid
sequenceDiagram
    autonumber
    actor Staff as Inventory / Admin Staff
    participant UI as OrdersScreen
    participant Repo as InventoryRepository
    participant FS as Cloud Firestore

    Staff->>UI: Selects products & taps DISPATCH
    UI->>Repo: fulfillSalesOrder(orderNumber, items)
    Repo->>FS: Read all product stocks first
    alt Stock Sufficient
        Repo->>FS: Deduct Finished Goods + Save Order (DISPATCHED) + Log
        FS-->>UI: Real-time sync across all phones
    else Insufficient Stock
        Repo-->>UI: Blocked with Insufficient Stock message
    end

    opt Order Cancelled Later
        Staff->>UI: Opens Order -> Taps CANCEL ORDER
        UI->>Repo: cancelSalesOrder(orderId)
        Repo->>FS: Read order & product stocks -> Restore units + Mark CANCELLED + Log
    end
```

---

## 7. Development Progress Visible on GitHub

**Repository:** [https://github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager) (Branch: `main`)

### 7.1 Key Commit History Log

| Commit Hash | Date | Contributor | Summary of Work |
| :---: | :---: | :--- | :--- |
| `fbb524c` | 2026-12-26 | **Priyanshi** (`@Priyanshi810`) | `docs: Simplify Mobile Application Development Design Document` |
| `3c7eac9` | 2026-12-26 | **Priyanshi** (`@Priyanshi810`) | `docs: Add Mobile Application Development Design Document` |
| `2e3573a` | 2026-12-25 | **Priyanshi** (`@Priyanshi810`) | `test: Add StockSense unit tests for naming, thresholds, and liquid math` |
| `1348d0d` | 2026-12-25 | **Priyanshi** (`@Priyanshi810`) | `feat(auth): Enforce 8-char password with letter, number, and special char` |
| `b0ca0c3` | 2026-12-25 | **Priyanshi** (`@Priyanshi810`) | `feat(branding): Set Air Magic India logo as app icon and TopBar brand logo` |
| `85e6527` | 2026-12-25 | **Priyanshi** (`@Priyanshi810`) | `feat: Add cancel & restore order, and StockSense app icon` |
| `d0b1a91` | 2026-12-25 | **Priyanshi** (`@Priyanshi810`) | `feat(reports): Add Admin Reports tab with interactive charts and analytics` |
| `ec58f0d` | 2026-12-19 | **Priyanshi** (`@Priyanshi810`) | `fix(ui): Fix <50 low stock check, spaced equal role buttons, and clear auth error` |
| `1e34c14` | 2026-12-19 | **Priyanshi** (`@Priyanshi810`) | `chore(stock): Update low-stock thresholds and remove Admin Override bypasses` |
| `ab81a7d` | 2026-12-19 | **Priyanshi** (`@Priyanshi810`) | `feat(orders,ui): Redesign 2-tab Orders with sequential IDs, fix dispatch transaction` |
| `8775852` | 2026-12-19 | **Priyanshi** (`@Priyanshi810`) | `feat: Add Forgot Password deep link, short product names, and multi-item Add Stock` |
| `f317b0f` | 2026-12-16 | **Priyanshi** (`@Priyanshi810`) | `feat(ui): Apply crisp white cards, action boxes, and black action bars` |
| `b481420` | 2026-11-26 | **Priyanshi Patel** (`@PriyanshiPatel3015`) | `Update README.md` |
| `e975259` | 2026-11-26 | **Priyanshi** (`@Priyanshi810`) | `feat(dashboard): Integrate role scaffold, audit logs, and AMI master catalog sync` |
| `d475223` | 2026-11-25 | **Priyanshi Patel** (`@PriyanshiPatel3015`) | `feat(inventory): Add BOM recipe manager and raw materials stock tracking` |
| `58a6f21` | 2026-11-25 | **Priyanshi Patel** (`@PriyanshiPatel3015`) | `feat(manufacturing): Add production assembly and dual-tier liquid mixing interface` |
| `f38df99` | 2026-11-24 | **Divya** (`@Divya4f`) | `feat(orders): Implement customer order dispatch and direct finished goods deduction` |
| `33349fc` | 2026-11-24 | **Divya** (`@Divya4f`) | `feat(ui): Implement staff role-based authentication and Finished Goods catalog screen` |
| `148a373` | 2026-11-23 | **Priyanshi** (`@Priyanshi810`) | `feat(core): Define schema models and Firebase Firestore repository with BOM logic` |
| `bfef38b` | 2026-11-23 | **Priyanshi** (`@Priyanshi810`) | `chore: Initial Android project setup with Jetpack Compose & Firebase` |

### 7.2 Module & Team Responsibility Split
* **Priyanshi (`@Priyanshi810`):** Core architecture, Firestore schemas & security rules, Forgot Password App Links & 8-char password rules, Admin Reports (5 Canvas charts), Air Magic India branding, unit tests, and project documentation.
* **Divya (`@Divya4f`):** Login & registration UI, Finished Goods catalog (Grid/List, `< 50` thresholds, short `AF/AFR/CF/CFR` naming, multi-product `ADD STOCK`), and 2-tab Orders module (sequential order IDs, multi-item dispatch, Cancel & Restore).
* **Priyanshi Patel (`@PriyanshiPatel3015`):** Raw Materials & bulk liquids module (segmented tabs, updated minimum thresholds, multi-item `ADD STOCK`), Production module (`Make Products` & `Mix Liquid`), BOM recipe configuration, and Audit Logs.

---

## 8. Testing Plan & Results

1. **Automated Unit Testing (`StockSenseUnitTest.kt`):**
   * Verified `shortTag` and `shortDisplayName` across all 4 product lines (`AF`, `AFR`, `CF`, `CFR`).
   * Verified `< 50` Finished Goods low-stock rule (`50` = Ready, `49` = Low, `0` = Out) and `<= minStockThreshold` Raw Material rule.
   * Verified two-tier liquid formulation percentages (`6% / 62.67% / 31.33%` and `15% / 42.5% / 42.5%`).
   * Command `gradlew.bat testDebugUnitTest assembleDebug` passed cleanly (`BUILD SUCCESSFUL`).
2. **Firestore Transaction Audit:**
   * Verified all 6 database transactions strictly execute all reads before writes, preventing multi-item transaction failures.
3. **Physical Android Device Testing:**
   * Installed and verified via USB Debugging (`adb install -r`) on physical Android device (`V2207`): Login/Register, Forgot Password App Link, Products/Materials bulk `ADD STOCK`, sequential Orders + Cancel & Restore, `Make Products` / `Mix Liquid`, and Admin Reports.

---

## 9. Future Enhancements (Post-Submission Extensions)

The core StockSense application is complete for final submission. Optional future extensions for commercial scaling include:
1. **Barcode / QR Code Scanning:** CameraX + ML Kit scanning for incoming supplier boxes and outgoing dispatch cartons.
2. **Excel / PDF Export:** One-tap export of inventory balances, audit logs, and sales reports for accounting.
3. **Supplier Purchase Orders (PO):** Dedicated vendor management and PO tracking.
4. **Remote Push Notifications (FCM):** Cloud Functions to send background alerts even when the app is closed.

---

## 10. Advantages and Limitations

### 10.1 Advantages
* **Zero Stock Discrepancies:** Atomic transactions and strict stock checks prevent double-selling and negative stock.
* **Multi-User Real-Time Sync:** Multiple staff phones stay synchronized within a second.
* **Error Recovery:** Wrongly dispatched orders can be cancelled in one tap to restore inventory cleanly.
* **Management Visibility:** Built-in visual charts show top sellers, category share, and 7-day trends without external spreadsheets.

### 10.2 Limitations
* **Internet Connectivity:** Creating orders, mixing liquids, and syncing stock require an active Wi-Fi or mobile data connection.
* **Manual Quantity Entry:** Stock-in and dispatch quantities are entered via touch controls rather than barcode scanning.

---

## 11. Future Scope
* **Multi-Warehouse Support:** Tracking stock transfers across multiple factory units and distribution depots.
* **Accounting & GST Integration:** Exporting invoices directly to Tally or ERP systems.
* **Bluetooth Weighing Scale Integration:** Automatically capturing liquid weights during chemical mixing.

---

## 12. Conclusion

The **StockSense – AMI Inventory Management System** delivers a complete, tested, and production-ready mobile solution for **Air Magic India**. From raw chemical mixing and BOM-based packing to multi-item stock entry, reversible order dispatch, role-based security, and interactive management charts, all project objectives have been successfully implemented, verified on physical Android hardware, and synchronized on GitHub.

---
*Report prepared by: Priyanshi, Divya, and Priyanshi Patel.*  
*Repository: [https://github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager)*
