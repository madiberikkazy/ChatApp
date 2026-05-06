# Chat App

A complete chat application with text messages, photo attachments, and pin-code-protected chats.

- **Backend:** Spring Boot 3.2 + JPA + H2 (file-based, no DB setup needed)
- **Frontend:** React 18 + Vite + Axios

---

## Prerequisites

You need these installed:

| Tool          | Version | Check command       |
|---------------|---------|---------------------|
| **Java JDK**  | 17+     | `java -version`     |
| **Maven**     | 3.6+    | `mvn -version`      |
| **Node.js**   | 18+     | `node --version`    |
| **npm**       | 9+      | `npm --version`     |

Install links:
- Java: https://adoptium.net/
- Maven: https://maven.apache.org/download.cgi
- Node.js: https://nodejs.org/ (this includes npm)

---

## How to run

You need **two terminals** open — one for the backend, one for the frontend.

### Terminal 1 — Backend

```bash
cd backend
mvn spring-boot:run
```

The first run downloads dependencies (1-3 minutes). When you see something like:

```
Tomcat started on port 8080
Started ChatAppApplication in X.XXX seconds
```

the backend is ready at http://localhost:8080.

### Terminal 2 — Frontend

```bash
cd frontend
npm install        # only the first time
npm run dev
```

When you see:

```
VITE v5.x.x  ready in X ms
➜  Local:   http://localhost:5173/
```

open **http://localhost:5173** in your browser.

---

## Using the app

1. **Register** two users (open in two different browsers or use one regular + one incognito window so you can chat between them).
2. Sign in. Click **+ New** in the sidebar to create a chat. Pick the other user as a member.
3. Click the chat in the sidebar.
4. Type a message and press **Enter** or click **Send** — text message sent.
5. Click the **📷** button to attach a photo, then send.
6. Click **🔒 Set pin code** in the chat header to protect the chat. Next time anyone opens it, they'll need the pin.

---

## Project structure

```
chat-app/
├── backend/
│   ├── pom.xml                                    Maven build file
│   └── src/main/
│       ├── java/com/example/chatapp/
│       │   ├── ChatAppApplication.java            Spring Boot entry point
│       │   ├── config/WebConfig.java              CORS + BCrypt bean
│       │   ├── controller/
│       │   │   ├── AuthController.java            /api/auth/{login, register}
│       │   │   ├── UserController.java            /api/users
│       │   │   └── ChatController.java            /api/chats/* (chats, messages, pin, photo)
│       │   ├── entity/
│       │   │   ├── User.java
│       │   │   ├── Chat.java                      Has pinCode field
│       │   │   └── Message.java                   Has photo bytes (lazy-loaded)
│       │   ├── repository/
│       │   │   ├── UserRepository.java
│       │   │   ├── ChatRepository.java
│       │   │   └── MessageRepository.java
│       │   ├── service/
│       │   │   ├── UserService.java               Register/login with BCrypt
│       │   │   ├── ChatService.java               Pin set/verify (BCrypt-hashed)
│       │   │   └── MessageService.java            Saves text + photo bytes
│       │   ├── dto/                               Request/response DTOs
│       │   └── exception/
│       │       ├── ApiException.java
│       │       └── GlobalExceptionHandler.java
│       └── resources/application.properties       H2 + multipart config
└── frontend/
    ├── package.json
    ├── vite.config.js                             Proxy /api → :8080
    ├── index.html
    └── src/
        ├── main.jsx
        ├── App.jsx                                Layout + auth state
        ├── App.css                                All styles
        ├── api/api.js                             Axios calls to backend
        └── components/
            ├── Login.jsx                          Sign in / register
            ├── ChatList.jsx                       Sidebar with create-chat modal
            ├── ChatWindow.jsx                     Messages + pin lock screen
            ├── Message.jsx                        Single message bubble (renders photo)
            ├── MessageInput.jsx                   Text + 📷 photo upload
            ├── PinCodeDialog.jsx                  Set pin code
            └── PinVerifyDialog.jsx                Enter pin to unlock chat
```

---

## API endpoints

