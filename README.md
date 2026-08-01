# Smart Expense Tracker API

A production-ready RESTful API built using Spring Boot for managing personal expenses. The application supports CRUD operations, expense categorization, total expense calculations, monthly summaries, input validation, and exception handling. It uses Spring Data JPA for data persistence and an in-memory H2 database for development and testing.

---

## Features

- Create a new expense (`POST /expenses`)
- Duplicate expense detection and prevention (`HTTP 409 Conflict`)
- Retrieve all expenses (`GET /expenses`)
- Retrieve a single expense by ID (`GET /expenses/{id}`)
- Filter expenses by category case-insensitively (`GET /expenses?category=Food`)
- Calculate total expenses (`GET /expenses/total`)
- Calculate total expenses by category (`GET /expenses/total?category=Food`)
- View aggregated expense totals grouped by category (`GET /expenses/total-by-category`)
- View monthly expense summaries (`GET /expenses/monthly-summary`)
- Delete an expense by ID (`DELETE /expenses/{id}`)
- Bean Validation for request payloads (`@NotBlank`, `@Positive`, `@NotNull`)
- Global exception handling with structured JSON error responses (`@RestControllerAdvice`)
- Spring Data JPA relational model with normalized categories
- In-memory H2 database
- RESTful API design

---

## Key Solved Issues & Enhancements

### 1. Duplicate Expense Prevention (HTTP 409 Conflict)
- **Problem**: Submitting identical expense payloads via `POST /expenses` created duplicate database entries.
- **Solution**: Implemented custom JPQL duplicate query in `ExpenseRepository` checking for existing records matching `title`, `amount`, `category`, and `date` (case-insensitive and trimmed).
- **Outcome**: Rejects duplicates gracefully with `HTTP 409 Conflict` and returns a clear JSON error message.

### 2. Server Port Conflict Resolution
- **Problem**: Default Spring Boot port `8080` frequently conflicts with other local services.
- **Solution**: Externalized server port configuration in `application.properties` and `.env` to fallback to `SERVER_PORT=8083`.

### 3. Cross-Origin Resource Sharing (CORS) for Custom Domains
- **Problem**: Frontend web applications hosted on custom domains or different ports were blocked by CORS policies.
- **Solution**: Configured global `WebConfig` and controller-level `@CrossOrigin` support reading allowed origin domains dynamically from `application.properties` / `.env`.

### 4. Robust Validation & Structured JSON Exception Handling
- **Problem**: Unhandled bad requests or missing resource IDs produce default HTML tracebacks.
- **Solution**: Configured `@RestControllerAdvice` in `GlobalExceptionHandler` to format Bean Validation constraints (`@NotBlank`, `@Positive`) and `ResourceNotFoundException` into structured, consistent JSON responses.

### 5. Repository Pagination & Case-Insensitive Filtering
- **Problem**: Unbounded lists or inconsistent category casing can impair querying as dataset grows.
- **Solution**: Integrated Spring Data `Pageable` in `ExpenseRepository` along with case-insensitive JPQL queries (`findByCategoryNameIgnoreCase`, `findTotalExpensesByCategory`).

---

## Database Schema & SQL DDL Design

The normalized relational database design uses two entities: `Category` (referenced via Foreign Key) and `Expense` (using UUID strings for Primary Keys):

```sql
-- Table 1: Categories Table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- Table 2: Expenses Table (with Foreign Key Relationship)
CREATE TABLE expenses (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    amount DECIMAL(38, 2) NOT NULL,
    category_id BIGINT NOT NULL,
    date DATE NOT NULL,
    CONSTRAINT fk_expenses_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

-- Indexes for performance optimization
CREATE INDEX idx_expenses_category_id ON expenses(category_id);
CREATE INDEX idx_expenses_date ON expenses(date);
```

### Table Column Definition Matrix

#### 1. `categories` Table
| Column Name | SQL Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY`, `AUTO_INCREMENT` | Category unique identifier |
| `name` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE` | Category Name (e.g. `Food`, `Transport`) |

#### 2. `expenses` Table
| Column Name | SQL Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `VARCHAR(36)` | `PRIMARY KEY` (UUID string) | Unique UUID identifier for expense record |
| `title` | `VARCHAR(255)` | `NOT NULL` | Short description of expense |
| `amount` | `DECIMAL(38, 2)` | `NOT NULL`, `CHECK (amount > 0)` | Monetary expense value |
| `category_id` | `BIGINT` | `FOREIGN KEY` → `categories(id)` | Foreign key referencing category record |
| `date` | `DATE` | `NOT NULL` | Transaction date (`YYYY-MM-DD`) |

