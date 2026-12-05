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
3. Verify the database layer:
   ```bash
   mvn compile exec:java
   ```
   You should see the seed data and a CREATE / READ / UPDATE / DELETE cycle.
4. Connect **MySQL Workbench**: host `localhost`, port `3306`, user `medilink`, password `medilink123`.

Reset the database to the original seed data: `docker compose down -v && docker compose up -d`

> Port 3306 already in use (local MySQL installed)? Change `"3306:3306"` to `"3307:3306"` in
> `docker-compose.yml` and the port in `src/main/resources/db.properties`.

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
```

## OOP concepts used
- **Abstraction** – `Enterprise`, `Organization`, `Role`, `WorkRequest`, `BaseDAO`, `StockDAO`
- **Interfaces** – `GenericDAO<T>`, `Identifiable`, `TransactionWork<R>`
- **Inheritance** – every concrete enterprise, organization, role, request and DAO
- **Polymorphism** – each `WorkRequest` subclass defines its own legal status transitions;
  each `Role` defines which requests reach its inbox
- **Encapsulation** – private fields with validating setters
- **Design patterns** – Singleton (`DBConnection`), DAO, Factory, Template Method (`BaseDAO`)

## Screenshots
- `screenshots/app/` – every application screen
- `screenshots/db-crud/` – MySQL Workbench before/after each CRUD operation
