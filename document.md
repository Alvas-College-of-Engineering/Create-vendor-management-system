# Vendor Management System — Technical Documentation

## 1. Project overview

This is a Java web application (JSP + Servlet + JDBC) for managing:

- Vendors
- Supplies from vendors
- Financial transactions with vendors

Core capabilities:

- Create and update vendor records
- Record supply entries per vendor
- Record transaction entries per vendor
- Show vendor-wise history and summary totals on a dashboard

---

## 2. Tech stack

- Java 17
- Jakarta Servlet 6 + JSP
- Maven WAR packaging
- MySQL 8.4
- Tomcat 10.1 (runtime/deployment target)

---

## 3. Package structure and classes

## `com.vms.model`

### `Vendor`
- Fields: `id`, `name`, `contactPerson`, `email`, `phone`, `address`
- Constructors:
  - default constructor
  - full constructor with `id`
  - constructor without `id` for create flows
- Methods: standard getters/setters

### `Supply`
- Fields: `id`, `vendorId`, `itemName`, `quantity`, `unitPrice`, `supplyDate`
- Constructors:
  - default constructor
  - full constructor with `id`
  - constructor without `id`
- Methods: standard getters/setters

### `VendorTransaction`
- Fields: `id`, `vendorId`, `transactionType`, `amount`, `transactionDate`, `notes`
- Constructors:
  - default constructor
  - full constructor with `id`
  - constructor without `id`
- Methods: standard getters/setters

### `VendorSummary`
- Immutable summary object used by dashboard
- Fields:
  - `vendor`
  - `totalSupplyValue`
  - `totalTransactionAmount`
- Methods: getters only

## `com.vms.dao`

### `VendorDao`
- `createVendor(Vendor)` → inserts vendor and returns generated `id`
- `updateVendor(Vendor)` → updates existing vendor
- `getVendorById(int)` → fetches one vendor
- `getAllVendors()` → fetches all vendors (sorted by name)

### `SupplyDao`
- `addSupply(Supply)` → inserts supply record
- `getSuppliesByVendorId(int)` → supply history per vendor
- `getTotalSupplyValueByVendorId(int)` → `SUM(quantity * unit_price)`

### `VendorTransactionDao`
- `addTransaction(VendorTransaction)` → inserts transaction
- `getTransactionsByVendorId(int)` → transaction history per vendor
- `getTotalTransactionsByVendorId(int)` → `SUM(amount)`

## `com.vms.servlet`

### `DashboardServlet` (`GET /dashboard`)
- Loads vendors list
- Chooses selected vendor (`vendorId` query param or first vendor)
- Loads selected vendor details + supplies + transactions + totals
- Forwards to JSP: `/WEB-INF/jsp/dashboard.jsp`

### `VendorServlet` (`POST /vendors`)
- Handles create/update vendor based on `action`:
  - `action=create` (default path)
  - `action=update`
- Redirects back to dashboard with selected vendor

### `SupplyServlet` (`POST /supplies`)
- Validates form fields
- Saves supply entry
- Redirects to selected vendor dashboard view

### `TransactionServlet` (`POST /transactions`)
- Validates form fields
- Saves transaction entry
- Redirects to selected vendor dashboard view

## `com.vms.util`

### `DatabaseUtil`
- Loads MySQL driver (`com.mysql.cj.jdbc.Driver`)
- Reads DB config from env vars:
  - `DB_URL`
  - `DB_USER`
  - `DB_PASSWORD`
- Provides JDBC connection helper
- Initializes DB schema (table creation SQL)

## `com.vms.listener`

### `AppContextListener`
- Runs at web-app startup
- Calls `DatabaseUtil.initializeSchema()`
- Ensures required tables exist before serving requests

---

## 4. Web configuration

`src/main/webapp/WEB-INF/web.xml` defines:

- Listener:
  - `com.vms.listener.AppContextListener`
- Servlet mappings:
  - `/dashboard` → `DashboardServlet`
  - `/vendors` → `VendorServlet`
  - `/supplies` → `SupplyServlet`
  - `/transactions` → `TransactionServlet`

Welcome entry point:

- `index.jsp` redirects to `/dashboard`

---

## 5. Database schema

Schema is created automatically on startup.

```sql
CREATE TABLE IF NOT EXISTS vendors (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  contact_person VARCHAR(120),
  email VARCHAR(120),
  phone VARCHAR(40),
  address VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS supplies (
  id INT AUTO_INCREMENT PRIMARY KEY,
  vendor_id INT NOT NULL,
  item_name VARCHAR(120) NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(12, 2) NOT NULL,
  supply_date DATE NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_supplies_vendor
    FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vendor_transactions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  vendor_id INT NOT NULL,
  transaction_type VARCHAR(40) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  transaction_date DATE NOT NULL,
  notes VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_transactions_vendor
    FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE CASCADE
) ENGINE=InnoDB;
```

---

## 6. How the application works (request flow)

1. App starts in Tomcat.
2. `AppContextListener` triggers schema initialization.
3. User opens dashboard (`GET /dashboard`).
4. `DashboardServlet` fetches vendor list and selected vendor details.
5. User submits forms from JSP:
   - vendor create/update
   - supply create
   - transaction create
6. Corresponding servlet validates input and writes to MySQL via DAO.
7. Servlet redirects back to dashboard so updated data is shown.

---

## 7. UI layer

Main UI: `src/main/webapp/WEB-INF/jsp/dashboard.jsp`

Contains:

- Vendor list
- Add vendor form
- Update selected vendor form
- Supply entry form + supply history table
- Transaction entry form + transaction history table
- Summary cards (total supply value and total transaction amount)

---

## 8. Environment variables

- `DB_URL`  
  Default: `jdbc:mysql://localhost:3306/vendor_mgmt?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USER`  
  Default: `vms_user`
- `DB_PASSWORD`  
  Default: `vms_password`

`.env` and `.env.example` are provided for local configuration.
