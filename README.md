# Customer Management System

A full-stack Customer Management System built with **Spring Boot** (Java 8), **React JS**, and **MariaDB**.

---

## Tech Stack

| Layer      | Technology                  |
|------------|-----------------------------|
| Backend    | Spring Boot 2.7.18, Java 8  |
| Frontend   | React 18, Axios, React DatePicker |
| Database   | MariaDB                     |
| Testing    | JUnit 5, Mockito, MockMvc   |
| Build      | Maven 3.6+                  |
| Excel      | Apache POI 5.2.5 (SAX mode) |

---

## Prerequisites

- Java 8
- Maven 3.6+
- Node.js 16+ & npm
- MariaDB 10.6+

---

## Database Setup

```sql
-- 1. Create database user
CREATE USER 'cms_user'@'localhost' IDENTIFIED BY 'cms_pass';
GRANT ALL PRIVILEGES ON cms_db.* TO 'cms_user'@'localhost';
FLUSH PRIVILEGES;

-- 2. Run schema
mysql -u cms_user -p < sql/01_ddl.sql

-- 3. Run seed data
mysql -u cms_user -p < sql/02_dml.sql
```

---

## Backend — Running

```bash
cd backend
mvn spring-boot:run
```

The API starts at **http://localhost:8080**

### Run Tests

```bash
mvn test
```

---

## Frontend — Running

```bash
cd frontend
npm install
npm start
```

The React app starts at **http://localhost:3000**

---

## API Reference

### Customers

| Method | Endpoint                      | Description              |
|--------|-------------------------------|--------------------------|
| GET    | `/api/customers`              | List with pagination & search |
| POST   | `/api/customers`              | Create customer          |
| GET    | `/api/customers/{id}`         | Get customer by ID       |
| PUT    | `/api/customers/{id}`         | Update customer          |
| DELETE | `/api/customers/{id}`         | Delete customer          |
| POST   | `/api/customers/bulk-import`  | Bulk import from Excel   |

### Reference Data

| Method | Endpoint              | Description        |
|--------|-----------------------|--------------------|
| GET    | `/api/reference/cities` | Get all cities   |

### List Query Parameters

| Parameter | Default | Description                       |
|-----------|---------|-----------------------------------|
| `page`    | 0       | Page number (0-indexed)           |
| `size`    | 20      | Page size                         |
| `search`  | —       | Search by name or NIC number      |

---

## Request Body Examples

### Create / Update Customer

```json
{
  "name": "Amal Perera",
  "dateOfBirth": "1990-03-15",
  "nicNumber": "900745123V",
  "mobileNumbers": [
    { "number": "+94771234567" }
  ],
  "addresses": [
    {
      "addressLine1": "12 Galle Road",
      "addressLine2": "Kollupitiya",
      "cityId": 1
    }
  ],
  "familyMemberIds": [2, 3]
}
```

---

## Bulk Import

Upload an `.xlsx` file to `POST /api/customers/bulk-import` with:

| Column A | Column B                    | Column C   |
|----------|-----------------------------|------------|
| Name     | Date of Birth (`yyyy-MM-dd`) | NIC Number |

- Row 1 is the header row (skipped automatically)
- Supports up to **1,000,000 rows** using Apache POI SAX streaming
- Records are processed in configurable chunks (default: 500)
- Timeout is set to 10 minutes on the frontend

### Memory & Timeout Handling

The backend uses Apache POI's event-based `XSSFReader` (SAX parsing) to stream the Excel file row-by-row — the entire workbook is never loaded into memory. Records are flushed to the database in batches (default chunk: 500 rows), controlled via:

```properties
cms.bulk.chunk-size=500
```

JPA batch inserts are enabled via:
```properties
spring.jpa.properties.hibernate.jdbc.batch_size=500
spring.jpa.properties.hibernate.order_inserts=true
```

---

## Architecture Notes

### DB Call Minimization

- Cities are fetched once via `/api/reference/cities` and cached in the React component.
- Customer list uses a single JPQL query with optional search filter — no N+1 queries.
- Customer detail loads all collections in a single fetch (cascades via JPA lazy loading resolved in the same transaction).
- Bulk import uses batch saves with JDBC batching enabled to minimize round trips.

### Family Members

Family links are stored in a join table (`family_member`). The system links A→B; if bidirectional linking is needed, add both A→B and B→A (handled in seed data).

---

## Project Structure

```
customer-management/
├── sql/
│   ├── 01_ddl.sql          ← Schema
│   └── 02_dml.sql          ← Seed data
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/cms/
│       │   ├── model/      ← JPA Entities
│       │   ├── repository/ ← Spring Data repositories
│       │   ├── service/    ← Business logic
│       │   ├── controller/ ← REST controllers
│       │   ├── dto/        ← Request/Response DTOs
│       │   ├── exception/  ← Error handling
│       │   └── config/     ← CORS, etc.
│       └── test/
│           └── java/com/cms/
│               ├── CustomerServiceTest.java
│               └── CustomerControllerTest.java
└── frontend/
    ├── package.json
    └── src/
        ├── services/api.js      ← Axios API client
        ├── components/
        │   ├── CustomerForm.js  ← Create/Edit form
        │   ├── CustomerTable.js ← List view
        │   ├── CustomerDetail.js← Detail view
        │   └── BulkImport.js   ← Excel upload
        ├── App.js
        └── App.css
```
