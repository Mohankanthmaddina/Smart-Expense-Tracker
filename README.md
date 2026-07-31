# Smart Expense Tracker API

A production-ready RESTful API built using Spring Boot for managing personal expenses. The application supports CRUD operations, expense categorization, total expense calculations, input validation, and exception handling. It uses Spring Data JPA for data persistence and an in-memory H2 database for development and testing.

---

## Features

- Create a new expense
- Duplicate expense detection and prevention (HTTP 409 Conflict)
- Retrieve all expenses

- Filter expenses by category (case-insensitive)
- Calculate total expenses
- Calculate total expenses by category
- View aggregated expense totals grouped by category
- Delete an expense by ID
- Bean Validation for request validation
- Global exception handling with JSON error responses
- Spring Data JPA integration
- In-memory H2 database
- RESTful API design

---

## Key Solved Issues & Enhancements

### 1. Duplicate Expense Prevention (HTTP 409 Conflict)
- **Problem**: Submitting the exact same expense payload multiple times via `POST /api/expenses` previously generated duplicate records in the database without warning.
- **Solution**: Implemented a custom JPQL duplicate query in `ExpenseRepository` that checks for existing entries with matching `title`, `amount`, `category`, and `date`.
- **Outcome**: Rejects duplicates gracefully with `HTTP 409 Conflict` and returns a clear, actionable JSON message.

### 2. Server Port Conflict Resolution
- **Problem**: Default Spring Boot port `8080` frequently conflicts with other local background services.
- **Solution**: Externalized server port configuration in `application.properties` and `.env` to fallback seamlessly to `SERVER_PORT=8083`.

### 3. Cross-Origin Resource Sharing (CORS) for Custom Domains
- **Problem**: Frontend web applications hosted on custom domains or different ports (e.g. React/Vite/Next.js on `localhost:3000`) were blocked by browser CORS policies.
- **Solution**: Built global `WebConfig` and controller-level `@CrossOrigin` support reading allowed origin domains dynamically from `application.properties` / `.env`.

### 4. Robust Validation & Structured JSON Exception Handling
- **Problem**: Unhandled bad requests or missing resource IDs produce default HTML tracebacks.
- **Solution**: Configured `@ControllerAdvice` in `GlobalExceptionHandler` to format Bean Validation constraints (`@NotBlank`, `@Positive`) and `ResourceNotFoundException` into structured, consistent JSON responses.

### 5. Pagination & Dynamic Sorting Support
- **Problem**: Returning unbounded lists of expenses can slow down performance as dataset grows.
- **Solution**: Integrated Spring Data `Pageable` in `ExpenseRepository`, `ExpenseService`, and `ExpenseController` with query parameters `page`, `size`, `sortBy`, and `sortDir`.
- **Outcome**: `GET /api/expenses?page=0&size=10&sortBy=date&sortDir=desc` returns structured `Page<ExpenseDTO>` payloads with metadata (`totalPages`, `totalElements`, `last`, etc.).



---

## Database Schema & SQL DDL Design

The normalized relational database design for managing categories and expense records:

```sql
-- Table 1: Categories Table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- Table 2: Expenses Table (with Foreign Key Relationship)
CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
| `id` | `BIGINT` | `PRIMARY KEY`, `AUTO_INCREMENT` | Category ID |
| `name` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE` | Category Name (e.g. `Food`, `Transport`) |

#### 2. `expenses` Table
| Column Name | SQL Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY`, `AUTO_INCREMENT` | Unique identifier for expense record |
| `title` | `VARCHAR(255)` | `NOT NULL` | Short description of expense |
| `amount` | `DECIMAL(38, 2)` | `NOT NULL`, `CHECK (amount > 0)` | Monetary expense value |
| `category_id` | `BIGINT` | `FOREIGN KEY` → `categories(id)` | Foreign key referencing category record |
| `date` | `DATE` | `NOT NULL` | Transaction date (`YYYY-MM-DD`) |

---


## Technologies Used


- Java 21
- Spring Boot 3.5.5
- Spring Web
- Spring Data JPA
- H2 Database
- Maven
- Bean Validation (Jakarta Validation)
- JUnit 5
- MockMvc

---

## Spring Initializr Configuration

The project was initialized using **Spring Initializr** with the following configuration.

| Property | Value |
|----------|-------|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.5.5 |
| Java Version | 21 |
| Packaging | JAR |

### Dependencies

- Spring Web
- Spring Data JPA
- Validation
- H2 Database
---

## Environment Variables (`.env`) Configuration

All application properties in `application.properties` are mapped to environment variables with default fallback values.

A sample template is available in [.env.example](file:///c:/Users/mohankanthmaddina/Desktop/Diligent/SmartExpenseTracker/.env.example). Copy it to `.env` to customize your local configuration:

```env
# Application & Server Settings
SERVER_PORT=8080
SPRING_APPLICATION_NAME=SmartExpenseTracker

