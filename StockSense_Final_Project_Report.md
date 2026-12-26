# StockSense – AMI Inventory Management System 📦
## Final Project Report

**Project Name:** StockSense – AMI Inventory Management System  
**Submission Date:** 26 December 2026  
**Repository URL:** [https://github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager)  
**Project Status:** Completed & Tested on Android Smartphone  

---

### Project Team & Role Division

| Member Name | GitHub Username | Work & Responsibilities |
| :--- | :--- | :--- |
| **Priyanshi** *(Project Lead)* | [`@Priyanshi810`](https://github.com/Priyanshi810) | Overall app structure, Firebase login & database security, Forgot Password email link flow, 8-character password rules, Admin Reports (5 visual graphs), Air Magic India logo & app icon, unit testing, and project reports. |
| **Divya** | [`@Divya4f`](https://github.com/Divya4f) | Login & staff registration screens, Products catalog (Grid & List view, short `AF/AFR/CF/CFR` names, low-stock filter below `50` units, bulk `ADD STOCK`), and the 2-tab Orders screen (sequential order numbers, order dispatch, and Cancel & Restore stock). |
| **Priyanshi Patel** | [`@PriyanshiPatel3015`](https://github.com/PriyanshiPatel3015) | Raw Materials & liquid stock tracking (category tabs, updated minimum stock limits, bulk `ADD STOCK`), Production screen (`Make Products` & `Mix Liquid`), Product Recipes (BOM Configuration), and Audit Logs. |

---

## 1. Project Overview

### 1.1 Background
**Air Magic India (AMI)** manufactures and sells fragrance products across **4 product lines** and **30 fragrances** (120 finished products in total):
1. **Air Freshener (`AF` – 200ml)** — 30 fragrances
2. **Air Freshener Refill (`AFR` – 200ml)** — 30 fragrances
3. **Car Perfume (`CF` – 35ml)** — 30 fragrances
4. **Car Perfume Refill (`CFR` – 35ml)** — 30 fragrances

Earlier, AMI tracked raw chemicals, bottles, caps, boxes, and finished products in paper registers and spreadsheets. This caused frequent mistakes: stock counts didn't match, packing didn't reduce bottle/cap counts, and customer orders weren't deducted accurately.

### 1.2 The Solution: StockSense
**StockSense** is an Android mobile app built for **Air Magic India** to manage raw materials, liquid mixing, product packing, customer orders, and business reports in one place. With a clean pure-white interface featuring the **Air Magic India** logo, multiple staff members can use the app on their own Android phones at the same time and see every stock update live.

---

## 2. Project Objectives

1. **Automatic Material Deduction (`Make Products`):** Packing finished products automatically subtracts the required ready-made liquid, bottles, caps, boxes, and shrinkage rolls.
2. **Exact Liquid Mixing (`Mix Liquid`):** Automatically calculates exact chemical amounts for Air Fresheners (`6%` Oil, `62.67%` Sarvonol, `31.33%` Heavy Water) and Car Perfumes (`15%` Oil, `42.50%` Sarvonol, `42.50%` Heavy Water).
3. **No Negative Stock Mistakes:** Blocks any order or production batch if required stock is missing (no bypasses allowed).
4. **Fast Bulk Updates:** Lets staff enter different quantities for multiple products or materials on one screen and save everything together.
5. **Easy Order Management & Cancellation:** Generates sequential order numbers (`Order 1`, `Order 2`, ...) and lets staff cancel a wrong order to automatically add the stock back.
6. **Role-Based Security:** Separates access for **Admin**, **Production**, and **Inventory** staff, enforces strong 8-character passwords, and protects the database so only signed-in staff can access it.
7. **Visual Management Reports:** Shows Admin clear graphs of top-selling products, category sales, 7-day sales vs. production, stock health, and fastest-used materials.

---

## 3. Technology Stack

```
+-------------------------------------------------------------------------+
|                              StockSense                                 |
+------------------------------------+------------------------------------+
| Mobile App (Android)               | Cloud Backend & Tools              |
| - Android Smartphones (8.0+)       | - Google Firebase Cloud Database   |
| - Kotlin & Jetpack Compose         | - Firebase Email & Password Login  |
| - Material 3 Pure-White UI         | - Firebase Hosting (Reset Links)   |
| - Built-in Visual Charts           | - Android Studio & GitHub          |
+------------------------------------+------------------------------------+
```

---

## 4. System Architecture

StockSense is organized into three simple layers so the app stays fast, clean, and easy to maintain:

```mermaid
graph LR
    Screens["App Screens<br/>(Login, Products, Orders, Produce, Materials, Reports, Overview)"] --> Logic["App Logic<br/>(Stock checks, recipes, calculations)"]
    Logic --> Cloud["Google Firebase<br/>(Staff Login & Live Cloud Database)"]
```

* **App Screens:** What the staff sees and taps on their phone.
* **App Logic:** Checks if stock is available, calculates liquid formulas, and prevents errors.
* **Google Firebase:** Safely stores all products, materials, orders, user roles, and activity logs in the cloud and updates all connected phones in real time.

---

## 5. Modules and Features (Completed)

```mermaid
flowchart LR
    M1[1. Login & Roles] --> M2[2. Products]
    M1 --> M3[3. Mix Liquid]
    M3 --> M4[4. Make Products]
    M4 --> M2
    M2 --> M5[5. Orders & Cancel]
    M1 --> M6[6. Materials]
    M1 --> M7[7. Reports & Logs]
```

### Module 1: Login, Branding & Password Recovery
* **Air Magic India Branding:** Official logo appears as the app icon on the phone and right before **`StockSense`** in the top bar after logging in.
* **Strong Password Rules:** New staff accounts and password resets require at least **8 characters** with **letters, numbers, and 1 special character**, plus **Confirm Password** (existing staff can still sign in with their current passwords).
* **3 Staff Roles:** Equal-sized role buttons (`ADMIN`, `PRODUCTION`, `INVENTORY`) give each user only the tabs meant for their job.
* **Forgot Password:** Sends a reset link to the staff member's email and opens the **Create New Password + Confirm Password** screen directly inside the app.

### Module 2: Products (`Products` Tab)
* **120 Products in Short Names:** Shows clean names like `Amber Bakhoor(AF)`, `Amber Bakhoor(AFR)`, `Amber Bakhoor(CF)`, `Amber Bakhoor(CFR)`.
* **Grid & List View:** Switch between 2-column Grid and List views, filter by `AF`, `AFR`, `CF`, `CFR`, or tap `FILTER: ALL` / `LOW ONLY` to view products below **`50` units** (`50+` = Ready, `1–49` = Low Stock, `0` = Out of Stock).
* **Multi-Product `ADD STOCK`:** Tap **ADD STOCK** to type quantities for multiple fragrances across `AF`, `AFR`, `CF`, and `CFR` and save them all in one tap (does not deduct raw materials).

### Module 3: Factory Production (`Produce` Tab)
* **Mix Liquid:** Mixes Fragrance Oil + Sarvonol + Heavy Water into bulk Ready-Made Liquid (`1L`, `5L`, `10L`, `20L`, or custom `ml`).
* **Make Products:** Packs finished goods (`10 u`, `25 u`, `50 u`, `100 u`, or custom units) using each product's recipe, automatically deducting liquid and packaging. Blocks production if any material is missing.

### Module 4: Customer Orders (`Orders` Tab)
* **Create Order Tab:** Sequential editable Order # (`Order 1`, `Order 2`, ...), fragrance search, and `- / Qty / +` buttons for adding multiple products in one order.
* **Recent Orders Tab:** Searchable order list with green `DISPATCHED` and red `CANCELLED` badges. Tapping a dispatched order lets staff tap **`CANCEL ORDER`** to mark it cancelled and add all units back to Finished Goods.

### Module 5: Raw Materials (`Materials` Tab)
* **Organized Tabs:** `All`, `Liquids`, `Packaging`, and `Low` (shows only low-stock materials).
* **Minimum Stock Limits:** Liquids `2,000 ml`; Fragrance Oils `1,000 ml`; Sarvonol & Heavy Water `3,000 ml`; Bottles, Caps, Envelopes, Holding Trays, Hanging Tags `200 pcs`; Brown & Courier Boxes `100 pcs`; String `400 pcs`; Shrinkage Rolls `150 pcs`; Tape Roll & A4 Paper `30`; Printer Roll `10 pcs`.
* **Multi-Material `ADD STOCK` & `NEW MATERIAL`:** Update quantities for multiple materials at once or add brand-new materials.

### Module 6: Admin Reports (`Reports` Tab — Admin Only)
Shows **5 live visual graphs** (cancelled orders are automatically excluded):
1. **Top Selling Products** (Most-sold products bar chart)
2. **Sales by Category** (`AF`, `AFR`, `CF`, `CFR` donut chart)
3. **7-Day Sales vs Production** (Daily sold vs. made comparison)
4. **Inventory Health** (Ready vs. Low vs. Out of stock summary)
5. **Fastest Used Materials** (Most-consumed raw materials & packaging)

### Module 7: Admin Overview, Recipes & Audit Logs (`Overview` Tab)
* Live counts of Products, Materials, and Low Stock alerts, quick-access boxes, **Master Catalog Sync**, **BOM Config** (edit recipes), and **Audit Logs** (full history of who changed stock and when).

---

## 6. Data Design and Workflow

### 6.1 How Data is Connected
All information is stored securely in Google Firebase (accessible only to signed-in staff):
* **Staff Profiles:** Name, email, and role (`ADMIN`, `PRODUCTION`, `INVENTORY`).
* **Raw Materials & Liquids:** 115 items with current stock and minimum alert limits.
* **Finished Products:** 120 items (`AF`, `AFR`, `CF`, `CFR`) with current stock.
* **Product Recipes (BOMs):** Exact list of liquid and packaging needed per unit.
* **Sales Orders:** Order number, customer name, items, quantities, and status (`DISPATCHED` / `CANCELLED`).
* **Audit Logs:** Chronological record of every stock change.

### 6.2 Order Dispatch & Cancellation Flow

```mermaid
sequenceDiagram
    autonumber
    actor Staff as Inventory / Admin Staff
    participant App as StockSense App
    participant Cloud as Firebase Database

    Staff->>App: Picks products & taps DISPATCH
    App->>Cloud: Checks if enough finished stock is available
    alt Enough Stock
        Cloud-->>App: Deducts stock, saves order (DISPATCHED), updates all phones
    else Not Enough Stock
        Cloud-->>App: Stops order & shows "Insufficient stock"
    end

    opt Wrong Order Dispatched
        Staff->>App: Opens Order -> Taps CANCEL ORDER
        App->>Cloud: Adds units back to Finished Goods & marks CANCELLED
    end
```

---

## 7. Development Progress Visible on GitHub

**Repository:** [https://github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager) (Branch: `main`)

### 7.1 Commit History Log

| Commit Hash | Date | Contributor | Summary of Work |
| :---: | :---: | :--- | :--- |
| `acc8183` | 2026-12-26 | **Priyanshi** (`@Priyanshi810`) | `docs: Add Final Project Report for StockSense` |
| `fbb524c` | 2026-12-26 | **Priyanshi** (`@Priyanshi810`) | `docs: Simplify Mobile Application Development Design Document` |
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

### 7.2 Team Workload Division
* **Priyanshi (`@Priyanshi810`):** App architecture, Firebase login & database security, Forgot Password link flow, 8-character password validation, Admin Reports (5 graphs), Air Magic India logo & app icon, unit tests, and reports.
* **Divya (`@Divya4f`):** Login/Register UI, Products catalog (Grid/List, `< 50` low-stock filter, short `AF/AFR/CF/CFR` names, bulk `ADD STOCK`), and 2-tab Orders screen (sequential order numbers, dispatch, Cancel & Restore).
* **Priyanshi Patel (`@PriyanshiPatel3015`):** Raw Materials & bulk liquids (category tabs, updated minimum thresholds, bulk `ADD STOCK`), Production (`Make Products` & `Mix Liquid`), BOM recipe editor, and Audit Logs.

---

## 8. Testing Plan & Results

1. **Automated Tests:** Ran automated unit tests checking short product names (`Amber Bakhoor(AF)`), finished product and raw material low-stock rules, and liquid mixing math—all passed.
2. **Database Safety Checks:** Verified that multi-item orders, cancellations, liquid mixing, and product making all check stock before updating, preventing partial updates.
3. **Real Phone Testing:** Installed and tested directly on an Android smartphone (`V2207`) via USB: verified Sign In, Register, Forgot Password, bulk `ADD STOCK`, sequential Orders + Cancel & Restore, `Make Products` / `Mix Liquid`, and all 5 Admin Reports.

---

## 9. Future Enhancements

The core StockSense app is complete for final submission. Optional future additions include:
1. **Barcode / QR Scanner:** Scan boxes and bottles with the phone camera instead of searching manually.
2. **Excel / PDF Export:** Download and share stock sheets and sales reports via WhatsApp or Email.
3. **Supplier Purchase Orders:** Track vendor orders and delivery dates inside the app.
4. **Remote Push Alerts:** Send background notifications to managers even when the app is closed.

---

## 10. Advantages and Limitations

### 10.1 Advantages
* **Accurate Stock Counts:** Automatic deductions and strict checks prevent double-selling and negative stock.
* **Live Multi-User Sync:** Multiple staff members can work on their phones at the same time with instant updates.
* **Easy Error Recovery:** Wrong orders can be cancelled in one tap to restore finished stock.
* **Clear Business Insights:** Built-in graphs help Admin spot top-selling fragrances and low-stock items immediately.

### 10.2 Limitations
* **Requires Internet:** Wi-Fi or mobile data is needed to save orders, production batches, and stock updates.
* **Manual Quantity Entry:** Quantities are entered on screen rather than scanned via barcode.

---

## 11. Future Scope
* **Multiple Warehouses:** Manage stock transfers across multiple factory units and branch stores.
* **Accounting Integration:** Connect dispatched orders directly with GST billing software like Tally.
* **Smart Weighing Scales:** Connect Bluetooth scales so liquid weights are recorded automatically.

---

## 12. Conclusion

**StockSense – AMI Inventory Management System** solves Air Magic India's daily inventory and manufacturing challenges in one clean, reliable Android app. From chemical mixing and automatic recipe deductions to bulk stock updates, sequential order dispatch, order cancellation, role-based security, and visual reports, every goal of the project has been completed, tested on a physical phone, and saved on GitHub.

---
*Report prepared by: Priyanshi, Divya, and Priyanshi Patel.*  
*Repository: [https://github.com/Priyanshi810/ami-inventory-manager](https://github.com/Priyanshi810/ami-inventory-manager)*
