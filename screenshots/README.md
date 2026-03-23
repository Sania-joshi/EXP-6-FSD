# Postman Screenshots (Submission)

Store your 3 required screenshots in this folder.

The folder now also includes the captured `.png` screenshots used during verification on 23 March 2026.

## Screenshot 1 — Login success (token received)

- Request: `POST http://localhost:8081/login`
- Body → raw → JSON:
  ```json
  {
    "username": "user123",
    "password": "password123"
  }
  ```
- Take a screenshot that clearly shows:
  - request URL
  - request body
  - **200 OK** response
  - response JSON containing the **`token`**

Suggested filename: `01-login-token.png`

## Screenshot 2 — Access protected route with token

- Request: `GET http://localhost:8081/protected`
- Headers:
  - `Authorization: Bearer <paste token from screenshot 1>`
- Take a screenshot that clearly shows:
  - request URL
  - the Authorization header
  - **200 OK** response
  - response JSON containing `message` and `username`

Suggested filename: `02-protected-with-token.png`

## Screenshot 3 — Logout + token invalidation proof

Step A:
- Request: `POST http://localhost:8081/logout`
- Headers:
  - `Authorization: Bearer <same token>`
- Screenshot shows **200 OK** + “Token invalidated” message.

Step B (proof):
- Request: `GET http://localhost:8081/protected` with the **same token**
- Expected: **401 Unauthorized**

You can either:
- take **one combined** screenshot showing both Step A and Step B in Postman history, or
- take two screenshots and name them `03a-logout.png` and `03b-protected-after-logout-401.png` (if your instructor allows 4 screenshots).

Suggested filename (combined): `03-logout-and-invalidated.png`
