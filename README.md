# EXP-6-FSD

## Experiment 6: JWT Authentication with Spring Boot

This project demonstrates JWT-based authentication in a Spring Boot backend.

## Features

- Login endpoint that validates username and password and returns a JWT token
- Protected route that requires `Authorization: Bearer <token>`
- Logout endpoint that invalidates the JWT by blacklisting its `jti`
- H2 in-memory database with a seeded default user
- Postman collection for easy testing
- Integration test for login, protected access, logout, and invalidated token reuse

## Tech Stack

- Spring Boot 3
- Spring Security
- Spring Data JPA
- H2 Database
- JJWT
- Maven
- Java 17

## Default Credentials

- Username: `user123`
- Password: `password123`

## Run the Project

```bash
./mvnw spring-boot:run
```

The server runs on `http://localhost:8081`.

## API Endpoints

### 1. Login

`POST /login`

Request body:

```json
{
  "username": "user123",
  "password": "password123"
}
```

Response:

```json
{
  "token": "<jwt token>"
}
```

### 2. Protected Route

`GET /protected`

Header:

```text
Authorization: Bearer <jwt token>
```

Response:

```json
{
  "username": "user123",
  "message": "Access granted to protected route"
}
```

### 3. Logout

`POST /logout`

Header:

```text
Authorization: Bearer <jwt token>
```

Response:

```json
{
  "message": "Logged out. Token invalidated."
}
```

After logout, using the same token on `/protected` returns `401 Unauthorized`.

## Submission Files

- Postman collection: `postman/jwt-auth-project.postman_collection.json`
- Screenshot guide: `screenshots/README.md`
- Verified live outputs: `screenshots/live-api-outputs.md`
- Captured screenshot images: `screenshots/*.png`

## Test Command

```bash
./mvnw test
```
