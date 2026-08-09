# Library Management System

A full-stack library management application for tracking books, members, and
book issue/return records with overdue fine calculation.

## Tech stack

**Backend**
- Java 17, Spring Boot 3
- Spring Data JPA / Hibernate
- H2 in-memory database
- Lombok
- Bean Validation
- JUnit 5 + Mockito

**Frontend**
- React (Vite)
- Plain `fetch` calls, no state library

## Project structure

```
library/       Spring Boot backend
library-ui/    React frontend
```

## Running the backend

```
cd library
mvn spring-boot:run
```

The API runs on `http://localhost:8080`. The H2 console is available at
`http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:librarydb`, user
`sa`, no password).

## Running the frontend

```
cd library-ui
npm install
npm run dev
```

The app runs on `http://localhost:5173`.

## API overview

| Method | Endpoint                        | Description              |
|--------|----------------------------------|---------------------------|
| GET    | `/api/books`                    | List all books           |
| GET    | `/api/books/available`          | List available books     |
| GET    | `/api/books/{id}`               | Get a book by id         |
| POST   | `/api/books`                    | Add a book                |
| PUT    | `/api/books/{id}`               | Update a book             |
| DELETE | `/api/books/{id}`               | Delete a book             |
| GET    | `/api/members`                  | List all members         |
| POST   | `/api/members`                  | Add a member               |
| GET    | `/api/issues`                   | List all issue records   |
| POST   | `/api/issues/issue?bookId=&memberId=` | Issue a book to a member |
| PUT    | `/api/issues/return/{issueId}`  | Return a book             |

## Business rules

- Loan period is 14 days from the issue date.
- Fine is charged at ₹5/day for each day a book is returned late.
- A book cannot be issued if it is already checked out (returns HTTP 409).

## Running tests

```
cd library
mvn test
```
