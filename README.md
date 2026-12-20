<p align="center">
    <img width="230" alt="donda" src="https://github.com/user-attachments/assets/5b0c2b6d-ec51-4757-b771-fc58f190471d" />
</p>

<div align="center">
  <p><strong>Real-time voice, video, and messaging platform.</strong></p>
  <p><em>Backend API ready; native desktop client in Rust (<code>iced</code>) in active development.</em></p>
</div>

## Tech Stack

<div align="center">

[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.x-brightgreen?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white)](https://flywaydb.org/)
[![WebSocket](https://img.shields.io/badge/WebSocket-Raw-010101?style=for-the-badge)](https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API)
[![LiveKit](https://img.shields.io/badge/LiveKit-Roadmap-1F8EF1?style=for-the-badge)](https://livekit.io/)
[![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Rust](https://img.shields.io/badge/Rust-Client-DEA584?style=for-the-badge&logo=rust&logoColor=black)](https://www.rust-lang.org/)

</div>

## Ecosystem

| Component | Status | Stack | Description |
|-----------|--------|-------|-------------|
| **Backend API** | Ready | Java 21, Spring Boot 4.2, PostgreSQL, Flyway, WebSocket | REST API, JWT + refresh token auth, SQL migrations, servers/channels, paginated messages, and raw WS events |
| **Desktop Client** | In Progress | Rust, Iced | Native desktop client for chat, presence, and future voice/video/screen-sharing rooms |

## Features

- Account registration, JWT authentication, refresh token rotation, and session revocation
- User profile lookup (by ID, username, or authenticated session) and profile updates
- Server creation, invite lookup, joining, membership listing, leaving, kicking, and deletion
- Channel creation, listing, updating, and deletion within servers
- Paginated channel messaging (`size = 50` default), editing, and deletion
- Real-time messaging and presence over raw WebSocket (no STOMP)
- Versioned PostgreSQL schema migrations with Flyway
- Voice, video, and screen-sharing rooms via LiveKit (planned / not yet configured)

## Architecture

The backend exposes a REST API for authentication, user profiles, servers, channels, and message history, paired with a **raw WebSocket** layer for low-overhead real-time events without STOMP framing. PostgreSQL stores users, refresh tokens, servers, channels, memberships, and messages, with schema changes managed via Flyway migrations. LiveKit (WebRTC) is planned for future voice, video, and screen-sharing support.

## API Endpoints

### Authentication (`/auth`)

| Method | Route | Description |
|--------|-------|-------------|
| `POST` | `/auth/register` | Register a new user account |
| `POST` | `/auth/login` | Authenticate and return access and refresh tokens |
| `POST` | `/auth/refresh` | Rotate and issue a new access/refresh token pair |
| `POST` | `/auth/logout` | Revoke a refresh token |

### Users (`/users`)

| Method | Route | Description |
|--------|-------|-------------|
| `GET` | `/users/me` | Get the authenticated user's profile |
| `PATCH` | `/users` | Update the authenticated user's profile |
| `GET` | `/users/{userId}` | Get a user by ID |
| `GET` | `/users/username/{username}` | Get a user by username |

### Servers (`/servers`)

| Method | Route | Description |
|--------|-------|-------------|
| `POST` | `/servers` | Create a new server |
| `GET` | `/servers/me` | List servers the authenticated user belongs to |
| `GET` | `/servers/invite/{inviteCode}` | Look up a server by invite code |
| `POST` | `/servers/join/{inviteCode}` | Join a server using an invite code |
| `PATCH` | `/servers/{serverId}` | Update server details |
| `GET` | `/servers/{serverId}/members` | List members of a server |
| `DELETE` | `/servers/{serverId}/leave` | Leave a server |
| `DELETE` | `/servers/{serverId}/kick/{targetUserId}` | Kick a member from a server |
| `DELETE` | `/servers/{serverId}` | Delete a server |

### Channels (`/servers/{serverId}/channels`)

| Method | Route | Description |
|--------|-------|-------------|
| `POST` | `/servers/{serverId}/channels` | Create a channel in a server |
| `GET` | `/servers/{serverId}/channels` | List channels in a server |
| `PATCH` | `/servers/{serverId}/channels/{channelId}` | Update a channel |
| `DELETE` | `/servers/{serverId}/channels/{channelId}` | Delete a channel |

### Messages (`/channels/{channelId}/messages`)

| Method | Route | Description |
|--------|-------|-------------|
| `POST` | `/channels/{channelId}/messages` | Send a message to a channel |
| `GET` | `/channels/{channelId}/messages` | List paginated messages in a channel (`Pageable`, default `50`) |
| `PATCH` | `/channels/{channelId}/messages/{messageId}` | Edit a message |
| `DELETE` | `/channels/{channelId}/messages/{messageId}` | Delete a message |

## WebSocket Protocol

Raw WebSocket frames (no STOMP) using typed JSON envelopes:

### Client -> Server (`WsSendMessageRequestDTO`)

```json
{
  "type": "WsEventType",
  "channelId": "uuid",
  "messageId": "uuid",
  "content": "string"
}
```

### Server -> Client (`WsResponseMessageDTO`)

```json
{
  "type": "WsOutboundType",
  "data": {}
}
```

## Authentication

Authenticate via `POST /auth/login` and attach the access token to protected REST requests:

```http
Authorization: Bearer <token>
```

Use `POST /auth/refresh` to renew tokens and `POST /auth/logout` to revoke the refresh token.

## Getting Started

### Prerequisites

- Java 21
- Maven (or `./mvnw`)
- PostgreSQL (with Flyway migrations in `src/main/resources/db/migration`)

### Environment Variables

| Variable | Description |
|----------|-------------|
| `DATABASE_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/backend` |
| `DATABASE_USERNAME` | Database username |
| `DATABASE_PASSWORD` | Database password |
| `JWT_KEY` | Secret key used to sign JWTs |

### Configuration

`application.properties`:

```properties
spring.application.name=backend

spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USERNAME}
spring.datasource.password=${DATABASE_PASSWORD}

jwt.secret=${JWT_KEY}
jwt.expiration=900000
jwt.refresh.expiration=604800000
```

### Run the Backend

Flyway migrations are applied automatically on startup (when configured to do so):

```bash
./mvnw spring-boot:run
```

### Run Tests

```bash
./mvnw test
```

---

<div align="center">

Built by [rafael-vincensi](https://github.com/rafael-vincensi)

</div>
