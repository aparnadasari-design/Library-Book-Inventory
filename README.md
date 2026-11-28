# Library Book Inventory REST API

A RESTful API built with **Spring Boot** to manage a library's book inventory and handle issuing and returning copies. Built during a Spring Boot REST API workshop at my college, then extended with the issue/return flow, search filters, validation and centralised error handling.

## Tech Stack

- Java 25
- Spring Boot 4.1.1 (Spring Web MVC)
- Jakarta Bean Validation
- Maven
- SLF4J logging

## Features

- Create, read, update and delete books
- Search books by title, author or category (case-insensitive)
- Issue a book (decreases available copies) and return a book (increases them)
- Business rules enforced:
  - Cannot issue a book when no copies are available
  - Cannot return a book when all copies are already in the library
  - Cannot delete a book while some copies are issued
  - `availableCopies` cannot exceed `totalCopies`
- Request validation with clear field-level error messages
- Global exception handler returning consistent JSON errors with correct HTTP status codes
- Thread-safe issue/return operations

## Project Structure

```
src/main/java/com/example/Library
├── LibraryBookInventoryApplication.java   # Entry point
├── Book.java                              # Model + validation rules
├── BookController.java                    # REST endpoints
├── BookService.java                       # Business logic
├── BookNotFoundException.java             # Custom exception
└── GlobalExceptionHandler.java            # Centralised error handling
```

## API Endpoints

| Method | Endpoint | Description | Success |
|--------|----------|-------------|---------|
| GET | `/books` | List all books. Optional filters: `?title=`, `?author=`, `?category=` | 200 |
| GET | `/books/{id}` | Get one book | 200 |
| POST | `/books` | Add a book | 201 |
| PUT | `/books/{id}` | Update a book | 200 |
| DELETE | `/books/{id}` | Delete a book (only if no copies are issued) | 200 |
| POST | `/books/{id}/issue` | Issue one copy | 200 |
| POST | `/books/{id}/return` | Return one copy | 200 |

### Error responses

| Status | When |
|--------|------|
| 400 | Validation failed, malformed JSON, or `availableCopies > totalCopies` |
| 404 | Book id does not exist |
| 409 | Business rule broken (no copies to issue, already returned, deleting an issued book) |

### Example request

`POST /books`

```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "category": "Programming",
  "totalCopies": 5,
  "availableCopies": 5
}
```

Response `201 Created`

```json
{
  "id": 1,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "category": "Programming",
  "totalCopies": 5,
  "availableCopies": 5
}
```

`POST /books/1/issue` returns the book with `availableCopies` reduced to 4.

## Run Locally

**Prerequisites:** JDK 25 and Git (Maven wrapper is included).

```bash
git clone https://github.com/aparnadasari-design/Library-Book-Inventory.git
cd Library-Book-Inventory
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`. Test it with Postman or curl:

```bash
curl http://localhost:8080/books
```

## Screenshots

### List all books
![List all books](screenshots/list-books.png)

### Get a book by id
![Get book by id](screenshots/get-book-by-id.png)

### Search by category
![Search by category](screenshots/search-by-category.png)

### Book not found (404)
![Book not found](screenshots/book-not-found.png)

### Delete a book
![Delete a book](screenshots/delete-book.png)

## Limitations and Future Improvements

- Data is stored **in memory**, so it resets when the application restarts
- Add a database with Spring Data JPA (H2 or MySQL)
- Track who borrowed each book (members, due dates, fines)
- Unit and integration tests for the service and controller
- API documentation with Swagger / OpenAPI
- Authentication with Spring Security

## Author

**Aparna Dasari**, [LinkedIn](https://www.linkedin.com/in/aparna-dasari-2653b2331/) · [GitHub](https://github.com/aparnadasari-design)
