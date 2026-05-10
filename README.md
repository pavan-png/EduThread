<div align="center">

<br/>

```
███████╗██████╗ ██╗   ██╗████████╗██╗  ██╗██████╗ ███████╗ █████╗ ██████╗
██╔════╝██╔══██╗██║   ██║╚══██╔══╝██║  ██║██╔══██╗██╔════╝██╔══██╗██╔══██╗
█████╗  ██║  ██║██║   ██║   ██║   ███████║██████╔╝█████╗  ███████║██║  ██║
██╔══╝  ██║  ██║██║   ██║   ██║   ██╔══██║██╔══██╗██╔══╝  ██╔══██║██║  ██║
███████╗██████╔╝╚██████╔╝   ██║   ██║  ██║██║  ██║███████╗██║  ██║██████╔╝
╚══════╝╚═════╝  ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝╚═════╝
```

### Community-Driven Discussion Platform for Education

*Threaded discussions · Real-time chat · Resource sharing · Leaderboards — all built on pure Java*

<br/>

![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![WebSocket](https://img.shields.io/badge/WebSocket-010101?style=for-the-badge&logo=socketdotio&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

<br/>

</div>

---

## 💬 What is EduThread?

**EduThread** is a full-stack community forum platform built for educational environments. It brings together students, educators, and administrators in a structured, role-based discussion space — complete with real-time chat, a knowledge resource library, and a reputation leaderboard.

Built as a complete product: a secure Spring Boot backend serving server-side rendered Thymeleaf templates, with JWT authentication stored in HTTP-only cookies, STOMP-powered WebSockets for live chat, and a rich set of moderation tools for educators and admins.

<br/>

## ✨ Feature Modules

### 🧵 Threaded Discussions
Create and browse forum threads categorized by topic. Supports four thread types — **Discussion**, **Question**, **Announcement**, and **Resource** — with statuses: **Open**, **Closed**, **Resolved**, and **Archived**. Threads support tagging, likes, view counts, and nested reply chains.

### 💬 Real-Time Chat `(WebSocket · STOMP)`
Join live chat rooms powered by **Spring WebSocket + STOMP**. Messages are persisted and the last 50 messages per room are available on load. Join/leave events broadcast to all room subscribers in real time.

### 📚 Resource Library
Users can submit educational resources (files, links). Resources enter a **pending approval** state and are published only after an Educator or Administrator approves them. Tracks download counts per resource.

### 🏆 Leaderboard & Reputation
A reputation system awards points to users for community contributions. The leaderboard surfaces the most active members, encouraging engagement and quality answers.

### 🔔 Notifications
In-app notification system for thread activity and replies. Supports unread counts, per-notification mark-as-read, and bulk mark-all-read.

### 🛡️ Role-Based Access Control
Three roles with distinct permissions:
- **Student** — create threads, post replies, like, submit resources
- **Educator** — all student permissions + pin/lock threads, approve resources
- **Administrator** — full access + user management, role assignment, category management, admin dashboard

<br/>

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                      Thymeleaf Frontend                              │
│              (HTML Templates · CSS · Vanilla JS)                     │
│                                                                     │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ │
│  │  Forum   │ │  Thread  │ │   Chat   │ │Resources │ │Leaderboard│ │
│  │  Index   │ │  Detail  │ │   Room   │ │ Library  │ │   Page   │ │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘ │
│         ┌────────────────┐   ┌────────────────┐                     │
│         │  Profile Page  │   │  Admin Panel   │                     │
│         └────────────────┘   └────────────────┘                     │
└──────────────────────┬───────────────────┬──────────────────────────┘
                       │  REST API (Axios)  │  STOMP over WebSocket
                       ▼                   ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     Spring Boot 3.3 Backend                          │
│                                                                     │
│  AuthController    ─── /api/auth/**      (JWT cookie auth)          │
│  ThreadController  ─── /api/threads/**   (CRUD + like/pin/lock)     │
│  PostController    ─── /api/posts/**     (CRUD + like/accept)       │
│  CategoryController─── /api/categories/** (admin-managed)           │
│  ChatController    ─── /app/chat/**      (STOMP messaging)          │
│  ResourceController─── /api/resources/** (approve/download)         │
│  NotificationController /api/notifications/**                       │
│  UserController    ─── /api/users/**     (profile + leaderboard)    │
│  AdminController   ─── /api/admin/**     (stats + moderation)       │
│                                                                     │
│  ┌────────────────────────────────────────┐                         │
│  │           WebSocket / STOMP Layer       │                         │
│  │  /topic/chat/{roomId}  ← broadcast     │                         │
│  │  /app/chat/{roomId}/send               │                         │
│  │  /app/chat/{roomId}/join               │                         │
│  │  /app/chat/{roomId}/leave              │                         │
│  └────────────────────────────────────────┘                         │
│                                                                     │
│  JPA Entities: User · Thread · Post · Category                      │
│                ChatMessage · Resource · Notification                 │
└──────────────────────┬──────────────────────────────────────────────┘
                       │
              ┌────────┴────────┐
              │     MySQL DB    │
              └─────────────────┘
```

<br/>

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Frontend** | Thymeleaf 3, HTML5, CSS3, Vanilla JS |
| **Backend** | Java 17, Spring Boot 3.3.5, Spring Security 6 |
| **Real-Time** | Spring WebSocket, STOMP, SockJS |
| **Template Engine** | Thymeleaf + thymeleaf-extras-springsecurity6 |
| **Persistence** | Spring Data JPA, Hibernate, MySQL 8 |
| **Auth** | JWT (jjwt 0.11.5), HTTP-only cookies, BCrypt |
| **Validation** | Jakarta Validation, Hibernate Validator |
| **Build** | Maven 3.9+, Spring Boot DevTools |

<br/>

## 📁 Project Structure

```
eduthread/
└── src/main/java/com/eduthread/
    ├── controller/
    │   ├── AuthController.java          # Login, register, logout
    │   ├── ThreadController.java        # Thread CRUD + posts within threads
    │   ├── PostController.java          # Post CRUD + likes + accepted answers
    │   ├── CategoryController.java      # Forum categories (admin-managed)
    │   ├── ChatController.java          # STOMP WebSocket chat handler
    │   ├── ResourceController.java      # Educational resource library
    │   ├── NotificationController.java  # In-app notifications
    │   ├── UserController.java          # User profiles + leaderboard
    │   ├── AdminController.java         # Admin dashboard + moderation
    │   └── PageController.java          # Thymeleaf page routing
    │
    ├── service/
    │   ├── AuthService.java
    │   ├── ThreadService.java
    │   ├── PostService.java
    │   ├── CategoryService.java
    │   ├── ResourceService.java
    │   ├── NotificationService.java
    │   └── UserService.java
    │
    ├── model/
    │   ├── User.java           # Roles: STUDENT · EDUCATOR · ADMINISTRATOR
    │   ├── Thread.java         # Types: DISCUSSION · QUESTION · ANNOUNCEMENT · RESOURCE
    │   ├── Post.java           # Nested replies, accepted answers, likes
    │   ├── Category.java       # Forum categories with icons and colors
    │   ├── ChatMessage.java    # Persisted chat history
    │   ├── Resource.java       # Community resources with approval workflow
    │   └── Notification.java
    │
    ├── dto/                    # Request / Response DTOs
    ├── repository/             # Spring Data repositories
    ├── security/               # JWT filter, UserDetailsImpl
    └── config/                 # Security, WebSocket, Async, DataInitializer
```

```
src/main/resources/
    ├── templates/              # Thymeleaf HTML pages
    │   ├── index.html          # Home / landing page
    │   ├── forum.html          # Thread listing
    │   ├── thread.html         # Thread detail + replies
    │   ├── new-thread.html     # Thread creation form
    │   ├── chat.html           # Real-time chat room
    │   ├── resources.html      # Resource library
    │   ├── leaderboard.html    # User reputation ranking
    │   ├── profile.html        # User profile
    │   ├── admin.html          # Admin dashboard
    │   ├── login.html
    │   └── register.html
    └── static/
        ├── css/main.css
        └── js/main.js
```

<br/>

## 🚀 Getting Started

### Prerequisites

- Java 17+
- MySQL 8+
- Maven 3.9+

---

### 1. Clone the repository

```bash
git clone https://github.com/your-username/eduthread.git
cd eduthread
```

---

### 2. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE eduthread_db;
```

---

### 3. Configure the application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/eduthread_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT secret (change before deploying to production)
app.jwt.secret=YourSuperSecretKeyHere
app.jwt.expiration=86400000
```

---

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The app will be available at `http://localhost:8080`

> **Note:** On first launch, `DataInitializer` seeds the database with default categories and an admin account.

<br/>

## 🔌 API Reference

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new user account |
| `POST` | `/api/auth/login` | Login and receive JWT (set as HTTP-only cookie) |
| `POST` | `/api/auth/logout` | Clear the JWT cookie |

> All endpoints below require authentication via the `jwt` HTTP-only cookie.

---

### Threads

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/threads` | List all threads (paginated) |
| `GET` | `/api/threads/{id}` | Get a single thread |
| `GET` | `/api/threads/category/{categoryId}` | Filter threads by category |
| `GET` | `/api/threads/search?q=` | Search threads by keyword |
| `GET` | `/api/threads/trending` | Get trending threads |
| `GET` | `/api/threads/recent` | Get most recent threads |
| `GET` | `/api/threads/pinned` | Get pinned threads |
| `POST` | `/api/threads` | Create a new thread |
| `PUT` | `/api/threads/{id}` | Update a thread |
| `DELETE` | `/api/threads/{id}` | Delete a thread |
| `POST` | `/api/threads/{id}/like` | Toggle like on a thread |
| `POST` | `/api/threads/{id}/pin` | Pin/unpin a thread *(Educator / Admin)* |
| `POST` | `/api/threads/{id}/lock` | Lock/unlock a thread *(Educator / Admin)* |

---

### Posts

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/threads/{threadId}/posts` | Get all posts in a thread |
| `POST` | `/api/threads/{threadId}/posts` | Create a post in a thread |
| `PUT` | `/api/threads/posts/{postId}` | Update a post |
| `DELETE` | `/api/threads/posts/{postId}` | Delete a post |
| `POST` | `/api/threads/posts/{postId}/like` | Toggle like on a post |
| `POST` | `/api/threads/posts/{postId}/accept` | Mark post as accepted answer |

---

### Categories

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/categories` | List all active categories |
| `GET` | `/api/categories/{id}` | Get a category |
| `POST` | `/api/categories` | Create a category *(Admin only)* |
| `PUT` | `/api/categories/{id}` | Update a category *(Admin only)* |
| `DELETE` | `/api/categories/{id}` | Delete a category *(Admin only)* |

---

### Chat (WebSocket · STOMP)

| Destination | Direction | Description |
|---|---|---|
| `/app/chat/{roomId}/send` | Client → Server | Send a chat message |
| `/app/chat/{roomId}/join` | Client → Server | Broadcast join event |
| `/app/chat/{roomId}/leave` | Client → Server | Broadcast leave event |
| `/topic/chat/{roomId}` | Server → Client | Receive room messages |
| `GET /api/chat/{roomId}/history` | REST | Fetch last 50 messages |

---

### Resources

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/resources` | List all approved resources |
| `GET` | `/api/resources/search?q=` | Search resources |
| `POST` | `/api/resources` | Submit a new resource (pending approval) |
| `POST` | `/api/resources/{id}/approve` | Approve a resource *(Educator / Admin)* |
| `POST` | `/api/resources/{id}/download` | Increment download count + get URL |
| `DELETE` | `/api/resources/{id}` | Delete a resource *(Admin only)* |
| `GET` | `/api/resources/all` | List all resources including pending *(Admin only)* |

---

### Notifications

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/notifications` | Get all notifications for current user |
| `GET` | `/api/notifications/unread` | Get unread notifications |
| `GET` | `/api/notifications/count` | Get unread notification count |
| `POST` | `/api/notifications/{id}/read` | Mark a notification as read |
| `POST` | `/api/notifications/mark-all-read` | Mark all notifications as read |

---

### Users

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/users/me` | Get current user profile |
| `PUT` | `/api/users/me` | Update profile (name, bio, avatar) |
| `POST` | `/api/users/me/change-password` | Change password |
| `GET` | `/api/users/{id}` | Get a user's public profile |
| `GET` | `/api/users/leaderboard` | Get top users by reputation |
| `POST` | `/api/users/{id}/toggle-active` | Activate/deactivate user *(Admin only)* |
| `POST` | `/api/users/{id}/change-role` | Change user role *(Admin only)* |

---

### Admin

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/admin/stats` | Dashboard statistics |
| `GET` | `/api/admin/users` | List all users |
| `GET` | `/api/admin/threads` | List all threads |
| `GET` | `/api/admin/resources/pending` | List pending resource approvals |

<br/>

### Thread Creation — Example Request

```bash
curl -X POST http://localhost:8080/api/threads \
  -H "Content-Type: application/json" \
  --cookie "jwt=<your_token>" \
  -d '{
    "title": "How do I implement binary search in Java?",
    "content": "I am struggling with the mid-point calculation...",
    "categoryId": 2,
    "type": "QUESTION",
    "tags": ["java", "algorithms", "binary-search"]
  }'
```

```json
{
  "id": 42,
  "title": "How do I implement binary search in Java?",
  "type": "QUESTION",
  "status": "OPEN",
  "author": { "username": "john_doe", "reputationPoints": 120 },
  "likeCount": 0,
  "viewCount": 0,
  "createdAt": "2024-11-05T10:23:00"
}
```

### Chat Connection — Example (SockJS + STOMP)

```javascript
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, () => {
  stompClient.subscribe('/topic/chat/general', (message) => {
    const msg = JSON.parse(message.body);
    console.log(`${msg.senderName}: ${msg.content}`);
  });

  stompClient.send('/app/chat/general/join', {}, JSON.stringify({
    senderName: 'john_doe'
  }));
});
```

<br/>

## 👥 User Roles

| Permission | Student | Educator | Administrator |
|---|:---:|:---:|:---:|
| Browse threads & posts | ✅ | ✅ | ✅ |
| Create threads & posts | ✅ | ✅ | ✅ |
| Like threads & posts | ✅ | ✅ | ✅ |
| Accept answers (own thread) | ✅ | ✅ | ✅ |
| Submit resources | ✅ | ✅ | ✅ |
| Pin / lock threads | ❌ | ✅ | ✅ |
| Approve resources | ❌ | ✅ | ✅ |
| Manage categories | ❌ | ❌ | ✅ |
| Manage users & roles | ❌ | ❌ | ✅ |
| View admin dashboard | ❌ | ❌ | ✅ |

<br/>

## 📊 Admin Dashboard Metrics

| Metric | Description |
|---|---|
| **Total Users** | Count of all registered accounts |
| **Total Threads** | Count of all forum threads |
| **Total Posts** | Count of all replies and posts |
| **Total Categories** | Number of active forum categories |
| **Students / Educators / Admins** | Breakdown of users by role |
| **Pending Resources** | Resources awaiting approval |

<br/>

## 🔐 Security

- Passwords are hashed using **BCrypt** via Spring Security Crypto
- JWT tokens are issued on login and stored in an **HTTP-only cookie** (not accessible via JavaScript), providing XSS protection
- Token expiry is set to **24 hours** (`86400000ms`); expired tokens prompt automatic re-login
- Role-based method security is enforced with `@PreAuthorize` on all sensitive endpoints
- File upload is capped at **10 MB** per file and per request

<br/>

## 🌱 Thread Types & Statuses

### Thread Types

| Type | Use Case |
|---|---|
| `DISCUSSION` | General conversation and debate |
| `QUESTION` | Help requests — supports accepted answer marking |
| `ANNOUNCEMENT` | Official posts from Educators or Admins |
| `RESOURCE` | Threads that link or discuss learning materials |

### Thread Statuses

| Status | Meaning |
|---|---|
| `OPEN` | Active and accepting replies |
| `CLOSED` | No longer accepting new replies |
| `RESOLVED` | Question answered and marked complete |
| `ARCHIVED` | Preserved for reference, no new activity |

<br/>

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m 'Add some feature'`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

<br/>

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

<br/>

---

<div align="center">

Built with ☕ Java · 🌿 Spring Boot · 🔌 WebSocket · 🍃 Thymeleaf · 🔒 JWT

*EduThread — Where learning communities come to life.*

</div>