---

## Technologies Used

- Java 21
- Spring Boot 4.1.0
- Spring Web
- Spring Data JPA
- H2 Database
- Maven
- Lombok
- Bean Validation (Jakarta Validation)
- JUnit 5
- MockMvc

---

## Spring Initializr Configuration

The project configuration details:

| Property | Value |
|----------|-------|
| Project | Maven |
| Language | Java |
| Spring Boot | 4.1.0 |
| Java Version | 21 |
| Packaging | JAR |

### Dependencies

- Spring Web (`spring-boot-starter-web`)
- Spring Data JPA (`spring-boot-starter-data-jpa`)
- Validation (`spring-boot-starter-validation`)
- H2 Database (`h2`)
- Lombok (`lombok`)
- Developer Tools (`spring-boot-devtools`)

---

## Environment Variables (`.env`) Configuration

All application properties in `application.properties` are mapped to environment variables with fallback default values.

Sample `.env` configuration:

```env
# Application & Server Settings
SERVER_PORT=8083
SPRING_APPLICATION_NAME=SmartExpenseTracker

# Database Settings
DB_URL=jdbc:h2:mem:expensedb
DB_DRIVER=org.h2.Driver
DB_USERNAME=root
DB_PASSWORD=Mohan123

# H2 Console Settings
H2_CONSOLE_ENABLED=true
H2_CONSOLE_PATH=/h2-console

# JPA Settings
JPA_DDL_AUTO=update
JPA_SHOW_SQL=true

# CORS & Custom Domain Settings (Comma-separated list or * for all)
CORS_ALLOWED_ORIGINS=*
```

---

## Prerequisites

- Java Development Kit (JDK 21 or later)
- Maven (or use the included Maven Wrapper)
- Git (optional)

---

## Installation

Clone the repository:

```bash
git clone <repository-url>
cd SmartExpenseTracker
```

Build the project:

### Windows

```powershell
.\mvnw.cmd clean compile
```

### Linux / macOS

```bash
./mvnw clean compile
```

---

## Running the Application

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

The application starts at:

```
http://localhost:8083
```

### H2 Database Console

```
http://localhost:8083/h2-console
```

Connection Details:

```
JDBC URL : jdbc:h2:mem:expensedb
Username : sa (or root as set in environment)
Password : (leave blank or enter configured password)
```

---

## Running Tests

### Windows

```powershell
.\mvnw.cmd test
```

### Linux / macOS

```bash
./mvnw test
```

---

## CORS Configuration & Custom Domain Support

Cross-Origin Resource Sharing (CORS) is enabled globally in `WebConfig` and `@CrossOrigin` on `ExpenseController` to allow frontend applications hosted on custom domains to interact with the API.

### Configuring Allowed Custom Domains

You can specify allowed origin domains in `src/main/resources/application.properties` or `.env`:

```properties
app.cors.allowed-origins=https://yourcustomdomain.com,http://localhost:3000
```

---

## REST API Endpoints

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | `/expenses` | Create a new expense |
| GET | `/expenses` | Retrieve all expenses |
| GET | `/expenses?category={category}` | Retrieve expenses filtered by category (case-insensitive) |
| GET | `/expenses/{id}` | Retrieve a single expense by ID |
| GET | `/expenses/total` | Calculate overall expense total |
| GET | `/expenses/total?category={category}` | Calculate total expense for a specific category |
| GET | `/expenses/total-by-category` | Retrieve expense totals grouped by category |
| GET | `/expenses/monthly-summary` | Retrieve monthly expense summary (optional `year` & `month` query params) |
| DELETE | `/expenses/{id}` | Delete an expense by ID |

---

# API Usage Examples

## 1. Create an Expense

### Request

**POST** `/expenses`

```http
POST http://localhost:8083/expenses
Content-Type: application/json
```

```json
{
  "title": "Grocery Shopping",
  "amount": 150.50,
  "category": "Food",
  "date": "2026-07-30"
}
```

### cURL

```bash
curl -X POST http://localhost:8083/expenses \
-H "Content-Type: application/json" \
-d '{
  "title":"Grocery Shopping",
  "amount":150.50,
  "category":"Food",
  "date":"2026-07-30"
}'
```

