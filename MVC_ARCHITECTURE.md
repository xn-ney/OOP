# MVC Architecture — Inventory Management System

## Overview

This project follows the **Model-View-Controller (MVC)** architectural pattern to separate concerns between data, presentation, and user-input handling. Each layer has a single responsibility and communicates through clear boundaries.

```
User Input
    │
    ▼
┌──────────────────────────────────────────────────────────────┐
│                    CONTROLLER                                 │
│  inventory.controller/                                       │
│  └─ LoginController, MainController, ItemFormController,     │
│     ReportController                                         │
│                                                              │
│  Role: Interpret user actions, call Model, update View       │
└────────────────────────┬─────────────────────────────────────┘
                         │  calls
                         ▼
┌──────────────────────────────────────────────────────────────┐
│                       MODEL                                   │
│  inventory.model/                                            │
│  ├─ Item.java, User.java, Role.java      (domain objects)    │
│  ├─ ItemDAO.java, UserDAO.java           (data access)       │
│  ├─ Database.java                         (connection + DDL) │
│  ├─ ItemService.java, AuthService.java    (business logic)   │
│                                                              │
│  Role: Own all data, persistence, and business rules         │
└──────────────────────────────────────────────────────────────┘
                         │  notifies
                         ▼
┌──────────────────────────────────────────────────────────────┐
│                       VIEW                                    │
│  inventory.ui/                                               │
│  ├─ LoginView.java, MainView.java, ItemFormView.java         │
│  ├─ ReportView.java, UIUtil.java, IconFactory.java           │
│                                                              │
│  Role: Render UI, capture events, delegate to Controller     │
└──────────────────────────────────────────────────────────────┘
    │
    ▼
  User sees output
```

---

## Layer Responsibilities

### 1. Model (`inventory.model/`)

The Model is the **single source of truth** for the application. It contains:

| Class | Responsibility |
|-------|---------------|
| `Item` | Pure POJO — fields, getters, setters. No SQL, no UI. |
| `User` | Pure POJO — user identity and role. No persistence logic. |
| `Role` | Enum — `ADMIN` and `STAFF` roles. |
| `ItemDAO` | All SQL queries for items (CRUD + mapping). |
| `UserDAO` | SQL query for user lookup by username. |
| `Database` | SQLite connection singleton + schema initialization. |
| `ItemService` | Business logic — SKU generation, low-stock counting, total value calculation. |
| `AuthService` | Authentication — validates credentials against the data layer. |

The Model **never** imports or references any View or Controller class. It knows nothing about JavaFX, buttons, scenes, or stages.

### 2. View (`inventory.ui/`)

The View is the **pure presentation layer**. It contains:

| Class | Responsibility |
|-------|---------------|
| `LoginView` | Login form layout — text fields, buttons, error display. |
| `MainView` | Dashboard layout — stats cards, item table, toolbar, overlay system. |
| `ItemFormView` | Add/edit form layout — SKU, name, description, quantity, price, category fields. |
| `ReportView` | Report display — text area, export button. |
| `UIUtil` | Reusable alert dialogs (warning, error, info). |
| `IconFactory` | SVG icon generator + stage icon pixel art. |

The View **never** calls DAO, Service, or Database classes. It exposes controls (buttons, fields, labels) that the Controller wires up. It contains no business logic — only layout and styling.

### 3. Controller (`inventory.controller/`)

The Controller is the **orchestrator** between user input and the system:

| Class | Responsibility |
|-------|---------------|
| `LoginController` | Handles login button press → calls `AuthService` → navigates to dashboard or shows error. |
| `MainController` | Handles add/edit/delete/report/logout → calls `ItemService` → refreshes the table and stats. |
| `ItemFormController` | Handles form save → calls `ItemService.save()` → refreshes parent view. |
| `ReportController` | Loads all items via `ItemService` → builds report text → wires PDF export button. |

Controllers **never** contain SQL, JDBC, or database logic. They call Model services and update the View.

---

## Before vs After

### Before (Old OOP structure — flat, no separation)

```
inventory/
├─ Item.java        ← POJO + static findAll()/insert()/update()/delete() + map()
├─ User.java        ← POJO + static findByUsername()
├─ Database.java    ← connection + schema
├─ LoginController  ← called User.findByUsername() directly
├─ MainController   ← called Item.findAll()/delete() directly
├─ ItemFormController ← called Item.insert()/update() directly
└─ ReportController ← called Item.findAll() directly
```

**Problems:**
- `Item.java` violated Single Responsibility — it was a POJO, a DAO, and a mapper all in one.
- Controllers bypassed all abstraction and talked directly to SQL through static methods.
- Changing the database library would require touching every file.
- Business logic (stats, SKU generation) was duplicated inline in controllers.

### After (MVC)

```
inventory.model/     Model       ← domain objects + DAOs + services
inventory.ui/        View        ← pure presentation
inventory.controller/ Controller ← orchestrates input
```

**Benefits:**
- **Testability** — Each layer can be tested in isolation. Mock `ItemDAO` to test `ItemService`.
- **Maintainability** — Changing from SQLite to PostgreSQL only touches `inventory.model.Database` and `*DAO` classes. Views and controllers remain untouched.
- **Separation of concerns** — A developer can work on the login screen without ever touching authentication logic or database queries.
- **Reusability** — `ItemService` can be called from a REST controller, a CLI tool, or a batch job without changing a single line.

---

## Data Flow Example

When a user clicks **"Add Item" → fills the form → clicks "Save"** :

```
1. MainView          button click event fires
       │
2. MainController    handleAdd() creates ItemFormController
       │
3. ItemFormView      renders overlay form, user fills fields
       │
4. ItemFormController calls ItemService.save(item)
       │
5. ItemService       calls ItemDAO.insert(item)
       │
6. ItemDAO           executes INSERT INTO items (...) VALUES (...)
       │
7. ItemService       returns (void)
       │
8. ItemFormController calls onSaved.run()
       │
9. MainController    refreshItems() → calls ItemService.findAll()
       │
10. MainView         table updates, stats recalculate
```

At no point does the View or Controller touch `Connection`, `PreparedStatement`, or SQL strings. All database interaction is encapsulated in the Model layer.
