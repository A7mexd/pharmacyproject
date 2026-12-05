# Smart Pharmacy Management System — Project Context

Single source of truth for team development, integration, and code reviews.

---

## 1. Project Overview & Tech Stack

- **Application**: Smart Pharmacy Management System (3rd-year university desktop project, running locally on a single machine with XAMPP MySQL)
- **Build Tool**: Maven
- **UI Framework**: JavaFX 21 (`javafx-controls`, `javafx-fxml`)
- **Database Driver**: `mysql-connector-j` (Plain JDBC with `PreparedStatement`)
- **Architecture**: MVC + DAO pattern (no Spring, no Hibernate, no heavy frameworks)
- **Java Compatibility**:
  - `maven.compiler.release` is pinned to `21` so teammates on **JDK 21** and **JDK 25** can both compile and run cleanly.
  - JavaFX dependencies MUST NOT include OS-specific `<classifier>` tags; Maven resolves the current platform automatically.

---

## 2. Database Configuration & Schema

- **JDBC URL**: `jdbc:mysql://localhost:3306/pharmacy_db`
- **Default XAMPP Credentials**: user `root`, empty password `""`
- **Schema File**: `src/main/resources/com/pharmacy/sql/schema.sql` (owned by Role 1)

### Core Tables (6)

1. **`Users`**
   - `user_id` (PK, AUTO_INCREMENT)
   - `username` (NOT NULL, UNIQUE)
   - `password_hash` (NOT NULL)
   - `full_name`
   - `role` (`ADMIN` or `CASHIER`)

2. **`Medicines`**
   - `medicine_id` (PK, AUTO_INCREMENT)
   - `barcode`
   - `name` (NOT NULL)
   - `category`
   - `cost_price` (NOT NULL)
   - `sale_price` (NOT NULL)
   - `stock_quantity`
   - `reorder_level`
   - `expiry_date` (NOT NULL)

3. **`Suppliers`**
   - `supplier_id` (PK, AUTO_INCREMENT)
   - `name` (NOT NULL)
   - `phone`
   - `email`
   - `address`

4. **`Purchases`**
   - `purchase_id` (PK, AUTO_INCREMENT)
   - `supplier_id` (FK -> `Suppliers.supplier_id`)
   - `purchase_date`
   - `total_cost` (NOT NULL)

5. **`Sales`**
   - `sale_id` (PK, AUTO_INCREMENT)
   - `sale_timestamp`
   - `total_amount` (NOT NULL)
   - `discount`
   - `final_amount` (NOT NULL)
   - `user_id` (FK -> `Users.user_id`)

6. **`Sale_Items`**
   - `item_id` (PK, AUTO_INCREMENT)
   - `sale_id` (FK -> `Sales.sale_id`)
   - `medicine_id` (FK -> `Medicines.medicine_id`)
   - `quantity` (NOT NULL)
   - `unit_price` (NOT NULL)
   - `subtotal` (NOT NULL)

---

## 3. User Roles & Permissions

| Module / Feature | `ADMIN` | `CASHIER` (Pharmacist) |
| --- | --- | --- |
| POS & Billing (`pos.fxml`) | Full Access | Full Access |
| Medicines / Inventory (`inventory.fxml`) | Full Access (Add / Edit / Delete / Search) | Read-Only (Search & Stock Availability) |
| Suppliers & Purchases (`suppliers.fxml`) | Full Access | No Access (Hidden in Sidebar) |
| Reports (`reports.fxml`) | Full Access | No Access (Hidden in Sidebar) |
| Users Management (`users.fxml`) | Full Access | No Access (Hidden in Sidebar) |

> Check `SessionManager.isAdmin()` inside `InventoryController` to disable/hide add, edit, and delete controls for `CASHIER` users.

---

## 4. Security & Data Integrity Rules

1. **Prepared Statements Only**: Every SQL query MUST use `PreparedStatement` with bound parameters (`?`). Never concatenate user input into SQL strings.
2. **Password Hashing**: Passwords MUST be hashed with **SHA-256** (`util/PasswordUtil.java`) before storage and verification. Never store plaintext passwords.
3. **Atomic Sales Transactions**: Creating a `Sales` record, inserting all `Sale_Items`, and deducting `Medicines.stock_quantity` MUST execute inside a single JDBC transaction (`connection.setAutoCommit(false)`, `commit()`, and `rollback()` on failure).

---

## 5. Team Ownership & Module Boundaries

To avoid Git merge conflicts, only edit files inside your assigned role unless coordinating an integration change.

- **Role 1 — Database & Auth Backend**
  - `src/main/resources/com/pharmacy/sql/schema.sql`
  - `com.pharmacy.config.DBConnection`
  - `com.pharmacy.util.PasswordUtil`
  - `com.pharmacy.model.User`
  - `com.pharmacy.dao.UserDAO`
  - `users.fxml` + `com.pharmacy.controller.UsersController`
  - Integration note: Once `UserDAO` is ready, replace the temporary login check marked `// TODO: Replace with UserDAO after Role 1 finishes DB` in `LoginController.java`.

