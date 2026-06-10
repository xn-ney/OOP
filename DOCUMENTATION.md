# Inventory Management System — OOP

A JavaFX-based desktop inventory management application with role-based access control, SQLite persistence, and JasperReports PDF export. Built with a clean **Model-View-Controller (MVC)** architecture in Eclipse IDE.

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Architecture Overview](#architecture-overview)
3. [Project Structure](#project-structure)
4. [Layer-by-Layer Breakdown](#layer-by-layer-breakdown)
5. [Database Schema](#database-schema)
6. [Authentication & Authorization](#authentication--authorization)
7. [Reporting System](#reporting-system)
8. [Theming System](#theming-system)
9. [Data Flow](#data-flow)
10. [Setup & Running](#setup--running)
11. [Dependencies](#dependencies)

---

## Tech Stack

```mermaid
mindmap
  root((OOP Inventory))
    Language
      Java 21
    UI Framework
      JavaFX 21
      CSS3 Theming
    Database
      SQLite 3.53
      JDBC
    Reporting
      JasperReports 7.0.6
      Programmatic JasperDesign API
      PDF export
    Build
      Maven
      Eclipse IDE
    Architecture
      MVC Pattern
      Layered Architecture
```

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Language runtime |
| JavaFX | 21 | Desktop GUI framework |
| SQLite (via `sqlite-jdbc`) | 3.53.1.0 | Embedded database |
| JasperReports | 7.0.6 | PDF report generation |
| Apache Maven | — | Build & dependency management |
| Eclipse IDE | — | Development environment |

---

## Architecture Overview

The application follows a strict **5-layer MVC architecture**:

```mermaid
flowchart TB
    subgraph "Presentation Layer (inventory.ui)"
        LoginView
        MainView
        ItemFormView
        ReportView
        UIUtil
    end

    subgraph "Controller Layer (inventory.controller)"
        LoginController
        MainController
        ItemFormController
        ReportController
    end

    subgraph "Service Layer (inventory.service)"
        AuthService
        InventoryService
    end

    subgraph "Data Access Layer (inventory.dao)"
        Database
        ItemDAO
        UserDAO
    end

    subgraph "Model Layer (inventory.model)"
        Item
        User((User))
        Role((Role))
    end

    subgraph "Reporting (inventory.report)"
        ReportManager
    end

    subgraph "Design / Theme (inventory.design)"
        ThemeManager
        base_css[base.css]
        light_css[light.css]
        dark_css[dark.css]
    end

    LoginView --> LoginController
    MainView --> MainController
    ItemFormView --> ItemFormController
    ReportView --> ReportController

    LoginController --> AuthService
    MainController --> AuthService
    MainController --> InventoryService
    ItemFormController --> InventoryService
    ReportController --> InventoryService
    ReportController --> ReportManager

    AuthService --> UserDAO
    InventoryService --> ItemDAO

    UserDAO --> Database
    ItemDAO --> Database

    Database --> Item
    Database --> User

    User --> Role

    ReportManager --> Item
    ReportManager -.-> jrxml_backup[(inventory_report.jrxml<br/>backup only)]

    ThemeManager -.-> LoginView
    ThemeManager -.-> MainView
```

### Key Architectural Decisions

- **Single-window UI**: Login and Main scenes share one JavaFX `Stage`; forms and reports use inline overlay panels instead of separate dialog windows.
- **Singleton services**: `AuthService` holds the current user session; `Database` uses a singleton connection manager.
- **Lazy report compilation**: Programmatic `JasperDesign` is built once on first use and cached.
- **CSS variable theming**: Light/dark themes use looked-up CSS custom properties (`-fx-primary`, `-fx-surface`, etc.) swapped at runtime.

---

## Project Structure

```
OOP/
├── .classpath                     # Eclipse classpath config
├── .project                      # Eclipse project config
├── pom.xml                       # Maven build file
├── run.bat                       # Standalone launcher script
├── javafx_wrapper.bat            # JavaFX module wrapper
├── InventoryApp.launch           # Eclipse launch config
├── InventoryApp_Fixed.launch     # Eclipse launch config (fixed module path)
├── inventory.db                  # SQLite database (auto-created)
│
├── .settings/                    # Eclipse settings
├── lib/                          # External JARs (37 files)
│
├── reports/
│   └── inventory_report.jrxml    # JRXML backup (no longer actively used)
│
└── src/
    └── inventory/
        ├── App.java              # Application entry point
        ├── ModuleDiag.java       # Module system diagnostics
        ├── ModuleDiag2.java      # Classpath diagnostics
        │
        ├── controller/
        │   ├── LoginController.java
        │   ├── MainController.java
        │   ├── ItemFormController.java
        │   └── ReportController.java
        │
        ├── dao/
        │   ├── Database.java     # SQLite connection + schema init
        │   ├── ItemDAO.java      # Items CRUD
        │   └── UserDAO.java      # User queries
        │
        ├── design/
        │   ├── ThemeManager.java # Light/dark theme switcher
        │   ├── base.css          # Shared component styles
        │   ├── light.css         # Light theme variables
        │   └── dark.css          # Dark theme variables
        │
        ├── model/
        │   ├── Item.java         # Inventory item POJO
        │   ├── User.java         # User POJO
        │   └── Role.java         # ADMIN / STAFF enum
        │
        ├── report/
        │   └── ReportManager.java # JasperReports + AWT print
        │
        ├── service/
        │   ├── AuthService.java  # Login/logout + role checks
        │   └── InventoryService.java # Business logic facade
        │
        └── ui/
            ├── LoginView.java    # Login screen
            ├── MainView.java     # Dashboard + overlay system
            ├── ItemFormView.java # Add/edit form (overlay panel)
            ├── ReportView.java   # Report display (overlay panel)
            └── UIUtil.java       # Alert dialog helpers
```

---

## Layer-by-Layer Breakdown

### 1. Model Layer (`inventory.model`)

Plain Old Java Objects (POJOs) representing domain entities.

```mermaid
classDiagram
    class Item {
        -int id
        -String sku
        -String name
        -String description
        -int quantity
        -double price
        -String category
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +getId() int
        +setId(int)
        +getSku() String
        +setSku(String)
        +getName() String
        +setName(String)
        +getDescription() String
        +getQuantity() int
        +getPrice() double
        +getCategory() String
    }

    class User {
        -int id
        -String username
        -String password
        -Role role
        +getUsername() String
        +getRole() Role
        +isAdmin() boolean
    }

    class Role {
        <<enumeration>>
        ADMIN
        STAFF
    }

    User --> Role
```

### 2. Data Access Layer (`inventory.dao`)

```mermaid
classDiagram
    class Database {
        -String URL
        -static Database instance
        +static getInstance() Database
        +getConnection() Connection
        +initSchema()
    }

    class ItemDAO {
        +findAll() List~Item~
        +findById(int) Item
        +findBySku(String) Item
        +findMaxSku() String
        +insert(Item)
        +update(Item)
        +delete(int)
    }

    class UserDAO {
        +findByUsername(String) User
    }

    ItemDAO --> Database : uses
    UserDAO --> Database : uses
```

`Database.java` uses a **thread-safe singleton** pattern:
```java
private static Database instance;
public static synchronized Database getInstance() {
    if (instance == null) instance = new Database();
    return instance;
}
```

Schema initialization runs on every connection and uses `CREATE TABLE IF NOT EXISTS` with `INSERT OR IGNORE` for seed data, making it safe for repeated runs.

### 3. Service Layer (`inventory.service`)

```mermaid
classDiagram
    class AuthService {
        -UserDAO userDAO
        -User currentUser
        +login(String, String) boolean
        +logout()
        +isAdmin() boolean
        +isLoggedIn() boolean
        +getCurrentUsername() String
        +getCurrentRole() Role
    }

    class InventoryService {
        -ItemDAO itemDAO
        +getAllItems() List~Item~
        +getItem(int) Item
        +isSkuTaken(String) boolean
        +generateNextSku() String
        +addItem(Item)
        +updateItem(Item)
        +deleteItem(int)
    }

    AuthService --> UserDAO
    InventoryService --> ItemDAO
```

`AuthService` maintains the active user session in memory. On login success, the `User` object (with role) is stored and accessible throughout the application via `getCurrentUsername()` and `getCurrentRole()`. On logout, `currentUser` is set to `null`.

### 4. Controller Layer (`inventory.controller`)

Controllers wire views to services. Each controller handles user interactions, coordinates data flow, and enforces business rules.

| Controller | Responsibilities |
|---|---|
| `LoginController` | Validates credentials, navigates to Main or shows error |
| `MainController` | Loads table data, computes stats, enforces role visibility, orchestrates CRUD and report overlays |
| `ItemFormController` | Manages add/edit form lifecycle, auto-fills next SKU, validates category & description, saves via service |
| `ReportController` | Builds report text, wires print and PDF export buttons |

### 5. Presentation Layer (`inventory.ui`)

All views are JavaFX layouts built programmatically (no FXML). The UI uses a **right-slide overlay panel** system for forms and reports instead of separate dialog windows.

```mermaid
flowchart LR
    subgraph "Single Stage"
        Scene["Scene (StackPane root)"]
        subgraph "Login Scene"
            LS[LoginView]
        end
        subgraph "Main Scene"
            MV[MainView]

            subgraph "Main Content"
                Header[Header: Brand + Switch Theme + Logout]
                Stats[Stats Cards]
                Toolbar[Action Buttons]
                Table[Item Table]
                Status[Status Bar]
            end

            subgraph "Overlay Layer"
                Backdrop[(Backdrop<br/>click to close)]
                Panel[Overlay Panel<br/>480px width]
            end

            MainContent --> Header
            MainContent --> Stats
            MainContent --> Table
            MainContent --> Toolbar
            MainContent --> Status

            Overlay --> Backdrop
            Overlay --> Panel
            Panel --> ItemFormView
            Panel --> ReportView
        end

        Scene --> LS
        Scene --> MV
    end
```

**Overlay flow:**
1. User clicks "Add Item" → `MainView.showOverlay(formContent)` → backdrop fades in, panel slides from right
2. User fills form and clicks Save → overlay closes via `MainView.hideOverlay()`
3. User clicks backdrop or Cancel → overlay closes

---

## Database Schema

### Entity-Relationship Diagram

```mermaid
erDiagram
    users ||--o{ items : manages
    users {
        int id PK
        string username UK
        string password
        string role "ADMIN | STAFF"
    }
    items {
        int id PK
        string sku UK
        string name
        string description
        int quantity
        real price
        string category
        timestamp created_at
        timestamp updated_at
    }
```

### `users` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `username` | TEXT | UNIQUE NOT NULL |
| `password` | TEXT | NOT NULL |
| `role` | TEXT | NOT NULL, CHECK(role IN ('ADMIN','STAFF')) |

### `items` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `sku` | TEXT | UNIQUE NOT NULL |
| `name` | TEXT | NOT NULL |
| `description` | TEXT | nullable |
| `quantity` | INTEGER | NOT NULL DEFAULT 0 |
| `price` | REAL | NOT NULL DEFAULT 0.0 |
| `category` | TEXT | nullable |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

### Seed Data

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | `ADMIN` |
| `staff` | `staff123` | `STAFF` |

---

## Authentication & Authorization

### Login Flow

```mermaid
sequenceDiagram
    actor User
    participant LoginView
    participant LoginController
    participant AuthService
    participant UserDAO
    participant Database

    User->>LoginView: Enter credentials
    LoginView->>LoginController: Click Sign In
    LoginController->>AuthService: login(username, password)
    AuthService->>UserDAO: findByUsername(username)
    UserDAO->>Database: SELECT * FROM users WHERE username = ?
    Database-->>UserDAO: ResultSet
    UserDAO-->>AuthService: User object
    AuthService->>AuthService: compare passwords
    alt Success
        AuthService->>AuthService: set currentUser
        AuthService-->>LoginController: true
        LoginController->>MainController: show()
        MainController->>MainView: render dashboard
        MainController->>AuthService: isAdmin()?
        alt Admin
            MainController->>MainView: show Add/Edit/Delete buttons
        else Staff
            MainController->>MainView: hide Add/Edit/Delete buttons
        end
    else Failure
        AuthService-->>LoginController: false
        LoginController->>LoginView: show error
    end
```

### Role Enforcement

| Feature | ADMIN | STAFF |
|---|---|---|
| View inventory table | ✓ | ✓ |
| View reports | ✓ | ✓ |
| Add items | ✓ | ✗ (button hidden) |
| Edit items | ✓ | ✗ (button hidden) |
| Delete items | ✓ | ✗ (button hidden) |
| Print reports | ✓ | ✓ |
| Export PDF | ✓ | ✓ |

---

## Reporting System

### Report Generation Flow

```mermaid
sequenceDiagram
    actor User
    participant MainView
    participant MainController
    participant ReportController
    participant InventoryService
    participant ItemDAO
    participant ReportView
    participant ReportManager
    participant JasperReports

    User->>MainView: Click "Inventory Report"
    MainView->>MainController: handleReport()
    MainController->>ReportController: show(showOverlay, hideOverlay)
    ReportController->>InventoryService: getAllItems()
    InventoryService->>ItemDAO: findAll()
    ItemDAO-->>InventoryService: List<Item>
    InventoryService-->>ReportController: List<Item>
    ReportController->>ReportController: build text report
    ReportController->>ReportView: new ReportView(hideOverlay)
    ReportController->>ReportView: setReportText(text)
    ReportController->>MainView: showOverlay(reportContent)

    alt User clicks "Print Report"
        User->>ReportView: Click Print
        ReportView->>ReportController: printBtn action
        ReportController->>ReportManager: printReport(text)
        ReportManager->>System: PrinterJob.printDialog()
        ReportManager->>System: Printable.render()
    end

    alt User clicks "Export PDF"
        User->>ReportView: Click Export PDF
        ReportView->>ReportController: pdfBtn action
        ReportController->>ReportManager: exportToPdf(items)
        ReportManager->>JasperReports: compileReport(buildDesign())
        ReportManager->>JasperReports: fillReport(report, params, data)
        ReportManager->>JasperReports: exportReportToPdfFile(pdfPath)
        JasperReports-->>ReportManager: PDF file
        ReportManager-->>ReportController: file path
        ReportController->>UIUtil: showInfo("Report exported to...")
    end
```

### Programmatic JasperDesign API (`inventory.report.ReportManager`)

The original JRXML template (`reports/inventory_report.jrxml`) was **abandoned** due to a Jackson XML deserialization incompatibility in JasperReports 7.0.6: `JacksonReportLoader.loadReport()` throws `UnrecognizedPropertyException` when parsing `<band>` wrapper elements. The report is now built entirely in code using the `JasperDesign` API.

#### Layout

| Attribute | Value |
|---|---|
| Page | Letter Portrait (612 × 792) |
| Orientation | Portrait |
| Margins | 20px all sides |
| Column width | 572px |
| Language | Java |

#### Report Structure

```mermaid
flowchart LR
    subgraph "JasperDesign"
        Title[Title Band<br/>50px]
        ColHead[Column Header Band<br/>20px]
        Detail[Detail Section<br/>20px per row]
        Summary[Summary Band<br/>40px]
    end

    Title --> TitleText["ReportTitle (centered, 18pt)<br/>GeneratedBy (right, 10pt)"]
    ColHead --> StaticText["SKU | Name | Category | Qty | Price (10pt)"]
    Detail --> Fields["$F{sku} | $F{name} | $F{category} | $F{quantity} | $F{price}"]
    Summary --> Totals["Total Items / Total Quantity / Total Value (12pt, centered)"]
```

**Bands:**
- **Title** (50px): Centered report title (`$P{ReportTitle}`, 18pt) + right-aligned "Generated by: $P{GeneratedBy}" (10pt)
- **Column Header** (20px): `JRDesignStaticText` labels — SKU, Name, Category, Qty (right-aligned), Price (right-aligned) — 10pt
- **Detail Section**: Single `JRDesignBand` (20px) added via `((JRDesignSection) design.getDetailSection()).getBandsList().add(band)` — fields: `$F{sku}`, `$F{name}`, `$F{category}`, formatted qty and price
- **Summary** (40px): Centered "Total Items: N | Total Quantity: N | Total Value: $X.XX" (12pt)

**Fields:**

| Field | Type | Source |
|---|---|---|
| `sku` | `String` | `item.getSku()` |
| `name` | `String` | `item.getName()` |
| `quantity` | `Integer` | `item.getQuantity()` |
| `price` | `Double` | `item.getPrice()` |
| `category` | `String` | `item.getCategory()` |

**Parameters:**

| Parameter | Type | Description |
|---|---|---|
| `ReportTitle` | `String` | Report title |
| `TotalItems` | `Integer` | Total item count |
| `TotalQuantity` | `Integer` | Sum of all quantities |
| `TotalValue` | `Double` | Sum of (qty × price) |
| `GeneratedBy` | `String` | Current username (from `System.getProperty("user.name")`) |

#### Key API Usage

| Class | Role |
|---|---|
| `JasperDesign` | Top-level report definition |
| `JRDesignBand` | A single row/band within a section |
| `JRDesignSection` | Container for detail bands (use `getBandsList()` to add bands) |
| `JRDesignStaticText` | Fixed text label |
| `JRDesignTextField` | Dynamic text field with expression |
| `JRDesignExpression` | Expression string (e.g. `"$F{sku}"`, `"$P{ReportTitle}"`) |
| `JRDesignParameter` | Report parameter |
| `JRDesignField` | Data-source field |
| `JRBeanCollectionDataSource` | List-of-maps data source |

#### Why Not JRXML

- JasperReports 7.0.6 ships with Jackson XML parser that cannot deserialize `<band>` elements inside `<detail>`/`<title>`/etc.
- Error: `UnrecognizedPropertyException: Unrecognized field "band" (class JRDesignBand)`
- Fixing via XML annotations or a custom serializer would require modifying library JARs
- The programmatic `JasperDesign` API bypasses XML parsing entirely and is more type-safe

### Text Report (Inline)

A monospaced text report is also generated and displayed directly in the overlay panel's `TextArea`. This same text is used for the AWT-based print function (via `PrinterJob`).

---

## Theming System

```mermaid
flowchart LR
    subgraph "ThemeManager (Singleton)"
        Register[registerScene(Scene)]
        Apply[setTheme(name)]
        scenes[(Set~Scene~)]
    end

    subgraph "Stylesheets"
        base[base.css<br/>shared styles]
        light[light.css<br/>light variables]
        dark[dark.css<br/>dark variables]
    end

    subgraph "CSS Variables"
        var1[-fx-background]
        var2[-fx-surface]
        var3[-fx-primary]
        var4[-fx-text]
        var5[-fx-muted]
        var6[-fx-border]
        var7[-fx-danger]
        var8[-fx-success]
    end

    Apply --> base
    Apply --> light
    Apply --> dark

    base --> var1
    base --> var2
    base --> var3

    Register --> scenes
    Apply --> scenes
```

- `ThemeManager` is a singleton that tracks all registered `Scene` objects
- On theme switch, it clears the scene's stylesheet list then re-adds `base.css` + the theme-specific CSS
- All component styling uses looked-up variables (e.g., `-fx-background-color: -fx-surface`) so switching themes instantly updates the entire UI

### Color Palette

| Role | Light Mode | Dark Mode |
|---|---|---|
| Background | `#F5F5F5` | `#000000` |
| Surface | `#FFFFFF` | `#0D0D0D` |
| Surface Alt | `#EBEBEB` | `#1A1A1A` |
| Text | `#1A1A1A` | `#FFFFFF` |
| Muted | `#757575` | `#CCCCCC` |
| Border | `#CCCCCC` | `#555555` |
| Primary | `#404040` | `#FFFFFF` |
| Danger | `#D32F2F` | `#D32F2F` |
| Success | `#388E3C` | `#388E3C` |
| Warning | `#F57C00` | `#F57C00` |

---

## Data Flow

### Full CRUD Sequence (Add Item)

```mermaid
sequenceDiagram
    actor Admin
    participant MainView
    participant MainController
    participant ItemFormController
    participant ItemFormView
    participant InventoryService
    participant ItemDAO
    participant Database

    Admin->>MainView: Click "Add Item"
    MainView->>MainController: handleAdd()
    MainController->>ItemFormController: new(null, service, refresh)
    MainController->>ItemFormController: show(showOverlay, hideOverlay)
    ItemFormController->>ItemFormView: new(null, onSave, onClose)
    ItemFormController->>InventoryService: generateNextSku()
    InventoryService-->>ItemFormController: "SKU-001"
    ItemFormController->>ItemFormView: setInitialSku(nextSku)
    ItemFormController->>MainView: showOverlay(formContent)
    Admin->>ItemFormView: Fill form fields
    Admin->>ItemFormView: Click Save
    ItemFormView->>ItemFormView: validate()
    alt Validation fails
        ItemFormView->>ItemFormView: show error label
    else Validation passes
        ItemFormView->>ItemFormController: onSave.accept(formData)
        ItemFormController->>InventoryService: addItem(item)
        InventoryService->>ItemDAO: insert(item)
        ItemDAO->>Database: INSERT INTO items ...
        ItemFormController->>MainController: onSaved.run()
        MainController->>MainView: refreshItems()
        MainController->>MainView: hideOverlay()
    end
```

---

## Setup & Running

### Prerequisites

- **Java 21 JDK** (or later)
- **Eclipse IDE** (2024-03 or later recommended)
- **Maven** (optional, for dependency management)

### Eclipse Setup

1. **Import the project:**
   - `File → Import → General → Existing Projects into Workspace`
   - Select `C:\Users\lopez\eclipse-workspace\OOP`
   - Ensure the `lib/` directory is on the classpath (`.classpath` is pre-configured)

2. **Launch configuration:**
   - Use `InventoryApp_Fixed.launch` (includes `--module-path` for JavaFX modules)
   - Working directory: `${workspace_loc:/OOP}`

### Command Line

```bash
# Using the provided batch script:
run.bat

# Manual:
java --module-path lib --add-modules javafx.controls,javafx.fxml \
     -cp bin;lib/* inventory.App
```

### Default Accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Staff | `staff` | `staff123` |

---

## Usage Guide

### Login Screen

- Split-panel layout: brand panel (left) + login card (right)
- Enter username/password and click **Sign In**
- Demo credentials shown below the form

### Dashboard

- **Stats cards**: Total Items, Low Stock (< 10 units), Categories, Total Value
- **Item table**: Sortable columns for SKU, Name, Description (shows "N/A" if empty), Qty, Price, Category
- **Toolbar**: Add Item, Edit Item, Delete Item, Inventory Report
- **Header buttons**: Switch Theme (toggles light/dark), Logout (returns to login)

### Managing Items

1. Click **Add Item** → overlay panel slides in from the right, SKU field auto-fills with next available ID (e.g. `SKU-001`)
2. Fill in Name, Description, Quantity, Price, and Category; SKU is pre-filled but editable for new items
3. Category is **required** — empty category shows validation error
4. Description left empty appears as "N/A" in the dashboard table
5. Click **Save** → panel closes, table refreshes
6. To edit: select a row → click **Edit Item** → pre-filled overlay opens (SKU is read-only)
7. To delete: select a row → click **Delete Item** → confirmation → removes item

### Reports

1. Click **Inventory Report** → overlay opens with formatted report
2. **Print Report** → OS print dialog → prints monospaced text report
3. **Export PDF** → generates PDF via JasperReports → success dialog with file path

### Theme Switching

- Click **Switch Theme** button in the header (toggles between light and dark), or use the menu bar items
- Instant switch across the entire UI via CSS variable swap

---

## Dependencies

### Maven Dependencies (`pom.xml`)

| GroupId | ArtifactId | Version | Scope |
|---|---|---|---|
| `org.xerial` | `sqlite-jdbc` | 3.53.1.0 | compile |
| `net.sf.jasperreports` | `jasperreports` | 7.0.6 | compile |

### Runtime Libraries (`lib/` — 37 JARs)

| Category | Libraries |
|---|---|
| **JavaFX** | `javafx.base`, `javafx.controls`, `javafx.fxml`, `javafx.graphics`, `javafx.media`, `javafx.swing`, `javafx.web` |
| **Database** | `sqlite-jdbc-3.53.1.0` |
| **Reporting** | `jasperreports-7.0.6`, `jasperreports-pdf-7.0.6`, `openpdf-1.3.43` |
| **Apache Commons** | `commons-beanutils2`, `commons-collections4`, `commons-io`, `commons-lang3`, `commons-logging` |
| **Jackson** | `jackson-annotations`, `jackson-core`, `jackson-databind`, `jackson-dataformat-xml` |
| **XML** | `stax2-api`, `woodstox-core`, `xml-apis-ext`, `xmlgraphics-commons` |
| **Batik (SVG)** | 14 Batik JARs v1.19 |
| **Other** | `ecj-3.33.0` (expression compiler), `xmpcore-6.1.11` (PDF metadata) |

---

## License

Academic project — OOP Course.
