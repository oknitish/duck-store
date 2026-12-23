## Automated Testing

The application includes 62 automated test cases covering:

- Packaging and protection rules
- Pricing calculations and discount boundaries
- Warehouse CRUD operations
- Request validation and exception handling
- Multiple-price selection and stock availability
- Logical deletion and duplicate prevention
- Concurrent inventory additions using MySQL

### Test Results

- Unit and service tests: 50 passed
- MySQL integration tests: 12 passed
- Failures: 0
- Errors: 0

See [TESTING.md](TESTING.md) for instructions to run
the complete test suite using a separate test database.