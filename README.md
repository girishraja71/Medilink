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
  ui/pharmacy/             Pharmacist and Pharmacy Admin work areas, pharmacy stock
  ui/supplier/             Supplier Admin and Warehouse work areas, catalog, warehouse stock
  ui/workflow/             Request inboxes, order tracker, order history timeline
  service/                 WorkflowService: the 4-step restock workflow, with transactions
```

## Demo walkthrough (one order end to end)
1. **pharmacist** – Stock: select a low (amber) item, click **Request restock**.
2. **pharmadmin** – Approvals: select it, click **Approve and order** (goes to the supplier).
3. **supadmin** – Incoming orders: click **Accept and send to warehouse**.
4. **warehouse** – Fulfillment queue: **Start packing**, then **Mark shipped** (warehouse stock drops).
5. **pharmacist** – Deliveries: **Confirm receipt** (pharmacy stock rises). Any user can open
   **View history** to see the full timeline.

## OOP concepts used
- **Abstraction** – `Enterprise`, `Organization`, `Role`, `WorkRequest`, `BaseDAO`, `StockDAO`
- **Interfaces** – `GenericDAO<T>`, `Identifiable`, `TransactionWork<R>`
- **Inheritance** – every concrete enterprise, organization, role, request and DAO
- **Polymorphism** – each `Role` builds its own screen via `createWorkArea()`; each
  `WorkRequest` subclass defines its own legal status transitions; `StockPanel` is shared by
  the pharmacy and the warehouse, each adding its own actions
- **Encapsulation** – private fields with validating setters
- **Design patterns** – Singleton (`DBConnection`), DAO, Factory, Template Method
  (`BaseDAO`, `CrudTablePanel`)

## Diagrams

### Class diagram
Shows the model layer (Network → Enterprise → Organization → UserAccount → Role, the four
`WorkRequest` types, `Medicine`, `StockItem`), the `WorkflowService`, and the DAO / database
layer, with inheritance, interface realization, composition, aggregation, associations
(names, role names and multiplicities) and the Singleton and Factory classes.

![Class diagram](docs/docs/Medilink%20class%20diagram%20new%202.png)

### Use case diagram
Shows the five actors (all generalize `User`, who can log in), the use cases of each
enterprise, the `<<include>>` and `<<extend>>` relationships, and the four work requests
(WR1 to WR4), two of which cross from one enterprise to the other.

![Use case diagram](docs/docs/medilink%20use%20case%20diagram%20new%202.png)

## Screenshots

### Application screens

**Login**

![Login](screenshots/app/medilink%202.png)

**System Admin – Ecosystem overview**

![System Admin – Ecosystem overview](screenshots/app/medilink%201.png)

**System Admin – Networks**

![System Admin – Networks](screenshots/app/medilink%20app%20screenshot%203.png)

**System Admin – Enterprises**

![System Admin – Enterprises](screenshots/app/medilink%20app%20screenshot%204.png)

**System Admin – Enterprise admins**

![System Admin – Enterprise admins](screenshots/app/medilink%20app%20screenshot%205.png)

**System Admin – Add enterprise admin form**

![System Admin – Add enterprise admin form](screenshots/app/medilink%20app%20screenshot%206.png)

**Pharmacist – Pharmacy stock (low stock in amber)**

![Pharmacist – Pharmacy stock (low stock in amber)](screenshots/app/medilink%20app%20screenshot%207.png)

**Pharmacist – Request restock form**

![Pharmacist – Request restock form](screenshots/app/medilinlk%20app%20screenshot%2011.png)

**Pharmacist – Deliveries**

![Pharmacist – Deliveries](screenshots/app/medilink%20app%20screenshot%208.png)

**Pharmacist – My requests**

![Pharmacist – My requests](screenshots/app/medilink%20app%20screenshot%209.png)

**Pharmacist – Stock chart (data visualization)**

![Pharmacist – Stock chart (data visualization)](screenshots/app/medilink%20app%20screenshot%2010.png)

**Order history timeline – all 4 work requests**

![Order history timeline – all 4 work requests](screenshots/app/medilink%20app%20screenshot%2013.png)

**Pharmacy Admin – Purchase approvals**

![Pharmacy Admin – Purchase approvals](screenshots/app/medilink%20app%20screenshot%2012%20%282%29.png)

**Pharmacy Admin – Order tracker**

![Pharmacy Admin – Order tracker](screenshots/app/medilink%20app%20screenshot%2014.png)

**Pharmacy Admin – Pharmacists**

![Pharmacy Admin – Pharmacists](screenshots/app/medilink%20app%20screenshot%2015.png)

**Supplier Admin – Incoming orders**

![Supplier Admin – Incoming orders](screenshots/app/medilink%20app%20screenshot%2016.png)

**Supplier Admin – Catalog**

![Supplier Admin – Catalog](screenshots/app/medilink%20app%20screenshot%2017.png)

**Supplier Admin – Order tracker**

![Supplier Admin – Order tracker](screenshots/app/medilink%20app%20screenshot%2018.png)

**Supplier Admin – Warehouse staff**

![Supplier Admin – Warehouse staff](screenshots/app/medilink%20app%20screenshot%2019.png)

**Supplier Admin – Warehouse chart**

![Supplier Admin – Warehouse chart](screenshots/app/medilink%20app%20screenshot%2020.png)

**Warehouse Staff – Fulfillment queue**

![Warehouse Staff – Fulfillment queue](screenshots/app/medilink%20app%20screenshot%2021.png)

**Warehouse Staff – Warehouse stock**

![Warehouse Staff – Warehouse stock](screenshots/app/medilink%20app%20screenshot%2022.png)

### Database CRUD in MySQL Workbench (`medicine` table)

**Create – new medicine row added from the app**

![Create – new medicine row added from the app](screenshots/db-crud/01-create.png)

**Read – query finds the row**

![Read – query finds the row](screenshots/db-crud/02-read.png)

**Update – price changed from 2.15 to 2.50 in the app**

![Update – price changed from 2.15 to 2.50 in the app](screenshots/db-crud/03-update.png)

**Delete – row removed, query returns 0 rows**

![Delete – row removed, query returns 0 rows](screenshots/db-crud/04-delete.png)
