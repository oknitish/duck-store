# Automated tests

## Unit tests (no database required)

From the repository root, use JDK 21 with the existing Maven wrapper:

PowerShell:
```powershell
.\mvnw.cmd clean test
```

Linux/macOS:
```bash
bash ./mvnw clean test
```

The opt-in MySQL integration tests are skipped unless DUCKSTORE_MYSQL_TEST=true is set.

| Test class | What the tests prove |
| --- | --- |
| PackagingFactoryTest | All five sizes and three shipping modes produce the expected package and protection materials. |
| PricingCalculatorTest | All twelve pricing rules, independent line items, strict discount thresholds, countries and cent rounding. |
| OrderPricingServiceTest | The service selects warehouse data through the repository, returns insufficient-stock/not-found errors, and performs no inventory writes. |
| DuckServiceTest | Atomic upsert delegation, sort direction, replacement semantics on edit, logical delete and conflict/not-found handling. |
| RequestValidationTest | Required fields, invalid monetary values, country and stock quantity constraints. |
| WarehouseMySqlIntegrationTest | Real database merge, row identity, atomic concurrent HTTP requests, update rollback, soft delete/re-add, sorted active rows, actual price selection and JSON validation. |

Mock-based tests verify orchestration; they do not prove database atomicity. The MySQL tests prove the actual storage invariant using the application's schema, repository and transactions.

## Real MySQL integration tests (opt-in)

Use a **separate, disposable database named duck_store_test**. Do not reuse duck_store or a database containing valuable data. The integration tests delete rows in their dedicated database before and after each test. The test JDBC URL is fixed to localhost:3306/duck_store_test, and cleanup verifies the database name before deletion. Create the database with your MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS duck_store_test;
```

Use a local MySQL user with the required permissions (CREATE, SELECT, INSERT, UPDATE, DELETE). Use your own password; do not write it into a committed file. The application automatically initializes the schema in the test database.

PowerShell:
```powershell
$env:TEST_DB_USERNAME="your_mysql_username"
$env:TEST_DB_PASSWORD="your_mysql_password"
$env:DUCKSTORE_MYSQL_TEST="true"
.\mvnw.cmd "-Dtest=WarehouseMySqlIntegrationTest" test
Remove-Item Env:DUCKSTORE_MYSQL_TEST, Env:TEST_DB_PASSWORD -ErrorAction SilentlyContinue
```

For Linux/macOS:
```bash
export TEST_DB_USERNAME='your_mysql_username'
export TEST_DB_PASSWORD='your_mysql_password'
DUCKSTORE_MYSQL_TEST=true bash ./mvnw -Dtest=WarehouseMySqlIntegrationTest test
unset TEST_DB_PASSWORD
```

Spring Boot starts an embedded server on a random port; the regular server need not be running. Two concurrent tests release ten HTTP POST requests together using a start gate and assert the returned HTTP statuses, one active row, unchanged ID when applicable and the complete combined quantity. The other integration tests use real service calls and HTTP input validation. The ordinary warehouse database is not used by these tests.

To run all tests together, set the three integration environment variables and run the default Maven test command. Review Maven's test summary and reports under target/surefire-reports. Treat any failing or skipped integration test as unverified until the enabled MySQL run succeeds.
