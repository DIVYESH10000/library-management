# Library Management System

A RESTful backend application built with Java and Spring Boot for managing library books and their associated authors.

## Overview

The Library Management System provides REST APIs to create books, retrieve all available book records, and search for individual books using their ISBN.

The application follows a layered architecture, separating HTTP request handling, business logic, data persistence, and exception handling.

## Technology Stack

- **Language:** Java
- **Framework:** Spring Boot
- **Persistence:** Spring Data JPA, Hibernate
- **Database:** H2
- **Build Tool:** Maven
- **Validation:** Jakarta Bean Validation
- **Libraries:** Lombok
- **Testing:** JUnit, Spring Boot Test

## Features

- Create books with ISBN, title, and author information.
- Retrieve all books.
- Retrieve a book using its ISBN.
- Validate incoming API requests.
- Prevent duplicate ISBN entries.
- Verify author existence before creating a book.
- Handle application exceptions with appropriate HTTP status codes.
- Separate entities from API request and response DTOs.

## Project Architecture

The application follows a layered structure:

- **Controller:** Handles incoming HTTP requests and returns responses.
- **Service:** Contains business logic and coordinates repository operations.
- **Repository:** Handles database access through Spring Data JPA.
- **Entity:** Represents database entities and relationships.
- **DTO:** Defines the data exchanged between the client and API.
- **Exception:** Contains custom exceptions and centralized exception handling.

## API Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| POST | `/api/books` | Create a new book | 201 Created |
| GET | `/api/books` | Retrieve all books | 200 OK |
| GET | `/api/books/isbn/{isbn}` | Retrieve a book by ISBN | 200 OK |

### Create a Book

**POST** `/api/books`

Example request:

```json
{
  "isbn": "9780132350884",
  "title": "Clean Code",
  "authorId": 1
}
```

Example response:

```json
{
  "id": 1,
  "isbn": "9780132350884",
  "title": "Clean Code",
  "authorName": "Robert C. Martin"
}
```

*Note: The example assumes an author with ID 1 already exists.*

### Retrieve All Books

**GET** `/api/books`

Returns a list of books.

### Retrieve a Book by ISBN

**GET** `/api/books/isbn/9780132350884`

Returns the matching book or a 404 response if it does not exist.

## Database Model

The application uses two main entities:

- **AuthorEntity:** Stores author information such as ID, name, and age.
- **BookEntity:** Stores book information such as ID, ISBN, and title.

Each book is associated with an author through a many-to-one relationship. The book's ISBN is unique, and its title and author reference are mandatory.

## Exception Handling

The application uses `@RestControllerAdvice` to centralize exception handling.

| Scenario | HTTP Status |
|---|---|
| Duplicate ISBN | 409 Conflict |
| Book not found | 404 Not Found |
| Author not found | 404 Not Found |
| Request validation failure | 400 Bad Request |

Errors are returned using a common `ApiError` response structure.

## Running the Application

### Prerequisites

- Java JDK
- Maven (or the included Maven wrapper)

### Run using Maven

On Windows:

```bash
mvnw.cmd spring-boot:run
```

On Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application uses an in-memory H2 database configured in `application.properties`.

### H2 Database Console

The H2 console is configured at:

```text
http://localhost:8080/h2-console
```

Database URL:

```text
jdbc:h2:mem:librarydb
```

Username: `sa`

Password: leave blank.

## Running Tests

On Windows:

```bash
mvnw.cmd test
```

On Linux/macOS:

```bash
./mvnw test
```

## Future Improvements

- Add book update and deletion endpoints.
- Add author management endpoints.
- Implement pagination and sorting.
- Introduce authentication and role-based authorization.
- Expand API documentation and integration testing.
