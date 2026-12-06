# MediLink – Pharmacy & Supplier Restocking Platform

A Java Swing + MySQL application that connects a **pharmacy** and a **medicine supplier**
so restock orders are requested, approved, fulfilled, shipped and received through
tracked work requests, with inventory updated automatically.

## Problem
Pharmacies often run out of essential medicines because restocking happens over phone
calls and email. Orders get lost, nobody knows delivery status, and patients are turned
away. MediLink gives both enterprises one shared, auditable workflow.

## Enterprises, organizations and roles
| Enterprise | Organization | Role | Type |
|---|---|---|---|
| — (ecosystem) | — | System Admin | Admin |
| CityCare Pharmacy | Management | Pharmacy Admin | Admin |
| CityCare Pharmacy | Dispensary | Pharmacist | Normal |
| MedSupply Distributors | Order Desk | Supplier Admin | Admin |
| MedSupply Distributors | Warehouse | Warehouse Staff | Normal |

## Work request flow
1. **Purchase Approval** – Pharmacist → Pharmacy Admin (internal)
2. **Restock Order** – Pharmacy Admin → Supplier Admin (**cross-enterprise**)
3. **Fulfillment** – Supplier Admin → Warehouse Staff (internal)
4. **Delivery Confirmation** – Warehouse Staff → Pharmacist (**cross-enterprise**)

## Tech stack
Java 17 · Swing (FlatLaf) · MySQL 8 in Docker · JDBC (mysql-connector-j) · Maven

## Setup
1. Install **Docker Desktop**, **JDK 17+** and **Maven** (or use IntelliJ/NetBeans, which bundle Maven).
2. Start the database (creates the schema and seed data automatically):
   ```bash
   docker compose up -d
   ```
3. Run the app: open the project in NetBeans and click **Run Project** (or run `mvn compile exec:java`).
4. Optional database check: right-click `DatabaseSmokeTest.java` and choose **Run File**.
   It prints the seed data and performs a CREATE / READ / UPDATE / DELETE cycle.
5. Connect **MySQL Workbench**: host `localhost`, port `3307`, user `medilink`, password `medilink123`.

Reset the database to the original seed data: `docker compose down -v && docker compose up -d`

> MySQL runs on port **3307** so it doesn't clash with a locally installed MySQL on 3306.
> To use another port, change the first number in `docker-compose.yml` (`"3307:3306"`)
> and the port in `src/main/resources/db.properties`.

## Demo accounts (password for all: `Pass@123`)
| Username | Role |
|---|---|
| sysadmin | System Admin |
| pharmadmin | Pharmacy Admin |
| supadmin | Supplier Admin |
| pharmacist | Pharmacist |
| warehouse | Warehouse Staff |

## Project structure
```
database/init.sql          schema + seed data
src/main/java/com/medilink/
  db/                      DBConnection (Singleton), TransactionWork
  dao/                     GenericDAO interface, BaseDAO, one DAO per table
  model/                   Identifiable, Network, UserAccount, Medicine, StockItem
  model/enums/             RoleType, EnterpriseType, OrganizationType, Status, RequestType
  model/enterprise/        Enterprise (abstract) + Pharmacy/Supplier + factory
  model/organization/      Organization (abstract) + 4 subclasses + factory
  model/role/              Role (abstract) + 5 roles + factory
  model/workrequest/       WorkRequest (abstract) + 4 request types + factory
  util/                    PasswordUtil, Validator, ValidationException
  ui/                      MediLinkApp (main), LoginFrame, MainFrame, Theme, UIUtil, UserSession
  ui/components/           SidebarWorkArea, CrudTablePanel, FormDialog, StatCard
  ui/sysadmin/             System Admin work area: overview, networks, enterprises, admins
```

## OOP concepts used
- **Abstraction** – `Enterprise`, `Organization`, `Role`, `WorkRequest`, `BaseDAO`, `StockDAO`
- **Interfaces** – `GenericDAO<T>`, `Identifiable`, `TransactionWork<R>`
- **Inheritance** – every concrete enterprise, organization, role, request and DAO
- **Polymorphism** – each `Role` builds its own screen via `createWorkArea()`; each
  `WorkRequest` subclass defines its own legal status transitions
- **Encapsulation** – private fields with validating setters
- **Design patterns** – Singleton (`DBConnection`), DAO, Factory, Template Method
  (`BaseDAO`, `CrudTablePanel`)

## Screenshots
- `screenshots/app/` – every application screen
- `screenshots/db-crud/` – MySQL Workbench before/after each CRUD operation
