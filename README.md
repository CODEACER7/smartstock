# SmartStock — Intelligent Stock Management & Inventory System

[![Java](https://img.shields.io/badge/Java-17%2F25-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://reactjs.org/)
[![Vite](https://img.shields.io/badge/Vite-5-purple.svg)](https://vitejs.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind-3.4-blueviolet.svg)](https://tailwindcss.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)

SmartStock is a production-grade, full-stack enterprise inventory management platform. It acts as a single source of truth for products, purchase orders, sales transactions, stock audit trails, suppliers, and analytics.

---

## 1. Required Technology Stack

### Backend
* **Language & Core:** Java 17+ (Spring Boot 3.2.3)
* **Web & Security:** Spring MVC, Spring Security 6, JWT (io.jsonwebtoken 0.11.5), BCrypt Hashing
* **Data Access & Persistence:** Spring Data JPA, Hibernate ORM, H2 In-Memory Database (Default active zero-config), MySQL (Optional production configuration)
* **Validation & Utilities:** Bean Validation (Jakarta Validation), Spring Boot Test, JUnit 5, Mockito
* **Architecture:** Layered DTO-based architecture, RESTful APIs, Global Exception Handling (`@RestControllerAdvice`)

### Frontend
* **Core:** React 18, Vite 5, JavaScript (ES6+)
* **Styling:** Tailwind CSS 3, Custom Glassmorphic Utilities, Lucide React Icons
* **State & Network:** React Router v6, Axios with JWT Request/Response Interceptors
* **Analytics:** Recharts (Interactive Line, Pie, and Bar charts)

---

## 2. Role-Based Access Control (RBAC) Matrix

SmartStock enforces backend endpoint security using Spring Security method-level security (`@PreAuthorize`) and URL security matchers:

| Module / Action | ADMIN | MANAGER | STAFF |
| :--- | :---: | :---: | :---: |
| **Dashboard Analytics & Recharts** | ✅ Full Access | ✅ Full Access | ❌ Restricted |
| **Product & Catalog Management** | ✅ CRUD | ✅ CRUD | 👁️ View Catalog |
| **Category & Supplier Management** | ✅ CRUD | ✅ CRUD | 👁️ View Only |
| **Purchase Orders & Stock Receiving** | ✅ Create/Receive | ✅ Create/Receive | ❌ Restricted |
| **POS Sales & Stock Deduction** | ✅ Full Access | ✅ Full Access | ✅ Create Sales |
| **Stock Movement Audit Log** | ✅ Full Audit Log | ✅ Full Audit Log | 👁️ View Log |
| **User & Role Administration** | ✅ Full Access | ❌ Restricted | ❌ Restricted |

---

## 3. Demo Login Credentials

Use these credentials to log in and test role-based access:

| Role | Username | Password | Purpose / Scope |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | System Administrator — Full access to all modules including User Management |
| **MANAGER** | `manager` | `manager123` | Inventory Manager — Manage products, suppliers, POs, receive stock, view analytics |
| **STAFF** | `staff` | `staff123` | Sales Staff — View catalog, create sales transactions, view invoice history |

---

## 4. Key Architectural & Business Logic Highlights

### A. Pre-Sale Stock Validation & `@Transactional` Safety
Before creating a sale transaction, SmartStock executes a mandatory stock check for **every line item**:
1. Checks if `product.getStockQuantity() >= requestedQuantity`.
2. If stock is insufficient for **any single item**, an `InsufficientStockException` is thrown.
3. Because the method is annotated with `@Transactional`, Spring automatically **rolls back the entire transaction**. No sale record is created, no stock is deducted, and no orphan stock movements are recorded.

### B. Purchase Order Receiving Workflow
When a Manager/Admin clicks **Receive Stock** on an ordered PO:
1. Validates that the PO status is `ORDERED` (cannot receive `CANCELLED` or already `RECEIVED` POs).
2. Increases `product.stockQuantity` by the received item quantity.
3. Automatically inserts a `StockMovement` audit record with type `PURCHASE` and reference `poNumber`.
4. Updates PO status to `RECEIVED` inside a single atomic database transaction.

### C. Stock Audit Trail (`StockMovement`)
Every stock-modifying action (`PURCHASE`, `SALE`, `ADJUSTMENT`, `RETURN`) automatically creates an immutable record tracking:
* Previous stock quantity
* New stock quantity
* Delta quantity changed
* User ID of the performer
* Reference document number (Invoice # or PO #)

---

## 5. Viva Questions & Academic Concepts for B.Tech CSE Presentation

### Q1: How is Controller → Service → Repository layered architecture implemented?
* **Controller Layer (`@RestController`):** Handles HTTP requests, validates incoming DTO payloads with `@Valid`, extracts authenticated user details, and calls the service layer. Keeps controllers thin.
* **Service Layer (`@Service`):** Contains pure business logic (stock validation, PO status transitions, total calculations). Encapsulated behind Java interfaces.
* **Repository Layer (`@Repository`):** Uses Spring Data JPA extending `JpaRepository` to perform type-safe SQL queries.

### Q2: How does Spring Security with JWT work?
1. The user posts credentials to `/api/auth/login`.
2. `AuthenticationManager` authenticates the username and BCrypt-hashed password.
3. `JwtTokenProvider` generates a signed JWT token containing the username.
4. On subsequent API calls, `JwtAuthenticationFilter` intercepts the `Authorization: Bearer <token>` header, parses the username, loads user roles, and sets the `SecurityContextHolder`.

### Q3: What JPA relationships were used and how is JSON recursion prevented?
* **`@ManyToOne`**: `Product` → `Category`, `Product` → `Supplier`, `PurchaseOrder` → `Supplier`, `Sale` → `User`.
* **`@OneToMany`**: `PurchaseOrder` → `PurchaseOrderItem`, `Sale` → `SaleItem`.
* **JSON Recursion Safety:** Instead of serializing entities directly, the backend maps entities to lightweight Data Transfer Objects (**DTOs**) via `EntityMapper`. This prevents infinite circular references.

### Q4: How is Database Consistency maintained?
By marking multi-step operations (`createSale`, `receivePurchaseOrder`, `adjustStock`) with `@Transactional`. If any runtime exception occurs, Spring's transaction manager triggers a database `ROLLBACK`.

---

## 6. Setup and Running Instructions

### Backend Setup

#### Option A: Quick Demo Mode (H2 In-Memory — Default)
1. Open a terminal in `smartstock/backend`.
2. **H2 In-Memory (Default Profile):** Configured in `src/main/resources/application.properties` (`jdbc:h2:mem:smartstock_db`). No database installation required, though data resets on restart.
3. **Run Backend Application:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Backend runs on **`http://localhost:8080`** and the H2 Web Console is available at **`http://localhost:8080/h2-console`** (JDBC URL: `jdbc:h2:mem:smartstock_db`, Username: `sa`, Password: empty).

#### Option B: Persistent Mode (MySQL 8 Profile)
1. **Install MySQL 8:**
   * Download and install **MySQL Community Server 8.x** (from [dev.mysql.com](https://dev.mysql.com/downloads/mysql/)) and ensure the MySQL service is running on port `3306`.
2. **Create the Database:**
   * Run the provided initialization script from `smartstock/backend`:
     ```powershell
     mysql -u root -p < schema.sql
     ```
   * *(The MySQL JDBC URL also sets `createDatabaseIfNotExist=true`, so Hibernate will create `smartstock_db` automatically if the MySQL user has `CREATE` privileges.)*
3. **Set Credentials via Environment Variables:**
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   ```
   *(If unset, `application-mysql.properties` defaults to `DB_USERNAME=root` and an empty password.)*
4. **Start the Backend with the `mysql` Profile:**
   ```powershell
   cd smartstock/backend
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```
   Hibernate creates/updates all 9 tables on first boot, and `DataInitializer` seeds demo accounts (`admin`, `manager`, `staff`) only when the `users` table is empty.

#### Switching Back to H2
* Stop the backend (`Ctrl+C`) and start it again **without** the `mysql` profile:
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
* No configuration file edits are needed.

### Frontend Setup
1. Open terminal in `smartstock/frontend`.
2. **Install Dependencies & Start Dev Server:**
   ```bash
   npm install
   npm run dev
   ```
3. Open browser at **`http://localhost:5173`**.

---

## 7. Automated Backend Test Suite
Run the unit and integration tests using JUnit 5 & Mockito:
```powershell
.\mvnw.cmd test "-Dspring.profiles.active=test"
```
Includes test cases for Authentication, Product creation, Sale stock checking, Stock deduction, and Purchase Order receiving.
