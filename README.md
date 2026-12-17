<div align="center">

# E-Inventory — Java Role-Based Authentication, Shopping & Admin System

[![Java CI](https://github.com/ghulamrasoolshirzai2003/e-inventory-java-system/actions/workflows/ci.yml/badge.svg)](https://github.com/ghulamrasoolshirzai2003/e-inventory-java-system/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-17%2B-2563EB?style=flat&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![GUI](https://img.shields.io/badge/GUI-Java%20Swing%20%2B%20Java2D-0EA5E9?style=flat)](#screenshots)
[![Dependencies](https://img.shields.io/badge/Dependencies-Zero%20External-16A34A?style=flat)](#quick-start)
[![License: MIT](https://img.shields.io/badge/License-MIT-7C3AED?style=flat)](LICENSE)

**A clean, layered Java desktop system featuring salted SHA-256 user authentication, role-based workspace redirection, a POS-style Customer Shopping Portal, and a full Administrator Inventory & Promotions Management Suite.**

[Quick Start](#quick-start) • [Features](#key-features) • [Architecture](#system-architecture) • [Demo Accounts](#demo-credentials) • [Screenshots](#sample-run-screenshots) • [Project Report](E-Inventory_Java_Project_Report.docx)

</div>

---

## Overview

**E-Inventory** is a self-contained Java Swing application built with pure standard JDK 17+ (zero third-party runtime dependencies) and strict separation of concerns across `model`, `repository`, `service`, `ui`, `ui.components`, and `util` packages.

Upon sign-in, the system verifies salted SHA-256 credentials in constant time and routes each user to their dedicated role-based workspace:
- **Normal Users (`Role.USER`)** → **Customer Shopping Portal** (catalog browsing, live search/sort, interactive shopping cart, promo code redemption, checkout, exportable receipts, and order history).
- **Administrators (`Role.ADMIN`)** → **Administrator Management Suite** (executive KPI dashboard with Java2D revenue charting, low-stock alerts, inventory restocking, product CRUD, promotional coupon campaigns, order fulfillment, and user/role administration).

---

## Key Features

### 1. Authentication & Security
- **Split-Card Login Screen** (`LoginPanel`) supporting login by username or email, show/hide password toggle, remembered username preference, inline validation errors, and one-click demo autofill.
- **Salted SHA-256 Password Hashing** (`PasswordUtil`) with unique 16-byte `SecureRandom` salts per account and constant-time comparison via `MessageDigest.isEqual`.
- **Self-Registration** (`RegisterDialog`) for new customers with regex validation for username, email, and password strength.
- **Account Status Enforcement:** Deactivated accounts are rejected with clear feedback, and admins cannot accidentally deactivate or demote their own active session.

### 2. Customer Shopping Portal (`Role.USER`)
- **Catalog Filtering, Search & Sort:** Category pills (`All`, `Beverages`, `Snacks`, `Electronics`, `Accessories`, `Essentials`), real-time search across name/SKU/description, and price/alphabetical sorting.
- **Live Stock Badges:** Visual `In Stock`, `Low Stock`, and `Out of Stock` indicators with automatic button disablement on sold-out products.
- **Interactive Shopping Cart:** Quantity steppers (`+` / `-`) enforcing live warehouse stock limits, item removal, clear cart, and real-time subtotal, discount, 8% sales tax, and grand total updates.
- **Promotions & Coupon Redemption:** Clickable active promo chips (`WELCOME10`, `TECH20`, `CAFE15`) and manual promo code entry validating date ranges, minimum order amounts, and category scopes.
- **Checkout & Receipts:** Payment method selection (`Credit Card`, `Debit Card`, `Digital Wallet`, `Cash on Pickup`), atomic inventory deduction, itemized receipt dialog with `.txt` export, and a **My Orders** history tab.

### 3. Administrator Management Suite (`Role.ADMIN`)
- **Dashboard Overview:** Five live KPI cards, a custom anti-aliased Java2D **Sales Revenue by Category** bar chart, actionable Low-Stock Alerts with quick restocking, and Quick Action shortcuts.
- **Inventory & Product Management:** Add new products, edit details/pricing, **Increase Inventory / Restock** (`+10`, `+25`, `+50`, `+100`, or custom quantity), remove discontinued items, and filter by keyword, category, and stock status.
- **Promotions & Coupons:** Create, edit, toggle active/inactive, and delete percentage (`%`) or flat-dollar (`$`) promotional campaigns.
- **Orders & User Administration:** Inspect all customer receipts, update order statuses (`Completed`, `Processing`, `Shipped`, `Refunded`), provision new accounts, toggle roles/active status, and reset user passwords.

### 4. Local Disk Persistence
- Automatic UTF-8 file persistence (`DataStore` in `data/*.db`) using Base64-safe field encoding to prevent delimiter corruption.
- Automatic curated demo dataset seeding on first launch, plus a one-click **Reset Demo Data** action in the Admin Console.

---

## System Architecture

![E-Inventory Layered Architecture](docs/architecture_diagram.png)

### Repository Structure

```text
e-inventory-java-system/
├── .github/workflows/ci.yml              # GitHub Actions CI (compile, JAR, 24 tests)
├── docs/architecture_diagram.png         # Layered architecture & role-routing diagram
├── dist/EInventorySystem.jar             # Pre-compiled single executable JAR (JDK 17+)
├── screenshots/                          # Sample run screenshots (Login, Customer, Admin)
├── src/com/einventory/
│   ├── Main.java                         # Application entry point
│   ├── model/                            # Domain entities & enums (User, Product, Promotion, Order...)
│   ├── repository/                       # File-backed DataStore & demo seeder
│   ├── service/                          # Auth, Product, Promotion, Cart & Order services
│   ├── ui/                               # AppFrame, Login, Customer Portal, Admin Console & modals
│   │   └── components/                   # RoundedPanel, ModernButton, BadgeLabel, IconFactory, Charts
│   └── util/                             # PasswordUtil, ValidationUtil, CurrencyUtil, Theme
├── test/com/einventory/
│   ├── SystemTest.java                   # 24-assertion end-to-end automated verification suite
│   └── ScreenshotGenerator.java          # Swing UI screenshot capture utility
├── E-Inventory_Java_Project_Report.docx  # Full 12-page formatted Word project report
├── build.bat                             # Compiles src/ and packages dist/EInventorySystem.jar
├── run.bat                               # Launches dist/EInventorySystem.jar
└── LICENSE                               # MIT License
```

---

## Demo Credentials

| Role | Username | Email | Password | Destination |
| --- | --- | --- | --- | --- |
| **Customer (Normal User)** | `john` | `john@einventory.com` | `user123` | Customer Shopping Portal |
| **Customer (Normal User)** | `sarah` | `sarah@einventory.com` | `user123` | Customer Shopping Portal |
| **Administrator** | `admin` | `admin@einventory.com` | `admin123` | Administrator Management Suite |
| **Deactivated Account (Test)** | `marcus` | `marcus@einventory.com` | `user123` | Login Blocked (Status Check) |

### Active Starter Promo Codes
- `WELCOME10` — **10% OFF** orders of `$15.00+` (All categories)
- `TECH20` — **$20.00 OFF** Electronics orders of `$75.00+`
- `CAFE15` — **15% OFF** Beverages (No minimum order)

---

## Quick Start

### Prerequisites
- **Java Development Kit (JDK) 17 or newer** (tested on JDK 17 & JDK 23).

### Run the Pre-Compiled Application
```bash
java -jar dist/EInventorySystem.jar
```
On Windows, you can also double-click `run.bat`.

### Build From Source
**Windows:**
```bat
build.bat
```
**macOS / Linux:**
```bash
mkdir -p build/classes dist
find src -name "*.java" > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt
jar cfe dist/EInventorySystem.jar com.einventory.Main -C build/classes .
```

### Run Automated Verification Tests
```bash
mkdir -p build/test-classes
javac --release 17 -encoding UTF-8 -cp build/classes -d build/test-classes test/com/einventory/SystemTest.java
java -cp build/classes:build/test-classes com.einventory.SystemTest
```
*(On Windows PowerShell/CMD, replace `:` with `;` in the `-cp` flag.)*

Expected output:
```text
ALL 24 ASSERTIONS PASSED SUCCESSFULLY!
```

---

## Sample Run Screenshots

### Login & User Authentication
![Login Screen](screenshots/01_login_screen.png)

### Customer Shopping Portal (Catalog, Cart & Applied Promo Code)
![Customer Shopping Portal](screenshots/02_customer_shopping_cart.png)

### Itemized Checkout Receipt
<p align="center">
  <img src="screenshots/03_customer_order_receipt.png" alt="Order Confirmation Receipt" width="420"/>
</p>

### Administrator Dashboard Overview (KPIs, Category Revenue Chart & Low-Stock Alerts)
![Admin Dashboard](screenshots/04_admin_dashboard.png)

### Administrator Inventory & Product Management
![Admin Inventory Management](screenshots/05_admin_inventory_management.png)

### Administrator Promotions & Coupon Campaigns
![Admin Promotions Management](screenshots/06_admin_promotions.png)

---

## Documentation & Report
A complete 12-page formatted Word report covering requirements traceability, architecture, security, screenshots, code highlights, and test verification is included directly in this repository: **[E-Inventory_Java_Project_Report.docx](E-Inventory_Java_Project_Report.docx)**.

## License
Distributed under the [MIT License](LICENSE).