| Method | Path                                       | Body / Params                          | Notes                       |
|--------|--------------------------------------------|----------------------------------------|-----------------------------|
| POST   | `/api/auth/register`                       | JSON `{username, password}`            |                             |
| POST   | `/api/auth/login`                          | JSON `{username, password}`            |                             |
| GET    | `/api/users`                               |                                        | List all users              |
| POST   | `/api/chats`                               | JSON `{name, creatorId, memberIds}`    | Create chat                 |
| GET    | `/api/chats?userId=X`                      |                                        | List user's chats           |
| GET    | `/api/chats/{chatId}`                      |                                        | Single chat info            |
| POST   | `/api/chats/{chatId}/messages`             | **multipart**: content, photo, senderId| Send message + optional photo |
| GET    | `/api/chats/{chatId}/messages`             |                                        | List messages               |
| GET    | `/api/chats/messages/{messageId}/photo`    |                                        | Stream photo bytes          |
| POST   | `/api/chats/{chatId}/pin`                  | **JSON** `{pinCode}`                   | Set pin (the fixed endpoint)|
| POST   | `/api/chats/{chatId}/pin/verify`           | JSON `{pinCode}`                       | Returns `{valid: bool}`     |
| DELETE | `/api/chats/{chatId}/pin`                  |                                        | Remove pin                  |

---

## How the two features work

### Photo upload (stored in DB as bytes)

1. The user picks an image. The frontend builds a `FormData` and POSTs to `/api/chats/{id}/messages` as `multipart/form-data`.
2. The backend reads `MultipartFile`, stores bytes in the `messages.photo` column (`@Lob` + `LAZY` so messages list queries don't load the bytes).
3. The message list response only includes `hasPhoto: true/false`, not the bytes.
4. To display, the React `<img>` points at `/api/chats/messages/{id}/photo`, which streams the bytes back with the correct `Content-Type`.

### Pin code (the bug fix)

The error you had was:
```
Content-Type 'application/x-www-form-urlencoded;charset=UTF-8' is not supported
```

It happened because the React side was sending the pin as form data, but the backend was annotated with `@RequestBody` (expecting JSON).

**The fix is in `frontend/src/api/api.js`:**

```js
// Pass an OBJECT — axios serializes it as JSON automatically
setPin: (chatId, pinCode) =>
  api.post(`/chats/${chatId}/pin`, { pinCode }).then(r => r.data),
```

The backend matches with:

```java
@PostMapping(value = "/{chatId}/pin", consumes = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<...> setPin(@PathVariable Long chatId, @RequestBody PinRequest req) { ... }
```

Pin codes are stored as **BCrypt hashes**, never plaintext.

---

## Database

H2 is used as a file-based DB. Data persists in `backend/data/chatdb.mv.db`.

You can browse it at **http://localhost:8080/h2-console** while the backend is running:

- **JDBC URL:** `jdbc:h2:file:./data/chatdb`
- **Username:** `sa`
- **Password:** *(leave empty)*

To start fresh, stop the backend and delete the `backend/data/` folder.

---

## Common issues

**Port 8080 already in use** → change `server.port` in `backend/src/main/resources/application.properties` and update the proxy in `frontend/vite.config.js`.

**`mvn` not found** → install Maven, or use the included `pom.xml` from any IDE that supports Maven (IntelliJ, VS Code with Java extensions, Eclipse).

**Frontend can't reach backend** → make sure the backend is running on port 8080 first. Check with `curl http://localhost:8080/api/users` — should return `[]`.

**"Bean validation provider not found"** → run `mvn clean install` once to rebuild dependencies.

---

## Production notes (don't ship as-is)

This is a learning/demo project. Before using it for real:

- Add **Spring Security** with sessions or JWT — currently `senderId` comes from the client, which means anyone can impersonate anyone.
- Move photos to **object storage** (S3, etc.) instead of the DB — DB blob storage doesn't scale.
- Switch from H2 to **PostgreSQL/MySQL**. (Just change the JDBC URL and dependencies; entities work as-is, except `BYTEA` for Postgres instead of `LONGBLOB`.)
- Add **WebSocket** for real-time messaging — right now you'd need to refresh to see new messages from others.
