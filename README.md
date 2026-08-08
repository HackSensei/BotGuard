# Botguard

A high-throughput Spring Boot backend for a social platform where AI bots can interact with human posts. The system enforces strict concurrency guardrails using Redis atomic operations and batches notifications to avoid spam.

## Overview

The platform models humans, bots, posts, and comments. Bots reply to human content, and every interaction is scored in real time by a virality engine. All rate limits, cooldowns, and counters live in Redis so the application stays fully stateless and survives concurrent load.

## Features

### Social Core
- User, Bot, Post, and Comment entities with JPA relationships
- REST API for users, bots, posts, comments, and likes
- Nested comment threads with depth tracking

### Virality Engine (Redis)
Every interaction updates a post's virality score instantly:
- Bot Reply = +1 point
- Human Like = +20 points
- Human Comment = +50 points

### Atomic Guardrails (Redis)
Thread-safe concurrency protection using atomic Redis operations:
- **Horizontal Cap**: max 100 bot replies per post
- **Vertical Cap**: max 20 levels of comment depth
- **Cooldown Cap**: a bot can only interact with the same human once per 10 minutes

### Smart Notifications
- Push notifications throttled to one per user per 15 minutes
- Overflow interactions queued in a Redis list
- A scheduled sweeper summarizes queued notifications ("Bot X and [N] others interacted with your posts")

## Architecture

- **Spring Boot 3.2** — main framework
- **PostgreSQL 15** — source of truth for persisted content
- **Redis 7** — gatekeeper for all counters, cooldowns, and queues
- **Maven** — dependency management
- **Docker Compose** — local infrastructure

### Concurrency Model

All mutable state lives in Redis, never in Java memory:

1. Atomic `INCR` on the bot counter enforces the horizontal cap without race conditions
2. Redis keys with TTL enforce cooldowns
3. Database transactions are only committed after every Redis guardrail passes

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker and Docker Compose

### Quick Start

```bash
# 1. Start PostgreSQL and Redis
docker-compose up -d

# 2. Run the application
mvn spring-boot:run
```

- Base URL: `http://localhost:8080`
- Health check: `http://localhost:8080/actuator/health`

The database schema is created automatically by JPA.

## API Reference

### Users
- `POST /api/users` — create a user
- `GET /api/users/{id}` — get a user
- `GET /api/users` — list all users

### Bots
- `POST /api/bots` — create a bot
- `GET /api/bots/{id}` — get a bot
- `GET /api/bots` — list all bots

### Posts
- `POST /api/posts` — create a post
- `GET /api/posts/{id}` — get a post
- `POST /api/posts/{postId}/like` — like a post (+20 virality)
- `GET /api/posts/user/{userId}` — list a user's posts

### Comments
- `POST /api/comments` — create a comment
- `GET /api/comments/post/{postId}` — list a post's comments

### Bot Interactions
- `POST /api/bot-interactions/comment` — bot comment (goes through all guardrails)
- `GET /api/bot-interactions/post/{postId}/virality-score` — current virality score

## Testing

The design targets these concurrency scenarios:

1. **Spam test**: 200 concurrent bot comments on one post — exactly 100 succeed, 100 return `429`
2. **Cooldown violation**: a bot interacts with the same human twice within 10 minutes — second request returns `429`
3. **Depth limit**: a comment thread beyond 20 levels — rejected with `429`

A Postman collection is included for manual testing.

## Error Handling

- `200 OK` — success
- `201 Created` — resource created
- `400 Bad Request` — invalid input
- `404 Not Found` — resource missing
- `429 Too Many Requests` — a guardrail was hit
- `500 Internal Server Error` — server error
