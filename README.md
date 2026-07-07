# Library Management System — Java Spring Boot REST API

A production-style RESTful backend for managing a library's books, members, and book loans. Built with Spring Boot 3, Spring Data JPA, and H2 (swappable to MySQL). Demonstrates real-world backend skills: layered architecture, entity relationships, business logic, validation, and error handling.

---

## What This Project Does

- **Book management** — CRUD operations, search by title/author/genre, track available vs total copies
- **Member management** — register members, two membership tiers (Standard/Premium), suspend/activate members
- **Loan management** — issue books, return books, auto-calculate overdue fines (₹5/day), enforce loan limits
- **Business rules**:
  - Standard members: max 3 active loans; Premium: max 6
  - Suspended members cannot borrow books
  - Books with active loans cannot be deleted
  - Duplicate ISBN or duplicate member email are rejected
- **Overdue tracking** — dedicated endpoint lists all currently overdue loans
- **Error handling** — global exception handler returns clean JSON error responses
- **Seed data** — 7 books and 4 members pre-loaded on startup

---

## Tech Stack

| Layer        | Technology                              |
|--------------|-----------------------------------------|
| Framework    | Spring Boot 3.2.5                       |
| Language     | Java 17                                 |
| ORM          | Spring Data JPA / Hibernate             |
| Database     | H2 (in-memory, default) / MySQL (prod)  |
| Validation   | Jakarta Bean Validation                 |
| Build tool   | Maven                                   |
| Utilities    | Lombok                                  |

---

## Project Structure

```
library-management/
├── pom.xml
└── src/main/
    ├── java/com/library/
    │   ├── LibraryManagementApplication.java   # Entry point
    │   ├── model/
    │   │   ├── Book.java                       # Book entity
    │   │   ├── Member.java                     # Member entity (with enums)
    │   │   └── Loan.java                       # Loan entity + fine calc
    │   ├── repository/
    │   │   ├── BookRepository.java             # Custom search queries
    │   │   ├── MemberRepository.java
    │   │   └── LoanRepository.java             # Overdue query
    │   ├── service/
    │   │   ├── BookService.java                # Business logic
    │   │   ├── MemberService.java
    │   │   └── LoanService.java                # Issue/return + rules
    │   └── controller/
    │       ├── BookController.java             # REST endpoints
    │       ├── MemberController.java
    │       ├── LoanController.java
    │       └── GlobalExceptionHandler.java     # Centralized error handling
    └── resources/
        ├── application.properties              # Config + DB settings
        └── data.sql                            # Seed data
```

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Steps

```bash
# 1. Navigate to the project folder
cd library-management

# 2. Build and run
mvn spring-boot:run

# The server starts at http://localhost:8080
# H2 console available at http://localhost:8080/h2-console
#   JDBC URL: jdbc:h2:mem:librarydb  |  User: sa  |  Password: (blank)
```

---

## API Endpoints

### Books — `/api/books`

| Method | Endpoint              | Description                      |
|--------|-----------------------|----------------------------------|
| GET    | `/api/books`          | Get all books                    |
| GET    | `/api/books/{id}`     | Get book by ID                   |
| GET    | `/api/books/search?q=` | Search by title, author, genre  |
| GET    | `/api/books/available` | Books with available copies     |
| GET    | `/api/books/genre/{genre}` | Filter by genre             |
| POST   | `/api/books`          | Add a new book                   |
| PUT    | `/api/books/{id}`     | Update book details              |
| DELETE | `/api/books/{id}`     | Delete book (no active loans)    |

### Members — `/api/members`

| Method | Endpoint                    | Description                  |
|--------|-----------------------------|------------------------------|
| GET    | `/api/members`              | Get all members              |
| GET    | `/api/members/{id}`         | Get member by ID             |
| GET    | `/api/members/active`       | Get active members only      |
| POST   | `/api/members`              | Register new member          |
| PUT    | `/api/members/{id}`         | Update member details        |
| PATCH  | `/api/members/{id}/status?status=SUSPENDED` | Change status |
| DELETE | `/api/members/{id}`         | Delete member                |

### Loans — `/api/loans`

| Method | Endpoint                          | Description                        |
|--------|-----------------------------------|------------------------------------|
| GET    | `/api/loans`                      | Get all loans                      |
| GET    | `/api/loans/{id}`                 | Get loan by ID                     |
| GET    | `/api/loans/overdue`              | All currently overdue loans        |
| GET    | `/api/loans/member/{memberId}`    | Loans by member                    |
| GET    | `/api/loans/book/{bookId}`        | Loans by book                      |
| GET    | `/api/loans/status/{status}`      | Filter by ACTIVE/RETURNED/OVERDUE  |
| POST   | `/api/loans/issue?bookId=&memberId=` | Issue a book to a member        |
| PATCH  | `/api/loans/{id}/return`          | Return a book (calculates fine)    |

---

## Sample API Calls (curl)

```bash
# Get all books
curl http://localhost:8080/api/books

# Search books
curl "http://localhost:8080/api/books/search?q=clean"

# Add a new book
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Refactoring","author":"Martin Fowler","isbn":"978-0134757599","genre":"Technology","totalCopies":2}'

# Issue a book (bookId=1 to memberId=1)
curl -X POST "http://localhost:8080/api/loans/issue?bookId=1&memberId=1"

# Return a book (loanId=1)
curl -X PATCH http://localhost:8080/api/loans/1/return

# Get overdue loans
curl http://localhost:8080/api/loans/overdue
```

---

## Switching to MySQL

1. Uncomment the MySQL section in `application.properties`
2. Comment out the H2 section
3. Add MySQL dependency to `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

4. Create a database named `librarydb` in MySQL
5. Run `mvn spring-boot:run` — Hibernate will create the tables automatically

---

## Architecture Notes

- **Layered architecture**: Controller → Service → Repository — clean separation of concerns
- **Entity relationships**: `Loan` has `@ManyToOne` to both `Book` and `Member`
- **Business logic lives in services**, not controllers — controllers only handle HTTP
- **GlobalExceptionHandler** catches all errors and returns consistent JSON responses
- **@Transactional** on service methods ensures DB consistency (e.g., decrementing copies + saving loan atomically)