---

## 2. Retrieve All Expenses

### Request

**GET** `/expenses`

### cURL

```bash
curl http://localhost:8083/expenses
```

---

## 3. Retrieve Expenses by Category

### Request

**GET** `/expenses?category=Food`

### cURL

```bash
curl "http://localhost:8083/expenses?category=Food"
```

---

## 4. Retrieve a Single Expense by ID

### Request

**GET** `/expenses/{id}`

### cURL

```bash
curl http://localhost:8083/expenses/c0a80101-8b9a-11ee-b9d1-0242ac120002
```

---

## 5. Retrieve Overall Expense Total

### Request

**GET** `/expenses/total`

### cURL

```bash
curl http://localhost:8083/expenses/total
```

---

## 6. Retrieve Total Expenses by Category

### Request

**GET** `/expenses/total?category=Food`

### cURL

```bash
curl "http://localhost:8083/expenses/total?category=Food"
```

---

## 7. Retrieve Expense Summary Grouped by Category

### Request

**GET** `/expenses/total-by-category`

### cURL

```bash
curl http://localhost:8083/expenses/total-by-category
```

---

## 8. Retrieve Monthly Summary

### Request

**GET** `/expenses/monthly-summary?year=2026&month=7`

### cURL

```bash
curl "http://localhost:8083/expenses/monthly-summary?year=2026&month=7"
```

---

## 9. Delete an Expense

### Request

**DELETE** `/expenses/{id}`

### cURL

```bash
curl -X DELETE http://localhost:8083/expenses/c0a80101-8b9a-11ee-b9d1-0242ac120002
```

---

## Sample JSON Responses

### Expense Payload (`ExpenseDTO`)

```json
{
  "id": "c0a80101-8b9a-11ee-b9d1-0242ac120002",
  "title": "Grocery Shopping",
  "amount": 150.50,
  "category": "Food",
  "date": "2026-07-30"
}
```

### Total Expenses Response

```json
{
  "category": "Food",
  "total": 150.50
}
```

### Monthly Summary Response

```json
[
  {
    "year": 2026,
    "month": 7,
    "totalAmount": 195.50,
    "totalExpensesCount": 2
  }
]
```

---

## Project Structure

```
SmartExpenseTracker/
├── README.md      # Features, installation, server startup, API documentation, and test commands
├── AI_NOTES.md    # Technical decisions & AI usage notes document
├── HELP.md        # Reference documentation & guide links
├── src/           # Application source code & test suites
│   ├── main/
│   │   ├── java/com/example/SmartExpenseTracker/
│   │   │   ├── config/WebConfig.java
│   │   │   ├── controller/ExpenseController.java
│   │   │   ├── dto/
│   │   │   │   ├── CategoryTotalDTO.java
│   │   │   │   ├── ExpenseDTO.java
│   │   │   │   └── MonthlySummaryDTO.java
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateExpenseException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── model/
│   │   │   │   ├── Category.java
│   │   │   │   └── Expense.java
│   │   │   ├── repository/
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   └── ExpenseRepository.java
│   │   │   └── service/
│   │   │       ├── ExpenseService.java
│   │   │       └── ExpenseServiceImpl.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/SmartExpenseTracker/
│           ├── SmartExpenseTrackerApplicationTests.java
│           └── controller/ExpenseControllerTest.java
├── tests/         # Additional integration test suite
│   └── ExpenseControllerTest.java
├── pom.xml        # Maven build dependencies (Spring Boot 4.1.0, Java 21)
├── mvnw           # Maven wrapper script (Linux/macOS)
├── mvnw.cmd       # Maven wrapper script (Windows)
└── .env           # Environment configuration (local)
```

---

## Key Learning Outcomes

- RESTful API development using Spring Boot 4
- Relational schema modeling with `@ManyToOne` entity associations
- UUID primary key strategy for domain entities
- Layered architecture (Controller, Service, Repository, DTO)
- CRUD operations with Spring Data JPA custom JPQL queries
- Duplicate request prevention and HTTP 409 Conflict handling
- Bean Validation using Jakarta Validation (`@NotBlank`, `@Positive`)
- Global exception handling with `@RestControllerAdvice`
- In-memory H2 database configuration
- Integration testing using JUnit 5 and MockMvc

---

## Author

**Mohankanth Maddina**

Backend Developer | Java | Spring Boot | REST APIs | SQL | Maven