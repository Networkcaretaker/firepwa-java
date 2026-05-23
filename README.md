# Firebase Java Backend (Spring Boot)

A simple REST API using Spring Boot + Firebase Admin SDK.
Auth is handled via Firebase ID tokens. Data is stored in Firestore.

---

## Prerequisites

- Java 17+ (`java -version`)
- Maven 3.8+ (`mvn -version`)
- A Firebase project with Firestore enabled

---

## Setup

### 1. Get your Firebase service account key

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Project Settings → Service Accounts → **Generate new private key**
3. Save the downloaded JSON as:
   ```
   src/main/resources/firebase-service-account.json
   ```
   > ⚠️ Never commit this file to git. Add it to `.gitignore`.

### 2. Update application.properties

```properties
firebase.project-id=your-actual-project-id
```

### 3. Run the server

```bash
mvn spring-boot:run
```

Server starts on `http://localhost:8080`

---

## API Reference

All protected endpoints require an `Authorization: Bearer <firebase-id-token>` header.

To get an ID token on the client:
```javascript
const user = firebase.auth().currentUser;
const token = await user.getIdToken();
```

---

### Auth

#### `POST /api/auth/verify`
Verifies a Firebase ID token.

**Body:**
```json
{ "idToken": "eyJhbGci..." }
```

**Response 200:**
```json
{
  "uid": "abc123",
  "email": "user@example.com",
  "name": "Jane Doe"
}
```

---

### Items CRUD

#### `POST /api/items` — Create
**Body:**
```json
{ "name": "My Item", "description": "Some description" }
```
**Response 201:**
```json
{ "id": "auto-generated-id", "name": "My Item", "description": "Some description", "ownerId": "uid" }
```

---

#### `GET /api/items` — List all
**Response 200:** Array of items

---

#### `GET /api/items/{id}` — Get one
**Response 200:** Single item | **404** if not found

---

#### `PUT /api/items/{id}` — Update
**Body:** (only include fields to update)
```json
{ "name": "Updated name" }
```
**Response 200:** Updated item

---

#### `DELETE /api/items/{id}` — Delete
**Response 204** (no body) | **404** if not found

---

## Project Structure

```
src/main/java/com/example/firebase/
├── FirebaseBackendApplication.java   # Entry point (like main.py / index.js)
├── config/
│   └── FirebaseConfig.java           # Firebase SDK initialization
├── controller/
│   ├── AuthController.java           # Auth routes (/api/auth)
│   └── ItemController.java           # CRUD routes (/api/items)
├── service/
│   ├── AuthService.java              # Token verification logic
│   └── ItemService.java              # Firestore operations
└── model/
    └── Item.java                     # Data class (like a dataclass or interface)
```

---

## Java Concepts Cheat Sheet (for Python/Node devs)

| Concept | Python | Node.js | Java (this project) |
|---|---|---|---|
| Package manager | pip | npm | Maven (pom.xml) |
| Entry point | `if __name__ == "__main__"` | `index.js` | `main()` in `@SpringBootApplication` |
| Route definition | `@app.post("/")` | `router.post("/")` | `@PostMapping("/")` |
| Dependency injection | manual / DI frameworks | manual imports | `@Autowired` |
| Async | `async/await` | `async/await` | `ApiFuture` + `.get()` |
| Type annotations | optional (`int`, `str`) | optional (TypeScript) | required (`String`, `int`) |
| Null handling | `None` | `null/undefined` | `null` (watch for NullPointerException!) |

---

## Next Steps

- **Add a Filter** for auth (instead of checking the token in every controller)
- **Add Spring Security** for role-based access control
- **Add input validation** with `@Valid` and `jakarta.validation`
- **Add error handling** with `@ControllerAdvice` for global exception handling
- **Add tests** with JUnit 5 and Mockito
