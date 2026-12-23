# My Duck Store

A warehouse inventory UI and a backend-only order pricing API. Java 21, Spring Boot, MySQL and React with Material UI. The backend uses warehouse, store and common packages in a single application.

## Warehouse Inventory

![Warehouse Inventory](docs/warehouse-inventory.png)

## Local Setup

Clone the repository and navigate to the project root containing `pom.xml`.

```bash
git clone https://github.com/oknitish/duck-store.git
cd duck-store
```

Prerequisites: JDK 21, MySQL 8.0.16+ (InnoDB, strict SQL mode), Node.js 22 (22.19.0 or newer), npm and internet access for the first dependency installation.

1. Create an empty database using your MySQL client:

   ```sql
   CREATE DATABASE IF NOT EXISTS duck_store;
   ```

   Use an existing local MySQL user with permission to create and validate the table and read/write its data. Set your own credentials; do not commit them.

2. From the repository root, start the backend:

   PowerShell:
   ```powershell
   $env:DB_USERNAME="your_mysql_username"
   $env:DB_PASSWORD="your_mysql_password"
   .\mvnw.cmd spring-boot:run
   ```

   Bash:
   ```bash
   export DB_USERNAME='your_mysql_username'
   export DB_PASSWORD='your_mysql_password'
   bash ./mvnw spring-boot:run
   ```

   Optional: set DB_URL to your JDBC URL (default: jdbc:mysql://localhost:3306/duck_store). Backend port: 8081. Schema initialization creates the ducks table; Hibernate validates it. Use a fresh database for the initial setup; CREATE TABLE IF NOT EXISTS does not migrate an older schema.

3. In another terminal, start the warehouse frontend:
   ```bash
   cd duck-store-frontend
   npm ci
   npm run dev
   ```

   Open http://localhost:5173. Vite proxies /api to port 8081 by default. Keep the default backend port unless you also change the proxy target.

## API

Base URL: `http://localhost:8081`. JSON request bodies use `Content-Type: application/json`; the delete response has no body.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | /api/ducks | Create or merge inventory |
| GET | /api/ducks?direction=desc | Active inventory, sorted by quantity |
| PUT | /api/ducks/{id} | Change unit price and absolute quantity |
| DELETE | /api/ducks/{id} | Logical deletion (204) |
| POST | /api/orders/pricing | Calculate order pricing without reserving stock |

Example inventory request â€” POST `/api/ducks`:

```json
{"color":"Red","size":"XLarge","price":120.00,"quantity":250}
```

Example pricing request after adding the inventory above â€” POST `/api/orders/pricing`:

```json
{"color":"Red","size":"XLarge","quantity":150,"country":"India","shippingMode":"AIR"}
```

Expected total on a fresh inventory containing only that matching record: USD 23,220.00 (base 18,000.00; bulk discount 3,600.00; wood adjustment 900.00; India charge 3,420.00; air charge 4,500.00; air discount 0.00).

## Design decisions

- **Warehouse merge invariant:** MySQL's unique index on color, size, price and generated active marker plus a single atomic upsert prevents duplicate active rows and read-modify-write lost updates. The database uses InnoDB. The service transaction includes the upsert and subsequent read. Update and delete lock the active row by ID.
- **Logical deletion:** Deleted rows remain stored. Their generated marker is NULL, allowing a new active record for the same combination. Re-adding does not resurrect a deleted row.
- **Editing:** Color and size are immutable in the edit form. Price and quantity are set, not added. An edit that collides with another active combination returns 409; the add operation alone merges quantities. Adding requires positive stock; editing permits zero. Quantity is a signed SQL INT and supported stock must remain within its range.
- **Sorting:** Quantity ascending or descending; descending by default. Ties have no required ordering.
- **Pricing source:** Select the lowest-priced active row that can supply the whole requested quantity, with ID as a deterministic secondary key. Different unit-price lots are not combined. If none can supply the quantity, return 409 when an active variant exists and 404 otherwise. Pricing is a quote only; it does not reserve or decrement stock.
- **Packaging:** The Simple Factory creates an immutable packaging specification (package and protection materials). This is independent of persistence and pricing.
- **Pricing:** The enum-backed Strategy encapsulates each shipping mode's cost and discount calculation. The calculator combines independent bulk, packaging, country and shipping adjustments. All percentages for bulk, packaging and destination are based on original quantity Ã— unit price; the air discount applies only to the air charge. Country matching trims whitespace and ignores case; other names use the default 15% charge. Supported shipping mode values are AIR, LAND and SEA.
- **Money:** BigDecimal and DECIMAL(12,2) are used instead of floating point for exact USD cents. Each displayed component is rounded HALF_UP to two decimals before the total is summed, so the breakdown reconciles with the total. Discounts in bulkDiscount and shippingDiscount are positive and subtracted; packagingAdjustment is signed.
- **Scope:** The warehouse has a UI; the Store is a single backend REST endpoint. No authentication, order persistence or extra modules are included because the exercise does not ask for them.

## Automated testing

Run the unit and service tests from the repository root; they do not require MySQL:

```powershell
.\mvnw.cmd clean test
```

On Linux/macOS, use `bash ./mvnw clean test`.

The suite covers all packaging and protection combinations, pricing rules and discount boundaries, warehouse operations, request validation, error handling, multiple-price selection, logical deletion, duplicate prevention and concurrent inventory additions. The real MySQL integration tests are opt-in and use an isolated `duck_store_test` database.

### Verified test results

| Test category | Passed |
| --- | ---: |
| Packaging | 15 |
| Pricing | 17 |
| Order pricing service | 3 |
| Warehouse service | 8 |
| Request validation | 7 |
| MySQL integration | 12 |
| **Total** | **62** |

Failures: 0. Errors: 0. All 12 integration cases were run with the MySQL tests enabled.

See [TESTING.md](TESTING.md) for the complete integration test setup and execution commands. Do not use the regular warehouse database for integration testing.

