# Live API Outputs

These were captured from the running app on `http://localhost:8081` on 23 March 2026.

## 1. Login

Request:

```http
POST /login
Content-Type: application/json

{
  "username": "user123",
  "password": "password123"
}
```

Response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMTIzIiwianRpIjoiM2ZjMjExMTUtMzNiYy00ZjQwLWI0NWEtOTQ0MzM2YWI2ZGUyIiwiaWF0IjoxNzc0MjQ5MDUyLCJleHAiOjE3NzQyNTI2NTJ9.kUFlkyBAEDpzktqhZiflw30bq0fJS0pejXmIdIf7LVs"
}
```

Status: `200 OK`

## 2. Protected Route

Request:

```http
GET /protected
Authorization: Bearer <token>
```

Response:

```json
{
  "username": "user123",
  "message": "Access granted to protected route"
}
```

Status: `200 OK`

## 3. Logout

Request:

```http
POST /logout
Authorization: Bearer <token>
```

Response:

```json
{
  "message": "Logged out. Token invalidated."
}
```

Status: `200 OK`

## 4. Protected Route After Logout

Request:

```http
GET /protected
Authorization: Bearer <same token>
```

Response:

```json
{
  "error": "Token has been logged out"
}
```

Status: `401 Unauthorized`
