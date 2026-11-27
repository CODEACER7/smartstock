# SmartStock — Complete Project Context & Technical Reference Guide

> **Project Name:** SmartStock — Intelligent Stock Management & Inventory System  
> **Repository Root:** `Adj_java/smartstock`  
> **Primary Technology Stack:** Java 17+, Spring Boot 3.2.3, React 18, Vite 5, Tailwind CSS 3, Spring Security 6 (JWT), Spring Data JPA, H2 / MySQL  
> **Target Audience:** Developers, Technical Leads, System Architects, Quality Assurance Engineers, Business Stakeholders, and Academic Evaluators.

---

## Table of Contents
1. [Executive Summary & Non-Technical Overview](#1-executive-summary--non-technical-overview)
   - [1.1 Mission & Vision](#11-mission--vision)
   - [1.2 Problem Statement & Industry Context](#12-problem-statement--industry-context)
   - [1.3 Core Value Proposition & Business Benefits](#13-core-value-proposition--business-benefits)
   - [1.4 Target Audience & User Personas](#14-target-audience--user-personas)
   - [1.5 Pre-Configured Demo Credentials](#15-pre-configured-demo-credentials)
2. [System Architecture & High-Level Design](#2-system-architecture--high-level-design)
   - [2.1 Architectural Style & Design Principles](#21-architectural-style--design-principles)
   - [2.2 End-to-End System Architecture Diagram](#22-end-to-end-system-architecture-diagram)
   - [2.3 Multi-Tier Backend Layering Model](#23-multi-tier-backend-layering-model)
   - [2.4 Request-Response Lifecycle](#24-request-response-lifecycle)
3. [Technology Stack & Dependency Matrix](#3-technology-stack--dependency-matrix)
   - [3.1 Backend Technology Breakdown](#31-backend-technology-breakdown)
   - [3.2 Frontend Technology Breakdown](#32-frontend-technology-breakdown)
   - [3.3 Persistence & Database Strategy (Dual H2 / MySQL)](#33-persistence--database-strategy-dual-h2--mysql)
   - [3.4 Developer Tooling & Bundled Maven](#34-developer-tooling--bundled-maven)
4. [Domain Model, Database Schema & Entity Relationships](#4-domain-model-database-schema--entity-relationships)
   - [4.1 Domain Entity Specifications](#41-domain-entity-specifications)
   - [4.2 Entity-Relationship (ER) Diagram](#42-entity-relationship-er-diagram)
   - [4.3 Relational Integrity & Cascades](#43-relational-integrity--cascades)
   - [4.4 DTO Mapping Pattern & JSON Recursion Safety](#44-dto-mapping-pattern--json-recursion-safety)
5. [Security, Authentication & Role-Based Access Control (RBAC)](#5-security-authentication--role-based-access-control-rbac)
   - [5.1 Stateless JWT Authentication Lifecycle](#51-stateless-jwt-authentication-lifecycle)
   - [5.2 BCrypt Password Hashing](#52-bcrypt-password-hashing)
   - [5.3 Spring Security 6 Filter Chain Architecture](#53-spring-security-6-filter-chain-architecture)
   - [5.4 Granular RBAC Permissions Matrix](#54-granular-rbac-permissions-matrix)
   - [5.5 Client-Side Route Protection](#55-client-side-route-protection)
6. [Core Business Logic & Operational Workflows](#6-core-business-logic--operational-workflows)
   - [6.1 Atomic Point-of-Sale (POS) & Stock Deduction](#61-atomic-point-of-sale-pos--stock-deduction)
   - [6.2 Purchase Order (PO) Lifecycle & Stock Intake](#62-purchase-order-po-lifecycle--stock-intake)
   - [6.3 Immutable Stock Movement Audit Trail](#63-immutable-stock-movement-audit-trail)
   - [6.4 Automated Stock Thresholds & Dynamic Reorder Calculation](#64-automated-stock-thresholds--dynamic-reorder-calculation)
   - [6.5 Analytics & Executive KPI Aggregations](#65-analytics--executive-kpi-aggregations)
7. [Comprehensive REST API Reference](#7-comprehensive-rest-api-reference)
   - [7.1 Unified Envelope & Error Specifications](#71-unified-envelope--error-specifications)
   - [7.2 Module Endpoint Tables](#72-module-endpoint-tables)
8. [Frontend Design System, UI/UX & Component Architecture](#8-frontend-design-system-uiux--component-architecture)
   - [8.1 Modern Dark-Mode & Glassmorphic UI Design](#81-modern-dark-mode--glassmorphic-ui-design)
   - [8.2 Component Hierarchy & Layout Structure](#82-component-hierarchy--layout-structure)
   - [8.3 State Management & Axios HTTP Interceptors](#83-state-management--axios-http-interceptors)
   - [8.4 Interactive Data Visualizations (Recharts)](#84-interactive-data-visualizations-recharts)
9. [Project Directory Structure](#9-project-directory-structure)
10. [Setup, Execution & Configuration Guide](#10-setup-execution--configuration-guide)
    - [10.1 Prerequisites](#101-prerequisites)
    - [10.2 Backend Setup & Execution](#102-backend-setup--execution)
    - [10.3 Frontend Setup & Execution](#103-frontend-setup--execution)
    - [10.4 Database Switch: H2 to Local MySQL](#104-database-switch-h2-to-local-mysql)
    - [10.5 Running the Automated Test Suite](#105-running-the-automated-test-suite)
11. [Software Engineering Best Practices, Design Patterns & Academic Review](#11-software-engineering-best-practices-design-patterns--academic-review)
    - [11.1 Applied Design Patterns](#111-applied-design-patterns)
    - [11.2 Concurrency & Transactional Integrity](#112-concurrency--transactional-integrity)
    - [11.3 Key Academic / Viva Technical Q&A](#113-key-academic--viva-technical-qa)

---

## 1. Executive Summary & Non-Technical Overview

### 1.1 Mission & Vision
**SmartStock** is an enterprise-grade, full-stack stock management and inventory replenishment platform. Designed to provide real-time visibility and absolute transactional integrity, SmartStock serves as the central operational hub for managing product catalogs, supplier networks, purchase orders, point-of-sale customer checkout transactions, and immutable audit trails across multi-tier retail or warehousing organizations.

### 1.2 Problem Statement & Industry Context
Traditional inventory management systems suffer from widespread friction points:
* **Stock Inconsistency & Overselling:** Systems without pre-sale atomic validation allow multiple cashiers or terminals to oversell out-of-stock items, leading to backorders, customer dissatisfaction, and corrupted ledger states.
* **Lack of Accountability / Audit Holes:** Manual adjustments or stock shrinkage occur without traceable user logs or document linkage, leaving managers unable to discover who changed stock counts or why.
* **Reactive Replenishment:** Retailers frequently suffer stockouts because reordering happens only after shelves are empty, rather than based on proactive safety-stock thresholds and supplier lead times.
* **Clunky Legacy Interfaces:** Legacy enterprise software is notoriously unintuitive, requiring weeks of employee training and yielding high input error rates.

**SmartStock solves these challenges** through an automated, rule-governed, role-based platform with strict transactional guarantees and a sleek, modern interface.

### 1.3 Core Value Proposition & Business Benefits
* **Guaranteed Transactional Atomicity:** Point-of-sale checkouts and stock intake workflows execute within Spring `@Transactional` boundaries. If any single item in a cart fails validation, the entire transaction rolls back completely—zero partial deducts, zero orphan records.
* **Complete Auditability:** Every single addition, deduction, or manual cycle adjustment is recorded in an append-only `StockMovement` table storing the historical delta, previous quantity, new quantity, authenticated user ID, and document reference (Invoice # or PO #).
* **Automated Early Warning & Reorder Logic:** Built-in threshold calculations continuously flag low-stock and out-of-stock SKUs, proposing dynamic reorder batches to maintain uninterrupted operations.
* **Modern, Low-Cognitive-Load UX:** A responsive dark-mode glassmorphic interface built with React 18, Tailwind CSS, and Recharts ensures rapid navigation, zero visual clutter, and instant operational insights.

### 1.4 Target Audience & User Personas
SmartStock defines three operational roles, mapping cleanly to standard enterprise job functions:

| User Persona | Role Identifier | Operational Responsibilities |
| :--- | :--- | :--- |
| **System Administrator** | `ROLE_ADMIN` | Oversees platform health, controls user accounts, modifies employee roles and access statuses, maintains suppliers and product taxonomies, and reviews lifetime financial analytics. |
| **Inventory / Warehouse Manager** | `ROLE_MANAGER` | Manages day-to-day warehouse logistics: creates purchase orders to vendors, marks PO shipments as received (triggering stock intake), performs manual cycle-count adjustments, and monitors reorder alerts. |
| **Sales Staff / Cashier** | `ROLE_STAFF` | Operates the Point-of-Sale checkout terminal: searches products, adds line items to customer orders, verifies real-time stock levels, executes sales transactions, and generates printable invoices. |

### 1.5 Pre-Configured Demo Credentials
The application automatically seeds a comprehensive demo dataset on first startup through `DataInitializer.java`:

| Role | Username | Password | Purpose / Scope |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | Full administrative oversight, user management, financials, catalog, POs, and sales. |
| **MANAGER** | `manager` | `manager123` | Inventory logistics, supplier orders, stock intake, audit log inspection, and analytics. |
| **STAFF** | `staff` | `staff123` | Frontline sales operations, customer invoice generation, and product catalog lookup. |

---

## 2. System Architecture & High-Level Design

### 2.1 Architectural Style & Design Principles
SmartStock is designed around a **Decoupled Client-Server RESTful Architecture**:
1. **Frontend (Single Page Application - SPA):** Built in React 18 and Vite 5, running as an independent static client communicating purely over HTTP/JSON.
2. **Backend (RESTful Service Layer):** Built in Java 17+ with Spring Boot 3.2.3, completely stateless, maintaining zero HTTP session state and relying entirely on cryptographically signed JWT tokens for authorization.
3. **Layered Separation of Concerns:** Rigid isolation between Web Controllers (presentation/routing), Service Interfaces & Implementations (business logic/transactions), and JPA Repositories (data access).
4. **DTO Abstraction Layer:** Entities are strictly mapped to and from Data Transfer Objects (`*Request`, `*Dto`) via a dedicated `EntityMapper`, eliminating Hibernate proxy leaks and infinite recursive loops during JSON serialization.

### 2.2 End-to-End System Architecture Diagram

```mermaid
flowchart TD
    subgraph Client["Frontend Client (Port 5173)"]
        UI["React 18 SPA (Vite 5)"]
        Router["React Router v6"]
        AuthCtx["Auth Context (JWT State)"]
        AxiosClient["Axios HTTP Client + Interceptors"]
        UI --> Router
        Router --> AuthCtx
        AuthCtx --> AxiosClient
    end

    subgraph Gateway["Vite Reverse Proxy / Reverse Proxy Gateway"]
        ViteProxy["Proxy (/api -> localhost:8080)"]
    end

    subgraph Backend["Spring Boot 3.2.3 Backend (Port 8080)"]
        SecurityFilter["Spring Security 6 Filter Chain"]
        JWTFilter["JwtAuthenticationFilter"]
        EntryPt["JwtAuthenticationEntryPoint"]
        
        subgraph Controllers["REST Controllers Layer"]
            AuthCtrl["AuthController"]
            ProdCtrl["ProductController"]
            POCtrl["PurchaseOrderController"]
            SaleCtrl["SaleController"]
            StockCtrl["StockMovementController"]
            DashCtrl["DashboardController"]
            UserCtrl["UserController"]
        end

        subgraph Services["Service & Business Logic Layer"]
            AuthSvc["AuthService"]
            ProdSvc["ProductService"]
            POSvc["PurchaseOrderService"]
            SaleSvc["SaleService (@Transactional)"]
            StockSvc["StockMovementService"]
            DashSvc["DashboardService"]
            UserSvc["UserService"]
        end

        subgraph Mappers["Data Transformation"]
            Mapper["EntityMapper (Entity <-> DTO)"]
        end

        subgraph Repos["Data Access Layer (Spring Data JPA)"]
            UserRepo["UserRepository"]
            ProdRepo["ProductRepository"]
            CatRepo["CategoryRepository"]
            SupRepo["SupplierRepository"]
            PORepo["PurchaseOrderRepository"]
            SaleRepo["SaleRepository"]
            StockRepo["StockMovementRepository"]
        end
    end

    subgraph Persistence["Database Storage Layer"]
        H2["H2 In-Memory Database (Active Default)"]
        MySQL["MySQL 8.0 Engine (Optional Production)"]
    end

    AxiosClient -->|HTTP / JSON Requests| ViteProxy
    ViteProxy -->|Forward to localhost:8080| SecurityFilter
    SecurityFilter --> JWTFilter
    JWTFilter -.->|On 401 Unauthorized| EntryPt
    JWTFilter -->|SecurityContext populated| Controllers
    
    Controllers --> Services
    Services <--> Mapper
    Services --> Repos
    Repos -->|Hibernate ORM / JDBC| H2
    Repos -.->|Hibernate ORM / JDBC| MySQL
```

### 2.3 Multi-Tier Backend Layering Model
* **Controller Layer (`@RestController`):** Responsible for routing incoming HTTP requests, validating request bodies via Jakarta `@Valid` annotations, extracting authenticated user context from `Authentication.getName()`, and returning standardized `ApiResponse<T>` envelopes.
* **Service Layer (`@Service`):** Houses core domain logic, state validation, calculated pricing, and transaction boundaries (`@Transactional`). All services are defined as Java interfaces implemented by concrete classes in `service.impl`.
* **Data Access Layer (`@Repository`):** Employs Spring Data JPA interfaces extending `JpaRepository<T, ID>`, providing declarative CRUD operations, derived query methods, and JPQL aggregation queries.
* **Exception Handling Layer (`@RestControllerAdvice`):** Intercepts exceptions globally across all controllers and transforms them into uniform, structured `ErrorDetails` HTTP responses.

### 2.4 Request-Response Lifecycle
1. The user triggers an action in the React UI (e.g., clicking "Complete Sale").
2. Axios request interceptor attaches `Authorization: Bearer <token>` from browser `localStorage`.
3. Spring Security's `JwtAuthenticationFilter` intercepts the request:
   - Validates the token's cryptographic HMAC-SHA256 signature against `app.jwt.secret`.
   - Checks expiration time (`app.jwt.expiration-milliseconds`).
   - Loads user authorities and injects a valid `UsernamePasswordAuthenticationToken` into the `SecurityContextHolder`.
4. The request reaches `SaleController.createSale()`. Jakarta Bean Validation validates line item constraints.
5. `SaleServiceImpl.createSale()` opens a database transaction:
   - Verifies the user exists.
   - For every product: checks active state, verifies `stockQuantity >= requestedQuantity`. If insufficient, throws `InsufficientStockException`.
   - Deducts stock, writes `Sale`, writes `SaleItem` rows, writes immutable `StockMovement` records.
6. The transaction commits. `EntityMapper` converts the `Sale` entity to a clean `SaleDto`.
7. `SaleController` returns HTTP 201 Created with `{ success: true, message: "Sale completed successfully", data: SaleDto }`.
8. React receives the response, shows an on-screen toast, updates local state, and renders the printable invoice.

---

## 3. Technology Stack & Dependency Matrix

### 3.1 Backend Technology Breakdown

| Component | Library / Framework | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language Runtime** | Java OpenJDK | 17 LTS (Java 25 compatible) | Primary programming language |
| **Framework Core** | Spring Boot | 3.2.3 | Application container, dependency injection, auto-configuration |
| **Web Layer** | Spring MVC | 6.1.4 (via Boot Starter) | REST controller handling, JSON marshalling |
| **Security** | Spring Security | 6.2.2 | Filter-chain security, method-level authorization (`@PreAuthorize`) |
| **JWT Library** | `io.jsonwebtoken:jjwt` | 0.11.5 | Token parsing, signing (HMAC-SHA256), claims extraction |
| **Persistence / ORM** | Spring Data JPA / Hibernate | 6.4.4.Final | Relational mapping, transaction management, query generation |
| **Validation** | Jakarta Bean Validation | 3.0.2 (Hibernate Validator) | Parameter validation (`@NotBlank`, `@Positive`, etc.) |
| **Code Generation** | Project Lombok | 1.18.30 | Boilerplate reduction (`@Getter`, `@Setter`, `@Builder`) |
| **Testing** | JUnit 5 & Mockito | 5.10.2 / 5.7.0 | Unit and integration test orchestration and mocking |

### 3.2 Frontend Technology Breakdown

| Component | Library / Framework | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **UI Library** | React | 18.2.0 | Declarative component hierarchy, virtual DOM |
| **Build Tool / Bundler** | Vite | 5.1.4 | Lightning-fast HMR dev server and production asset bundler |
| **Routing** | React Router DOM | 6.22.2 | Client-side routing, protected route wrappers, dynamic navigation |
| **CSS Styling** | Tailwind CSS | 3.4.1 | Utility-first styling, responsive grids, custom dark theme |
| **Icons** | Lucide React | 0.344.0 | Modern SVG icon set |
| **Data Visualization** | Recharts | 2.12.2 | Responsive SVG chart rendering (Line, Area, Pie, Bar charts) |
| **HTTP Client** | Axios | 1.6.7 | HTTP requests with request/response JWT interceptors |

### 3.3 Persistence & Database Strategy (Dual H2 / MySQL)
SmartStock supports a zero-friction dual database strategy using Spring profiles:
* **H2 In-Memory Database (Default Profile — `application.properties`):**
  - JDBC URL: `jdbc:h2:mem:smartstock_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
  - Zero-installation needed. Enables immediate evaluation upon running `.\mvnw.cmd spring-boot:run`.
  - Accessible via the integrated H2 Web Console at `http://localhost:8080/h2-console`.
* **MySQL 8.0 Persistent Database (`mysql` Profile — `application-mysql.properties`):**
  - Connects to `jdbc:mysql://localhost:3306/smartstock_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` using `DB_USERNAME` and `DB_PASSWORD` environment variables.
  - Activated with `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"`.
  - `DataInitializer` checks `userRepository.count() > 0` before seeding demo data, ensuring restarts do not duplicate rows.

### 3.4 Developer Tooling & Bundled Maven
The repository includes a self-contained Apache Maven binary in the workspace:
* **Tool Location:** `Adj_java/tools/apache-maven-3.9.6`
* **Convenience Wrapper:** `smartstock/backend/mvnw.cmd` bridges directly to this bundled Maven distribution, allowing developers to build and run the Spring Boot server without manually setting up `M2_HOME` or altering system `PATH` variables.

---

## 4. Domain Model, Database Schema & Entity Relationships

### 4.1 Domain Entity Specifications

#### A. User (`users`)
* Stores authenticated application users, BCrypt password hashes, and security roles.
* Fields: `id` (PK, BigInt), `username` (Unique, VarChar 50), `password` (VarChar 255), `fullName` (VarChar 100), `email` (Unique, VarChar 100), `role` (`ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_STAFF`), `active` (Boolean), `createdAt`, `updatedAt`.

#### B. Category (`categories`)
* Organizes products into logical product catalog hierarchies.
* Fields: `id` (PK, BigInt), `name` (Unique, VarChar 100), `description` (VarChar 500), `createdAt`, `updatedAt`.

#### C. Supplier (`suppliers`)
* Represents registered vendors and manufacturing partners.
* Fields: `id` (PK, BigInt), `name` (VarChar 150), `contactPerson` (VarChar 100), `email` (VarChar 100), `phone` (VarChar 30), `address` (VarChar 255), `status` (`ACTIVE`, `INACTIVE`), `createdAt`, `updatedAt`.

#### D. Product (`products`)
* The core catalog item tracking stock levels, pricing, and thresholds.
* Fields: `id` (PK, BigInt), `sku` (Unique, VarChar 50), `name` (VarChar 150), `description` (VarChar 1000), `price` (Decimal 12,2), `costPrice` (Decimal 12,2), `stockQuantity` (Integer), `minStockLevel` (Integer), `reorderLevel` (Integer), `category_id` (FK), `supplier_id` (FK), `active` (Boolean), `createdAt`, `updatedAt`.
* **Domain Helper Methods:**
  - `isLowStock()`: Returns true if `stockQuantity <= reorderLevel && stockQuantity > 0`.
  - `isOutOfStock()`: Returns true if `stockQuantity <= 0`.
  - `reorderQty()`: Computes suggested batch size: `max(max(reorderLevel*2, minStockLevel*2) - stockQuantity, 10)`.

#### E. PurchaseOrder (`purchase_orders`) & PurchaseOrderItem (`purchase_order_items`)
* Models procurement orders placed to suppliers.
* Fields (`PurchaseOrder`): `id` (PK), `poNumber` (Unique, VarChar 50), `supplier_id` (FK), `orderDate` (DateTime), `expectedDeliveryDate` (Date), `status` (`DRAFT`, `ORDERED`, `RECEIVED`, `CANCELLED`), `totalAmount` (Decimal 12,2), `created_by` (FK -> `users`), `createdAt`, `updatedAt`.
* Fields (`PurchaseOrderItem`): `id` (PK), `purchase_order_id` (FK), `product_id` (FK), `quantity` (Integer), `unitCost` (Decimal 12,2), `subtotal` (Decimal 12,2).

#### F. Sale (`sales`) & SaleItem (`sale_items`)
* Models customer POS transactions and individual receipt line items.
* Fields (`Sale`): `id` (PK), `invoiceNumber` (Unique, VarChar 50), `saleDate` (DateTime), `customerName` (VarChar 100), `customerContact` (VarChar 100), `totalAmount` (Decimal 12,2), `user_id` (FK -> `users`), `createdAt`.
* Fields (`SaleItem`): `id` (PK), `sale_id` (FK), `product_id` (FK), `quantity` (Integer), `unitPrice` (Decimal 12,2), `subtotal` (Decimal 12,2).

#### G. StockMovement (`stock_movements`)
* An append-only audit trail logging every stock count modification across the system.
* Fields: `id` (PK), `product_id` (FK), `type` (`PURCHASE`, `SALE`, `ADJUSTMENT`, `RETURN`), `quantity` (Integer delta), `previousStock` (Integer), `newStock` (Integer), `referenceNumber` (VarChar 100, e.g. PO or Invoice #), `notes` (VarChar 255), `created_by` (FK -> `users`), `timestamp` (DateTime).

### 4.2 Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    User ||--o{ PurchaseOrder : creates
    User ||--o{ Sale : processes
    User ||--o{ StockMovement : authorizes
    Category ||--o{ Product : classifies
    Supplier ||--o{ Product : supplies
    Supplier ||--o{ PurchaseOrder : receives
    PurchaseOrder ||--|{ PurchaseOrderItem : contains
    Product ||--o{ PurchaseOrderItem : referenced_in
    Sale ||--|{ SaleItem : contains
    Product ||--o{ SaleItem : sold_as
    Product ||--o{ StockMovement : tracks

    User {
        Long id PK
        String username UK
        String password
        String fullName
        String email UK
        Role role
        Boolean active
    }

    Category {
        Long id PK
        String name UK
        String description
    }

    Supplier {
        Long id PK
        String name
        String contactPerson
        String email
        String phone
        SupplierStatus status
    }

    Product {
        Long id PK
        String sku UK
        String name
        BigDecimal price
        BigDecimal costPrice
        Integer stockQuantity
        Integer minStockLevel
        Integer reorderLevel
        Long category_id FK
        Long supplier_id FK
        Boolean active
    }

    PurchaseOrder {
        Long id PK
        String poNumber UK
        Long supplier_id FK
        DateTime orderDate
        LocalDate expectedDeliveryDate
        POStatus status
        BigDecimal totalAmount
        Long created_by FK
    }

    PurchaseOrderItem {
        Long id PK
        Long purchase_order_id FK
        Long product_id FK
        Integer quantity
        BigDecimal unitCost
        BigDecimal subtotal
    }

    Sale {
        Long id PK
        String invoiceNumber UK
        DateTime saleDate
        String customerName
        String customerContact
        BigDecimal totalAmount
        Long user_id FK
    }

    SaleItem {
        Long id PK
        Long sale_id FK
        Long product_id FK
        Integer quantity
        BigDecimal unitPrice
        BigDecimal subtotal
    }

    StockMovement {
        Long id PK
        Long product_id FK
        MovementType type
        Integer quantity
        Integer previousStock
        Integer newStock
        String referenceNumber
        Long created_by FK
        DateTime timestamp
    }
```

### 4.3 Relational Integrity & Cascades
* **Composition & Cascades:** `PurchaseOrder` cascades all operations (`CascadeType.ALL`, `orphanRemoval = true`) to its `PurchaseOrderItem` collection. Similarly, `Sale` cascades to `SaleItem`. Deleting a parent automatically removes child items.
* **Referential Protection:** `Product` relationships to `Category` and `Supplier` utilize foreign keys without cascade delete, preventing accidental deletion of categories or suppliers that currently hold active products.

### 4.4 DTO Mapping Pattern & JSON Recursion Safety
In relational JPA entities with bidirectional associations (`@OneToMany` <-> `@ManyToOne`), serializing entities directly with Jackson leads to circular dependency loops resulting in `StackOverflowError`. 

SmartStock strictly prevents this by introducing a pure **Data Transfer Object (DTO)** architecture:
* Entities are never exposed directly to REST endpoints.
* Incoming requests are bound to validated DTOs (`ProductRequest`, `SaleRequest`, `PurchaseOrderRequest`).
* Outgoing data is mapped to flat DTOs (`ProductDto`, `SaleDto`, `PurchaseOrderDto`) via `EntityMapper`.
* DTOs flatten entity references into simple scalar values (e.g., `categoryId`, `categoryName`, `supplierName`, `createdByName`), eliminating Jackson serialization loops and insulating the public API from internal database schema evolution.

---

## 5. Security, Authentication & Role-Based Access Control (RBAC)

### 5.1 Stateless JWT Authentication Lifecycle
SmartStock employs stateless JSON Web Tokens (JWT) adhering to modern zero-session security standards:
1. **Authentication:** The client sends credentials via `POST /api/auth/login`.
2. **Verification:** `AuthenticationManager` authenticates the credentials against database hashes via `CustomUserDetailsService`.
3. **Token Issuance:** `JwtTokenProvider` builds a cryptographically signed HMAC-SHA256 token containing the username, issuance timestamp, and expiration time (configured to 24 hours / 86,400,000 ms).
4. **Token Storage:** The frontend receives the token and stores it in browser `localStorage`.
5. **Authorization:** On each subsequent HTTP request, the Axios interceptor injects the token into the `Authorization: Bearer <token>` header.
6. **Token Filter:** `JwtAuthenticationFilter` validates the signature, extracts user details, and constructs an authenticated `SecurityContext`.

### 5.2 BCrypt Password Hashing
All stored user passwords are encrypted using `BCryptPasswordEncoder` with a default salt work factor of 10. Passwords are never stored in plaintext or reversible formats.

### 5.3 Spring Security 6 Filter Chain Architecture
The security configuration in `SecurityConfig.java` enforces:
* **Stateless Session Management:** `SessionCreationPolicy.STATELESS` ensures the server never allocates memory for HTTP sessions.
* **CORS Policy:** Broad origin patterns allowed with credentials enabled to support rapid development across Vite local ports.
* **CSRF Disabled:** Since authentication is header-based and stateless (no cookies used for auth), Cross-Site Request Forgery is safely disabled.
* **Authentication Entry Point:** Unauthorized access attempts return a structured JSON response via `JwtAuthenticationEntryPoint` rather than default HTML redirect pages.

### 5.4 Granular RBAC Permissions Matrix

| API Route Pattern | HTTP Method | Permitted Roles | Description / Business Restriction |
| :--- | :---: | :---: | :--- |
| `/api/auth/**` | POST / GET | **Permit All** | Public authentication & login endpoints |
| `/h2-console/**` | ALL | **Permit All** | Development database console access |
| `/api/users/**` | ALL | `ROLE_ADMIN` | User creation, role change, activation toggle |
| `/api/products/**` | POST, PUT, DELETE | `ROLE_ADMIN`, `ROLE_MANAGER` | Create, update, or deactivate catalog products |
| `/api/products/**` | GET | **Authenticated (All Roles)** | Catalog viewing and real-time inventory queries |
| `/api/categories/**` | POST, PUT, DELETE | `ROLE_ADMIN`, `ROLE_MANAGER` | Create, update, or remove product categories |
| `/api/categories/**` | GET | **Authenticated (All Roles)** | View category lists |
| `/api/suppliers/**` | POST, PUT, DELETE | `ROLE_ADMIN`, `ROLE_MANAGER` | Register or update vendor relationships |
| `/api/suppliers/**` | GET | **Authenticated (All Roles)** | View vendor contact and address details |
| `/api/purchase-orders/**` | ALL | `ROLE_ADMIN`, `ROLE_MANAGER` | Create POs, mark shipments received, cancel POs |
| `/api/sales/**` | POST, GET | `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_STAFF` | Process sales checkouts & view customer receipts |
| `/api/stock-movements/adjust`| POST | `ROLE_ADMIN`, `ROLE_MANAGER` | Manual stock count adjustments |
| `/api/stock-movements/**` | GET | **Authenticated (All Roles)** | View historical stock movement audit trail |
| `/api/dashboard/**` | GET | `ROLE_ADMIN`, `ROLE_MANAGER` | Access executive KPI summaries & Recharts feeds |
| `/api/alerts/**` | GET | `ROLE_ADMIN`, `ROLE_MANAGER` | Access low-stock lists & reorder suggestions |

### 5.5 Client-Side Route Protection
In the frontend React application (`App.jsx`), route protection is implemented via a nested `<ProtectedRoute />` wrapper:
* Unauthenticated requests are intercepted and redirected to `/login`.
* If a route declares `allowedRoles` (e.g. `['ROLE_ADMIN', 'ROLE_MANAGER']`), users lacking those roles are redirected back to their default allowed view (`/products`).
* Navigation items in `Sidebar.jsx` dynamically render or hide based on the authenticated user's role.

---

## 6. Core Business Logic & Operational Workflows

### 6.1 Atomic Point-of-Sale (POS) & Stock Deduction
The checkout workflow in `SaleServiceImpl.java` guarantees complete transactional consistency:

```mermaid
sequenceDiagram
    autonumber
    actor Staff as Sales Staff
    participant UI as POS Terminal (React)
    participant Ctrl as SaleController
    participant Svc as SaleServiceImpl
    participant DB as Database (Spring Data JPA)

    Staff->>UI: Selects products & clicks "Complete Sale"
    UI->>Ctrl: POST /api/sales (SaleRequest)
    Ctrl->>Svc: createSale(request, username)
    Note over Svc: Starts @Transactional boundary
    
    loop For each cart item
        Svc->>DB: Fetch Product by ID
        alt Product is Inactive
            Svc-->>Ctrl: Throws InvalidOperationException
            Note over Svc,DB: Transaction ROLLBACK
        else Stock < Requested Qty
            Svc-->>Ctrl: Throws InsufficientStockException
            Note over Svc,DB: Transaction ROLLBACK
        end
    end

    Note over Svc: All validation passed! Execute state mutations
    loop For each cart item
        Svc->>DB: Deduct product.stockQuantity
        Svc->>DB: Insert StockMovement (Type: SALE, Ref: Invoice#)
    end
    Svc->>DB: Insert Sale & SaleItem records
    Note over Svc: Transaction COMMIT
    Svc-->>Ctrl: Return SaleDto
    Ctrl-->>UI: 201 Created (ApiResponse<SaleDto>)
    UI-->>Staff: Displays printable invoice modal
```

* **Stock Check Guarantee:** The validation loops across all items before any stock deduction occurs. If item 1 has sufficient stock but item 4 is short by 1 unit, an `InsufficientStockException` is thrown immediately.
* **Zero Orphan Records:** Because of Spring's `@Transactional` rollback mechanism, no stock is altered, no movement logs are created, and no incomplete sales exist.

### 6.2 Purchase Order (PO) Lifecycle & Stock Intake
The purchase order workflow handles the procurement lifecycle:
1. **Creation:** Manager creates an order (`POStatus.ORDERED`) specifying the supplier, target items, expected delivery date, and unit cost.
2. **Stock Receiving Workflow (`receivePurchaseOrder`):**
   - Validates that the PO status is `ORDERED`. (Cannot receive an already `RECEIVED` or `CANCELLED` order).
   - Iterates through all line items:
     - Increases `product.stockQuantity += item.quantity`.
     - Automatically creates a `StockMovement` audit record with type `PURCHASE`, recording previous stock, new stock, received quantity, and `poNumber`.
   - Sets PO status to `RECEIVED`.
   - The entire intake operation commits within a single atomic `@Transactional` boundary.
3. **Cancellation:** Unreceived POs can be marked `CANCELLED`. Once cancelled or received, their status becomes immutable.

### 6.3 Immutable Stock Movement Audit Trail
Every stock adjustment in the system logs an immutable entry in the `stock_movements` table:
* `MovementType.PURCHASE`: Triggered on PO stock receiving.
* `MovementType.SALE`: Triggered on POS customer sales completion.
* `MovementType.ADJUSTMENT`: Triggered by managers performing physical inventory cycle counts or shrinkage corrections.
* `MovementType.RETURN`: Triggered on customer order returns.

Each movement record captures the exact snapshot: `previousStock`, `newStock`, delta `quantity`, authenticated employee who authorized the action, and external document reference number.

### 6.4 Automated Stock Thresholds & Dynamic Reorder Calculation
SmartStock implements automated inventory replenishment formulas:
* **Low Stock Condition:** `stockQuantity <= reorderLevel && stockQuantity > 0`
* **Out of Stock Condition:** `stockQuantity <= 0`
* **Dynamic Reorder Quantity Formula:**
  $$\text{Target Level} = \max(\text{reorderLevel} \times 2, \text{minStockLevel} \times 2)$$
  $$\text{Suggested Reorder Quantity} = \max(\text{Target Level} - \text{stockQuantity}, 10)$$
This ensures that whenever a reorder alert is triggered, the system suggests a purchase quantity that replenishes safety buffers to twice the minimum threshold, with an operational minimum order size of 10 units.

### 6.5 Analytics & Executive KPI Aggregations
`DashboardServiceImpl.java` computes real-time operational metrics:
* **Total Stock Valuation:** $\sum (\text{product.stockQuantity} \times \text{product.costPrice})$
* **Today's Revenue:** Sum of all sales between `00:00:00` and `23:59:59` of the current date.
* **7-Day Rolling Revenue Trend:** Iterates the past 7 calendar days to feed the interactive Area Chart.
* **Sales by Category:** Aggregates line item totals grouped by category to compute revenue share.
* **Top 5 Fast-Moving Products:** Ranks products by units sold across all completed sales.
* **Inventory Health Ratio:** Splits catalog SKUs into In-Stock, Low-Stock, and Out-of-Stock for Donut Chart visualization.

---

## 7. Comprehensive REST API Reference

### 7.1 Unified Envelope & Error Specifications

#### Standard Success Response (`ApiResponse<T>`)
All successful REST endpoints wrap their payloads in a standard envelope:
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... },
  "timestamp": "2026-10-22T20:30:00"
}
```

#### Standard Error Response (`ErrorDetails`)
When an exception occurs, `GlobalExceptionHandler` intercepts it and returns:
```json
{
  "timestamp": "2026-10-22T20:30:00",
  "status": 400,
  "error": "INSUFFICIENT_STOCK",
  "message": "Insufficient stock for product 'Logitech MX Master 3S Mouse'. Available: 2, Requested: 5",
  "path": "/api/sales"
}
```

### 7.2 Module Endpoint Tables

#### Authentication (`/api/auth`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Public | Authenticate username & password; returns JWT token & user profile |
| `GET` | `/api/auth/me` | Authenticated | Retrieve current authenticated user profile |

#### Products (`/api/products`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Authenticated | Search & filter products by `query`, `categoryId`, `supplierId` |
| `GET` | `/api/products/{id}` | Authenticated | Fetch product details by ID |
| `GET` | `/api/products/sku/{sku}` | Authenticated | Fetch product details by SKU code |
| `GET` | `/api/products/low-stock` | Authenticated | Fetch products currently below their reorder level |
| `GET` | `/api/products/out-of-stock`| Authenticated | Fetch products with stock count $\le 0$ |
| `POST` | `/api/products` | Admin, Manager | Create a new product in the catalog |
| `PUT` | `/api/products/{id}` | Admin, Manager | Update product specifications, prices, or thresholds |
| `DELETE` | `/api/products/{id}` | Admin, Manager | Soft delete / deactivate a product |

#### Categories (`/api/categories`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/categories` | Authenticated | List all product categories (optional `search` query) |
| `GET` | `/api/categories/{id}` | Authenticated | Fetch category details |
| `POST` | `/api/categories` | Admin, Manager | Create a new category |
| `PUT` | `/api/categories/{id}` | Admin, Manager | Update existing category name/description |
| `DELETE` | `/api/categories/{id}` | Admin, Manager | Remove an empty category |

#### Suppliers (`/api/suppliers`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/suppliers` | Authenticated | Search and list suppliers |
| `GET` | `/api/suppliers/{id}` | Authenticated | Fetch supplier details |
| `GET` | `/api/suppliers/{id}/purchase-orders` | Admin, Manager | Fetch historical purchase orders for a vendor |
| `POST` | `/api/suppliers` | Admin, Manager | Register a new supplier |
| `PUT` | `/api/suppliers/{id}` | Admin, Manager | Update supplier contact or address details |
| `DELETE` | `/api/suppliers/{id}` | Admin, Manager | Deactivate a supplier |

#### Purchase Orders (`/api/purchase-orders`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/purchase-orders` | Admin, Manager | List all purchase orders (optional `status` filter) |
| `GET` | `/api/purchase-orders/{id}` | Admin, Manager | Fetch purchase order details & line items |
| `POST` | `/api/purchase-orders` | Admin, Manager | Create a new procurement purchase order |
| `PUT` | `/api/purchase-orders/{id}/receive` | Admin, Manager | Receive PO stock into inventory & record audit log |
| `PUT` | `/api/purchase-orders/{id}/cancel` | Admin, Manager | Cancel an unreceived purchase order |

#### Point of Sale (`/api/sales`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/sales` | Admin, Manager, Staff | Execute sale checkout with pre-sale stock deduction |
| `GET` | `/api/sales` | Admin, Manager, Staff | Search sales receipts by invoice or customer name |
| `GET` | `/api/sales/{id}` | Admin, Manager, Staff | Fetch receipt by primary ID |
| `GET` | `/api/sales/invoice/{invoiceNumber}` | Admin, Manager, Staff | Fetch receipt details by invoice number |

#### Stock Movement Audit (`/api/stock-movements`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/stock-movements` | Authenticated | Filter audit logs by `productId`, `type`, `startDate`, `endDate` |
| `GET` | `/api/stock-movements/recent` | Authenticated | Fetch the 50 most recent stock movements |
| `GET` | `/api/stock-movements/product/{id}`| Authenticated | Fetch full audit history for a single product |
| `POST` | `/api/stock-movements/adjust` | Admin, Manager | Record a manual cycle adjustment or damage loss |

#### Alerts & Recommendations (`/api/alerts`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/alerts/low-stock` | Admin, Manager | Retrieve list of low-stock products |
| `GET` | `/api/alerts/out-of-stock` | Admin, Manager | Retrieve list of out-of-stock products |
| `GET` | `/api/alerts/reorder-suggestions` | Admin, Manager | Retrieve calculated reorder recommendations |

#### Dashboard Analytics (`/api/dashboard`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/summary` | Admin, Manager | Retrieve high-level KPI metrics & valuations |
| `GET` | `/api/dashboard/charts` | Admin, Manager | Retrieve data points for Recharts visualizations |

#### User Management (`/api/users`)
| Method | Endpoint | Required Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/users` | Admin | Search and list system users |
| `GET` | `/api/users/{id}` | Admin | Fetch user profile details |
| `POST` | `/api/users` | Admin | Register new employee account |
| `PUT` | `/api/users/{id}` | Admin | Update user full name, email, or profile |
| `PATCH` | `/api/users/{id}/status` | Admin | Activate or deactivate employee login access |
| `PATCH` | `/api/users/{id}/role` | Admin | Change user role (`ADMIN`, `MANAGER`, `STAFF`) |

---

## 8. Frontend Design System, UI/UX & Component Architecture

### 8.1 Modern Dark-Mode & Glassmorphic UI Design
The frontend uses a modern, deep-slate dark palette (`#090d16` to `#1e293b`) with tailored sky-blue accents (`brand-500` = `#0284c7`).
* **Glassmorphism:** CSS backdrop blur filters (`backdrop-filter: blur(16px)`) with subtle semi-transparent borders (`rgba(255, 255, 255, 0.08)`) give cards and panels depth and focus.
* **Glow Effects:** Glowing box shadows (`glow-brand`) emphasize primary brand icons and call-to-action buttons.
* **Micro-interactions:** Smooth transition timings on hover, focus rings, custom scrollbars, and instant feedback states.

### 8.2 Component Hierarchy & Layout Structure
* `Layout.jsx`: Wraps all authenticated pages with a consistent dual-pane structure:
  - `Sidebar.jsx`: Fixed vertical navigation featuring collapse support, current path active indicators, role-filtered route links, and a persistent user profile badge with instant logout.
  - `Navbar.jsx`: Top navigation showing contextual breadcrumbs and quick status indicators.
* **Reusable UI Component Library:**
  - `Modal.jsx`: Accessible dialog component with backdrop blur, keyboard dismissal, and scroll lock.
  - `Badge.jsx`: Multi-variant status pill (green/emerald, red/rose, amber/orange, sky/blue, purple) for stock states and user roles.
  - `DashboardCard.jsx`: Metric card featuring trend badges, sub-descriptions, and icon highlights.
  - `ConfirmDialog.jsx`: Two-step modal for destructive actions (deletions, PO cancellations).
  - `LoadingSpinner.jsx`: Smooth SVG spinner with optional full-screen overlay.
  - `ProtectedRoute.jsx`: Authentication and role-authorization gateway for React Router routes.

### 8.3 State Management & Axios HTTP Interceptors
* **Context State (`AuthContext.jsx`):** Maintains global `user`, `token`, and `loading` states. Exposes helper method `hasRole(role)` for conditional UI rendering.
* **Axios Interceptors (`services/api.js`):**
  - **Request Interceptor:** Automatically pulls the JWT token from `localStorage` and injects `Authorization: Bearer <token>` into outgoing requests.
  - **Response Interceptor:** Automatically catches HTTP 401 Unauthorized errors, flushes expired tokens from `localStorage`, and safely redirects the user to `/login`.

### 8.4 Interactive Data Visualizations (Recharts)
`Dashboard.jsx` leverages Recharts to provide live visual analytics:
1. **7-Day Revenue Trend:** An `AreaChart` with gradient fill depicting day-over-day sales trajectory.
2. **Category Revenue Breakdown:** A `BarChart` comparing gross revenues generated across product categories.
3. **Inventory Health Distribution:** A `PieChart` (Donut) visualizing the ratio of Healthy vs Low-Stock vs Depleted inventory.
4. **Top Fast-Moving Products:** High-contrast progress indicators tracking units sold for top-selling SKUs.

---

## 9. Project Directory Structure

```plaintext
Adj_java/
├── .vscode/
│   └── settings.json                     # VS Code compilation & CSS lint settings
├── tools/
│   └── apache-maven-3.9.6/               # Bundled Apache Maven binary
├── context.md                            # Comprehensive Project Technical & Non-Technical Context
└── smartstock/
    ├── README.md                         # Quickstart & Viva overview
    ├── backend/                          # Spring Boot 3.2.3 Backend Application
    │   ├── mvnw.cmd                      # Windows wrapper targeting bundled Maven
    │   ├── pom.xml                       # Maven build descriptor & dependencies
    │   ├── schema.sql                    # MySQL 8 database creation script
    │   └── src/
    │       ├── main/
    │       │   ├── java/com/smartstock/
    │       │   │   ├── SmartStockApplication.java   # Spring Boot Application entry point
    │       │   │   ├── config/
    │       │   │   │   └── DataInitializer.java     # Automated seed data generator
    │       │   │   ├── controller/                  # REST API Controllers (10 controllers)
    │       │   │   ├── dto/                         # DTO Request & Response models
    │       │   │   ├── entity/                      # JPA Entities & Enums (13 classes)
    │       │   │   ├── exception/                   # Global exception handling & custom exceptions
    │       │   │   ├── mapper/                      # EntityMapper (Entity <-> DTO)
    │       │   │   ├── repository/                  # Spring Data JPA Repositories (7 interfaces)
    │       │   │   ├── security/                    # Spring Security 6 & JWT components (5 classes)
    │       │   │   └── service/                     # Service interfaces & implementations (10 services)
    │       │   └── resources/
    │       │       ├── application.properties       # Default H2, server & JWT configuration
    │       │       ├── application-mysql.properties # MySQL 8 profile configuration
    │       │       └── application-test.properties  # Test profile configuration
    │       └── test/java/com/smartstock/
    │           └── service/                         # JUnit 5 & Mockito test suite
    │               ├── AuthServiceTest.java
    │               ├── ProductServiceTest.java
    │               ├── PurchaseOrderServiceTest.java
    │               └── SaleServiceTest.java
    └── frontend/                         # React 18 + Vite 5 Single Page Application
        ├── package.json                  # Frontend scripts & dependencies
        ├── vite.config.js                # Vite build config & backend API proxy
        ├── tailwind.config.js            # Tailwind CSS color tokens & dark theme
        ├── postcss.config.js             # PostCSS plugins
        ├── index.html                    # Root HTML document
        └── src/
            ├── main.jsx                  # React DOM entry point
            ├── App.jsx                   # React Router routing & role guards
            ├── index.css                 # Base Tailwind imports & custom glassmorphism
            ├── components/               # Reusable UI components (8 components)
            ├── context/                  # AuthContext (JWT & user state)
            ├── layouts/                  # Master Layout wrapper
            ├── pages/                    # Application pages (11 screens)
            │   ├── Alerts.jsx            # Reorder alert center
            │   ├── Categories.jsx        # Category catalog management
            │   ├── Dashboard.jsx         # Executive KPI cards & Recharts
            │   ├── Login.jsx             # Authentication portal with demo auto-fill
            │   ├── Products.jsx          # Inventory catalog, filters & SKU modal
            │   ├── Profile.jsx           # Account view & active permission overview
            │   ├── PurchaseOrders.jsx    # PO creation, receipt, & cancellation
            │   ├── Sales.jsx             # POS terminal, cart & printable invoices
            │   ├── StockMovements.jsx    # Audit trail & manual adjustments
            │   ├── Suppliers.jsx         # Vendor management & PO history
            │   └── Users.jsx             # System administration & user roles
            └── services/
                └── api.js                # Axios client with JWT request/response interceptors
```

---

## 10. Setup, Execution & Configuration Guide

### 10.1 Prerequisites
* **Java Development Kit (JDK):** Version 17 or higher (tested on OpenJDK 17 and 25).
* **Node.js & npm:** Node.js v18.0.0+ and npm v9.0.0+.
* **Maven:** Bundled in `Adj_java/tools/apache-maven-3.9.6` (accessible via `mvnw.cmd`). External Maven is optional.

### 10.2 Running the Backend (Backend Setup & Execution)
1. Open PowerShell or Command Prompt and navigate to `smartstock/backend`:
   ```powershell
   cd "c:\Users\Astha Pandey\OneDrive\Desktop\Adj_java\smartstock\backend"
   ```
2. Launch the backend in **default H2 in-memory mode** using the bundled Maven wrapper:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(Or using a system-installed Maven: `mvn spring-boot:run`)*
3. The server starts up on **`http://localhost:8080`**.
4. The database is initialized and seeded with demo accounts (`admin`, `manager`, `staff`), categories, products, suppliers, purchase orders, and sales history. Note that H2 is in-memory, so data is reset when the server restarts.

### 10.3 Frontend Setup & Execution
1. Open a new terminal and navigate to `smartstock/frontend`:
   ```powershell
   cd "c:\Users\Astha Pandey\OneDrive\Desktop\Adj_java\smartstock\frontend"
   ```
2. Install npm dependencies (if not already installed):
   ```powershell
   npm install
   ```
3. Start the Vite development server:
   ```powershell
   npm run dev
   ```
4. Access the web application in your browser at:
   ```
   http://localhost:5173
   ```
   *(All requests to `/api/*` are automatically proxied by Vite to the Spring Boot backend on port 8080).*

### 10.4 Database Switch: H2 to Local MySQL 8 (and Switching Back)
To run SmartStock with a persistent local **MySQL 8** database:
1. **Install MySQL 8:**
   - Download and install **MySQL Community Server 8.x** and ensure the MySQL server is listening on `localhost:3306`.
2. **Create the Database:**
   - Execute `smartstock/backend/schema.sql`:
     ```powershell
     cd "c:\Users\Astha Pandey\OneDrive\Desktop\Adj_java\smartstock\backend"
     mysql -u root -p < schema.sql
     ```
   - *(Alternatively, the `mysql` profile URL includes `createDatabaseIfNotExist=true`, which creates `smartstock_db` automatically on first connection if permitted.)*
3. **Set Environment Variables (`DB_USERNAME` and `DB_PASSWORD`):**
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   ```
   *(Command Prompt equivalent: `set DB_USERNAME=root` and `set DB_PASSWORD=your_mysql_password`. If unset, `application-mysql.properties` defaults to `root` and an empty password.)*
4. **Start with the `mysql` Profile:**
   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```
   - Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates all 9 tables, constraints, and indexes.
   - `DataInitializer` checks `userRepository.count() > 0` so demo data is seeded once and never duplicated across restarts.
5. **Switch Back to H2 In-Memory Mode:**
   - Stop the backend and launch it without the `mysql` profile:
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - Spring Boot falls back to `application.properties` (H2 in-memory mode) with zero file edits required.

### 10.5 Running the Automated Test Suite
To execute the backend unit and integration test suite:
```powershell
cd "c:\Users\Astha Pandey\OneDrive\Desktop\Adj_java\smartstock\backend"
.\mvnw.cmd test -Dspring.profiles.active=test
```
The test suite validates:
* Login authentication and token generation (`AuthServiceTest`).
* Catalog product creation and uniqueness validation (`ProductServiceTest`).
* Purchase order creation and stock receipt transitions (`PurchaseOrderServiceTest`).
* Pre-sale stock sufficiency checks and transactional rollback upon insufficient quantity (`SaleServiceTest`).

---

## 11. Software Engineering Best Practices, Design Patterns & Academic Review

### 11.1 Applied Design Patterns
* **Layered Architecture Pattern:** Enforces strict horizontal separation: Controller (HTTP) $\to$ Service (Business Logic) $\to$ Repository (Data Access).
* **Data Transfer Object (DTO) Pattern:** Decouples domain entities from public APIs, preventing circular JSON serialization and securing internal database schemas.
* **Repository Pattern:** Abstracted via Spring Data JPA, separating object-oriented domain logic from low-level SQL queries.
* **Builder Pattern:** Implemented in domain entities (e.g. `Product.builder()`, `Sale.builder()`) and DTOs to ensure clean, immutable object creation.
* **Filter / Interceptor Pattern:** Utilized in both backend (`JwtAuthenticationFilter` in Spring Security filter chain) and frontend (Axios request/response interceptors).
* **Singleton Pattern:** Managed by the Spring IoC container for all `@Service`, `@Repository`, and `@Component` beans.

### 11.2 Concurrency & Transactional Integrity
* **ACID Transactions:** Core stock mutations are wrapped in `@Transactional`. This ensures that multi-entity updates (e.g. updating product stock + creating sale record + creating line items + creating stock movement audit logs) succeed completely or fail with zero side-effects.
* **Validation before Mutation:** Stock availability is checked for the entire cart before any product entity is modified, preventing race-condition deductions on partial carts.

### 11.3 Key Academic / Viva Technical Q&A

#### Q1: What makes SmartStock's stock deduction resilient against overselling?
> **Answer:** SmartStock implements pre-sale stock validation inside an atomic `@Transactional` method (`SaleServiceImpl.createSale`). Before mutating any database record, the service iterates over all items in the order and verifies that `product.getStockQuantity() >= requestedQuantity`. If any product has insufficient stock, an `InsufficientStockException` is thrown immediately. Because the exception is unchecked and the method is transactional, Spring's transaction manager triggers a complete database rollback—no stock is deducted, no sale is recorded, and no orphan audit entries are created.

#### Q2: How does stateless JWT authentication improve upon traditional HTTP sessions?
> **Answer:** In traditional session-based authentication, the server creates an in-memory session object and returns a `JSESSIONID` cookie. This introduces memory overhead on the server and hinders horizontal scalability across clusters because sessions must be synchronized or sticky. With JWT:
> 1. The backend issues a cryptographically signed token containing user claims.
> 2. The server stores zero session state in memory (`SessionCreationPolicy.STATELESS`).
> 3. Each request contains the token in the `Authorization: Bearer` header, which any backend node can independently verify using the shared HMAC secret key.

#### Q3: How does the application avoid circular reference errors during JSON serialization?
> **Answer:** Bidirectional JPA relationships (e.g., `@OneToMany` and `@ManyToOne` between `Sale` and `SaleItem`) cause standard Jackson serializers to loop infinitely between parent and child objects, throwing a `StackOverflowError`. SmartStock solves this using the **DTO Pattern**: entities are never directly serialized to the client. Instead, `EntityMapper` maps entity graphs into flat Data Transfer Objects (`SaleDto`, `SaleItemDto`) containing only explicit, non-circular primitive attributes and foreign keys.

#### Q4: Why is an immutable StockMovement audit trail necessary in inventory systems?
> **Answer:** In commercial inventory management, stock counts can change from multiple sources: vendor purchases, customer sales, physical damage, shrinkage, or customer returns. Merely updating the integer `stock_quantity` on a product destroys historical context. The `StockMovement` table acts as an immutable, append-only financial ledger that records the previous quantity, the new quantity, the exact change delta, the responsible user, and the supporting document reference (Invoice or PO number) for every event.

---

*Document compiled for the SmartStock platform codebase (`Adj_java/smartstock`).*
