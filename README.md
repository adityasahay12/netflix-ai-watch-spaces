# Netflix AI Watch Spaces

A backend application for collaborative watch parties, built with Java, Spring Boot, MySQL, REST APIs, and WebSocket communication.

## Project Overview

Netflix AI Watch Spaces is designed to allow multiple users to participate in shared watch spaces and synchronize playback through a host-controlled system.

The backend provides user authentication, watch-space management, membership handling, and real-time playback synchronization.

## Features

- **User Authentication:** Registration and login using JWT-based authentication.
- **Role-Based Access:** Secure access for authenticated users, with host-authorized playback controls.
- **Watch Space Management:** Create and manage shared watch spaces.
- **Invite-Based Joining:** Join an existing watch space using an invite code.
- **Playback Synchronization:** Update and retrieve playback position and playing status.
- **Real-Time Communication:** WebSocket and STOMP messaging for playback updates.
- **Access Control:** Validate user permissions for protected REST and WebSocket operations.
- **Database Integration:** Persist users, watch spaces, memberships, and playback state using MySQL.
- **Automated Testing:** Maven-based application and WebSocket tests.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| JWT | Token-based authentication |
| WebSocket / STOMP | Real-time communication |
| Maven | Build and dependency management |
| JUnit | Testing |

## Project Structure

```text
netflix-ai-watch-spaces/
├── src/
│   ├── main/
│   │   ├── java/com/watchspaces/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── NetflixAiWatchSpacesApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/watchspaces/
├── .mvn/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Prerequisites

Install the following before running the application:

- Java JDK 20 or compatible configured JDK
- MySQL Server
- Git
- Visual Studio Code or another Java IDE

## Database Configuration

Create the MySQL database:

```sql
CREATE DATABASE netflix_ai_watch_spaces;
```

Configure the following environment variables in PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/netflix_ai_watch_spaces"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_DATABASE_PASSWORD"
$env:JWT_SECRET="YOUR_BASE64_ENCODED_SECRET"
```

Do not commit actual passwords, JWT secrets, or other credentials to GitHub.

## Run the Application

Clone the repository:

```bash
git clone https://github.com/adityasahay12/netflix-ai-watch-spaces.git
```

Navigate into the project:

```bash
cd netflix-ai-watch-spaces
```

Run the application using Maven:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs locally at:

```text
http://localhost:8080
```

## API Overview

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/watch-spaces/join` | Join a watch space using an invite code |
| GET | `/api/v1/watch-spaces/{id}/playback` | Retrieve playback state |
| PUT | `/api/v1/watch-spaces/{id}/playback` | Update playback state (host-authorized) |
| GET | `/api/v1/test/protected` | Verify JWT-protected access |

Protected endpoints require a valid JWT access token in the Authorization header:

```text
Authorization: Bearer YOUR_ACCESS_TOKEN
```

## WebSocket Communication

The application uses
