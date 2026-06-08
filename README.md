# SmartPark Parking Management API

SmartPark is a Spring Boot REST API for managing parking lots, vehicles, check-ins, check-outs, occupancy, and currently parked vehicles.

## Requirements

- Java 25, or any installed Java version compatible with the project toolchain
- Gradle wrapper included in the project

## Build, Run, and Test

Build the project:

```bash
./gradlew build
```

Run the application:

```bash
./gradlew bootRun
```

Run tests:

```bash
./gradlew test
```

The API runs at:

```text
http://localhost:8080
```

## Swagger / OpenAPI

For easier to navigate, read and access of every API, I added Swagger UI. It is available after the application starts:

```text
http://localhost:8080/swagger-ui.html
```

The generated OpenAPI JSON is available at:

```text
http://localhost:8080/v3/api-docs
```

Swagger documents the REST endpoints under `/v1/api/**` and can be used to inspect request/response schemas or try API calls from the browser.

## Database

The application uses an in-memory H2 database initialized by Flyway.

H2 console:

```text
http://localhost:8080/h2-console
```

H2 console settings:

```text
Driver Class: org.h2.Driver
JDBC URL: jdbc:h2:mem:smartpark
User Name: sa
Password:
```

Leave the password blank.

## API Endpoints

### Register a Parking Lot

```bash
curl -i -X POST http://localhost:8080/v1/api/parking-lots \
  -H "Content-Type: application/json" \
  -d '{
    "lotId": "LOT-001",
    "location": "Makati",
    "capacity": 2
  }'
```

### Register a Vehicle

Allowed vehicle types are `CAR`, `MOTORCYCLE`, and `TRUCK`.

```bash
curl -i -X POST http://localhost:8080/v1/api/vehicles \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "ABC-123",
    "type": "CAR",
    "ownerName": "Jane Doe"
  }'
```

### Check In a Vehicle

```bash
curl -i -X POST http://localhost:8080/v1/api/parking-lots/LOT-001/check-ins \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "ABC-123"
  }'
```

### View Parking Lot Occupancy

```bash
curl -i http://localhost:8080/v1/api/parking-lots/LOT-001/occupancy
```

Example response:

```json
{
  "lotId": "LOT-001",
  "location": "Makati",
  "capacity": 2,
  "occupiedSpaces": 1,
  "availableSpaces": 1
}
```

### View Vehicles Currently Parked in a Lot

```bash
curl -i http://localhost:8080/v1/api/parking-lots/LOT-001/vehicles
```

Example response:

```json
[
  {
    "licensePlate": "ABC-123",
    "type": "CAR",
    "ownerName": "Jane Doe"
  }
]
```

### Check Out a Vehicle

```bash
curl -i -X POST http://localhost:8080/v1/api/parking-lots/LOT-001/check-outs \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "ABC-123"
  }'
```

## Validation and Business Rules

- Parking lot ID must be unique and at most 50 characters.
- Parking lot capacity must be greater than zero.
- Vehicle license plate must be unique and contain only letters, numbers, and dashes.
- Vehicle owner name may contain only letters and spaces.
- A vehicle can only be parked in one lot at a time.
- A vehicle cannot be checked in when the parking lot is full.
- Checking in increases occupied spaces.
- Checking out decreases occupied spaces.

## Error Responses

Errors are returned as JSON:

```json
{
  "message": "Parking lot is full: LOT-001"
}
```

Common status codes:

- `400 Bad Request` for invalid JSON or validation errors
- `404 Not Found` when a parking lot or vehicle does not exist
- `409 Conflict` for duplicate records or parking rule conflicts
