# Vehicle Service Management – practice implementation

Reference implementation for independent study using Java 21, Spring Boot 4.2.0, Maven, H2, JPA and synchronous RestClient. This practice copy was generated with assistance and is not an independent assignment submission. Build and runtime tests have not been verified in the generation environment.

## Run
Open both Maven projects in IntelliJ IDEA using their pom.xml files and set JDK 21. Reload Maven dependencies. Start `PartsInventoryApplication` (8081), then `VehicleServiceApplication` (8080). Alternatively run `mvn spring-boot:run` from each directory in separate terminals.

- Inventory: http://localhost:8081/api/parts/101
- Vehicle health: http://localhost:8080/api/health
- H2: http://localhost:8080/h2-console ; URL `jdbc:h2:mem:vehiclesdb`, username `sa`, blank password. Data is held in memory until JVM exits.

## Tests
Open `requests.http` in IntelliJ HTTP Client and execute requests individually from top to bottom. The scripts store IDs returned by registration. Stop only the inventory service before the 503 test; restart it afterwards. If HTTP Client is unavailable, copy the methods and JSON bodies into Postman and replace ID variables with returned IDs. Expected status codes are in the request headings. No execution is claimed. Verify all four query results, item prices, the 950 total and unchanged total after failures.

## API
| Method | Path | Expected success |
|---|---|---|
| POST | /api/customers | 201 |
| POST | /api/customers/{id}/vehicles | 201 |
| GET | /api/customers/{id}/vehicles | 200 |
| POST | /api/appointments | 201 |
| GET | /api/appointments/{id} | 200 |
| GET | /api/customers/{id}/appointments | 200 |
| GET | /api/vehicles/{id}/appointments | 200 |
| GET | /api/customers/{id}/appointments/total | 200 |
| GET | /api/appointments/search?status=PENDING&afterDate=2026-12-01 | 200 |

The search endpoint exposes the fourth required JPQL query for testing. New appointments use PENDING status (a choice not prescribed by the handout). Duplicate part IDs are grouped for availability checks, while separate descriptions remain separate items. The supplied inventory API checks stock but does not decrement it; no inventory service changes are made. Prices and totals come from the remote response; appointment creation is transactional. Errors are mapped to 400, 404, 409 and 503.