# Database Settings
DB_URL=jdbc:h2:mem:expensedb
DB_DRIVER=org.h2.Driver
DB_USERNAME=sa
DB_PASSWORD=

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

Build the project.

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
Username : sa
Password : (leave blank)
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

Cross-Origin Resource Sharing (CORS) is enabled to allow frontend applications hosted on custom domains to interact seamlessly with the API.

### Configuring Allowed Custom Domains

You can specify single or multiple allowed custom domains in `src/main/resources/application.properties`:

```properties
# Comma-separated list of allowed origin domains
app.cors.allowed-origins=https://yourcustomdomain.com,https://app.yourdomain.com,http://localhost:3000
```

### Controller-Level CORS Annotation

Custom domain origins can also be specified directly on `ExpenseController` using `@CrossOrigin`:

```java
@CrossOrigin(origins = {"https://yourcustomdomain.com", "http://localhost:3000"})
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController { ... }
```

---

## REST API Endpoints


| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/expenses` | Create a new expense |
| GET | `/api/expenses?page=0&size=10&sortBy=date&sortDir=desc` | Retrieve expenses with pagination & sorting |
| GET | `/api/expenses?category=Food&page=0&size=10` | Retrieve expenses by category with pagination |
| GET | `/api/expenses/total` | Calculate overall expense total |
| GET | `/api/expenses/total?category=Food` | Calculate total expense for a category |
| GET | `/api/expenses/total-by-category` | Retrieve expense totals grouped by category |
| DELETE | `/api/expenses/{id}` | Delete an expense by ID |


---

# API Usage Examples

## 1. Create an Expense

### Request

**POST** `/api/expenses`

```http
POST http://localhost:8083/api/expenses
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
curl -X POST http://localhost:8083/api/expenses \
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

**GET** `/api/expenses`

### cURL

```bash
curl http://localhost:8083/api/expenses
```

---

## 3. Retrieve Expenses by Category

### Request

**GET** `/api/expenses?category=Food`

### cURL

```bash
curl "http://localhost:8083/api/expenses?category=Food"
```

---

## 4. Retrieve Overall Expense Total

### Request

**GET** `/api/expenses/total`

### cURL

```bash
curl http://localhost:8083/api/expenses/total
```

---

## 5. Retrieve Total Expenses by Category

### Request

**GET** `/api/expenses/total?category=Food`

### cURL

```bash
curl "http://localhost:8083/api/expenses/total?category=Food"
```

---

## 6. Retrieve Expense Summary by Category

### Request

**GET** `/api/expenses/total-by-category`

### cURL

```bash
curl http://localhost:8083/api/expenses/total-by-category
```

---

## 7. Delete an Expense

### Request

**DELETE** `/api/expenses/{id}`

### cURL

```bash
curl -X DELETE http://localhost:8083/api/expenses/1
```

---

## Sample JSON Response

```json
[
  {
    "id": 1,
    "title": "Grocery Shopping",
    "amount": 150.50,
    "category": "Food",
    "date": "2026-07-30"
  },
  {
    "id": 2,
    "title": "Electricity Bill",
    "amount": 850.00,
    "category": "Utilities",
    "date": "2026-07-29"
  }
]
```

---

## Project Structure

## Submission Project Structure

```
SmartExpenseTracker/
├── README.md      # Features, installation, server startup, and test commands
├── AI_NOTES.md    # Required AI usage notes & technical decision document
├── src/           # Application source code & tests (src/main & src/test)
├── tests/         # Test suite directory
├── pom.xml        # Maven build dependencies
├── mvnw           # Maven wrapper script (Linux/macOS)
├── mvnw.cmd       # Maven wrapper script (Windows)
├── .env           # Environment configuration (local)
└── .env.example   # Environment template
```


---

## Key Learning Outcomes

- RESTful API development using Spring Boot
- Layered architecture (Controller, Service, Repository)
- CRUD operations using Spring Data JPA
- Bean Validation using Jakarta Validation
- Global exception handling using `@ControllerAdvice`
- H2 in-memory database configuration
- Query parameter handling for filtering and aggregation
- Repository pattern with Spring Data JPA
- Unit and integration testing using JUnit 5 and MockMvc
- Maven project management
- API testing using Postman and cURL

---

## Future Enhancements

- User authentication using Spring Security and JWT
- MySQL or PostgreSQL database integration
- Swagger/OpenAPI documentation
- Docker containerization
- Pagination and sorting
- Update Expense endpoint
- Expense analytics dashboard
- Export expenses to CSV or Excel

---

## Author

**Mohankanth Maddina**

Backend Developer | Java | Spring Boot | REST APIs | SQL | Maven