- **Role 2 — Inventory & Suppliers**
  - `com.pharmacy.model`: `Medicine`, `Supplier`, `Purchase`
  - `com.pharmacy.dao`: `MedicineDAO`, `SupplierDAO`, `PurchaseDAO`
  - `inventory.fxml` + `com.pharmacy.controller.InventoryController`
  - `suppliers.fxml` + `com.pharmacy.controller.SuppliersController`

- **Role 3 — POS & Billing**
  - `com.pharmacy.model`: `Sale`, `SaleItem`
  - `com.pharmacy.dao`: `SaleDAO` (transactional sale + items + stock deduction)
  - `pos.fxml` + `com.pharmacy.controller.PosController` (barcode/name search, cart, discount, checkout)

- **Role 4 — Setup, Shell, Integration & Reports**
  - `pom.xml`, `.gitignore`, `PROJECT_CONTEXT.md`
  - `com.pharmacy.Launcher`, `com.pharmacy.MainApp`
  - `com.pharmacy.config.SessionManager`
  - `css/style.css`
  - `login.fxml` + `com.pharmacy.controller.LoginController`
  - `main_layout.fxml` + `com.pharmacy.controller.MainLayoutController`
  - `reports.fxml` + `com.pharmacy.controller.ReportsController` + `com.pharmacy.dao.ReportDAO`

---

## 6. Folder & Package Structure

```text
SmartPharmacyManagement/
├── pom.xml
├── .gitignore
├── PROJECT_CONTEXT.md
└── src/
    └── main/
        ├── java/
        │   └── com/pharmacy/
        │       ├── Launcher.java              # Entry point (delegates to MainApp)
        │       ├── MainApp.java               # JavaFX Application & scene switching
        │       ├── config/
        │       │   └── SessionManager.java    # Logged-in user session state
        │       ├── model/                     # POJO models (Role 1, 2, 3)
        │       ├── dao/                       # JDBC DAO classes (Role 1, 2, 3, 4)
        │       ├── controller/
        │       │   ├── LoginController.java
        │       │   ├── MainLayoutController.java
        │       │   ├── PosController.java
        │       │   ├── InventoryController.java
        │       │   ├── SuppliersController.java
        │       │   ├── UsersController.java
        │       │   └── ReportsController.java
        │       └── util/                      # Helpers e.g. PasswordUtil (Role 1)
        └── resources/
            └── com/pharmacy/
                ├── fxml/
                │   ├── login.fxml
                │   ├── main_layout.fxml
                │   ├── pos.fxml
                │   ├── inventory.fxml
                │   ├── suppliers.fxml
                │   ├── users.fxml
                │   └── reports.fxml
                ├── css/
                │   └── style.css
                └── sql/
                    └── schema.sql             # Created by Role 1
```

---

## 7. CSS Class Naming Guide (`style.css`)

All screens inherit `/com/pharmacy/css/style.css` from the scene root. Use these shared classes instead of inline styles so the whole app maintains a consistent light medical theme.

| CSS Class | Intended Element | Visual Role |
| --- | --- | --- |
| `.sidebar` | `VBox` (left nav panel) | White vertical navigation panel with right border |
| `.nav-btn` | `Button` (sidebar items) | Full-width left-aligned navigation button with subtle hover |
| `.nav-btn-active` | `Button` (active nav item) | Highlights the currently selected module in medical teal |
| `.card` | `VBox` / `HBox` / `GridPane` | White rounded container with subtle border and soft shadow |
| `.btn-primary` | `Button` | Medical teal primary action button (Save, Checkout, Login) |
| `.btn-secondary` | `Button` | Neutral outlined action button (Cancel, Clear, Refresh) |
| `.btn-danger` | `Button` | Red destructive action button (Delete, Remove, Logout) |
| `.input-field` | `TextField` / `PasswordField` / `ComboBox` | Clean bordered input with medical teal focus state |
| `.table-view` | `TableView` | Styled modern data table with light header and subtle row hover |
| `.page-title` | `Label` | Main section heading (`22px`, bold) |
| `.page-subtitle` | `Label` | Secondary description text below a page title |
| `.error-label` | `Label` | Red validation or authentication error text |
| `.role-badge` | `Label` | Compact pill badge showing user role (`ADMIN` / `CASHIER`) |

---

## 8. Running & Testing Locally

### Build & Run via Maven
```bash
mvn clean compile
mvn javafx:run
```

### Run from an IDE (IntelliJ / Eclipse / VS Code)
Run `com.pharmacy.Launcher` directly (do not run `MainApp` directly from the IDE without VM module arguments, to avoid JavaFX runtime missing errors).

### Temporary Dev Accounts (Before Role 1 DB Integration)
- **Admin**: `admin` / `1234`
- **Cashier**: `cashier` / `1234`
