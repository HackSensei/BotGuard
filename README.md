# Spring Boot Grid07 Intern Assignment

A comprehensive Spring Boot application implementing a bot interaction system with Redis atomic locks and PostgreSQL database integration.

## Overview

This project implements a social media-like platform where bots can interact with human posts through comments, with sophisticated concurrency controls and notification management.

## Features

### Phase 1: Core API & Database Setup ✅
- **Database Schema**: User, Bot, Post, Comment entities with JPA relationships
- **REST Endpoints**: 
  - POST /api/posts - Create new post
  - POST /api/posts/{postId}/comments - Add comment to post  
  - POST /api/posts/{postId}/like - Like post (+20 virality points)

### Phase 2: Redis Virality Engine & Atomic Locks ✅
- **Virality Scoring**: Real-time scoring with Redis
  - Bot Reply = +1 Point
  - Human Like = +20 Points  
  - Human Comment = +50 Points
- **Atomic Locks**: Thread-safe concurrency protection
  - Horizontal Cap: 100 bot replies max per post
  - Vertical Cap: 20 levels max comment depth
  - Cooldown Cap: 10 minutes between bot-human interactions

### Phase 3: Smart Notification Engine ✅
- **Redis Throttler**: 15-minute notification cooldown with pending_notifs list
- **CRON Sweeper**: @Scheduled task every 5 minutes with summarized notifications

### Phase 4: Production Readiness ✅
- **Race Conditions**: Redis atomic operations handle 200+ concurrent requests
- **Statelessness**: All counters/cooldowns in Redis (no Java memory)
- **Data Integrity**: Database transactions only after Redis guardrails pass
- **Smart Batching**: Summarizes multiple interactions into single notifications

## Architecture

### Technology Stack
- **Spring Boot 3.2.0** - Main framework
- **PostgreSQL** - Primary database for data persistence
- **Redis** - Caching, atomic operations, and rate limiting
- **Maven** - Dependency management
- **Docker Compose** - Container orchestration

### Thread Safety & Concurrency Control

#### Thread Safety & Concurrency Control
The application guarantees thread safety through Redis atomic operations:

1. **Horizontal Bot Cap**: Atomic increment operations prevent race conditions
2. **Cooldown Management**: Redis SET with TTL ensures proper cooldown enforcement
3. **Statelessness**: All counters and cooldowns stored in Redis, not Java memory

## Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker and Docker Compose

### Quick Start

1. **Start Infrastructure**:
   ```bash
   docker-compose up -d
   ```

2. **Run Application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Access API**:
   - Base URL: `http://localhost:8080`
   - Health Check: `http://localhost:8080/actuator/health`

### Database Schema
The application automatically creates the database schema using JPA DDL:
- `users` - User information
- `bots` - Bot configuration
- `posts` - Post content and metadata
- `comments` - Comment hierarchy and relationships

## API Documentation

### Core Endpoints

#### Users
- `POST /api/users` - Create user
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users` - Get all users

#### Bots
- `POST /api/bots` - Create bot
- `GET /api/bots/{id}` - Get bot by ID
- `GET /api/bots` - Get all bots

#### Posts
- `POST /api/posts` - Create post
- `GET /api/posts/{id}` - Get post by ID
- `POST /api/posts/{postId}/like` - Like post
- `GET /api/posts/user/{userId}` - Get user's posts

#### Comments
- `POST /api/comments` - Create comment
- `GET /api/comments/post/{postId}` - Get post comments

#### Bot Interactions
- `POST /api/bot-interactions/comment` - Create bot comment with atomic locks
- `GET /api/bot-interactions/post/{postId}/virality-score` - Get post virality score

## Testing Scenarios

### Concurrency Testing
The application is designed to handle concurrent requests and enforces all rate limits properly.

1. **Spam Test**: 200 concurrent bot comments on single post
   - Expected: Exactly 100 comments succeed, 100 rejected with 429 status

2. **Cooldown Violation**: Bot tries to interact with same human twice in 10 minutes
   - Expected: Second interaction rejected with 429 status

3. **Depth Limit**: Comment thread deeper than 20 levels
   - Expected: Deep comments rejected with 429 status

## Error Handling

### HTTP Status Codes
- `200 OK` - Successful operation
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid input data
- `404 Not Found` - Resource not found
- `429 Too Many Requests` - Rate limit exceeded
- `500 Internal Server Error` - Server error

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement changes with tests
4. Submit pull request

## License

This project is part of the Grid07 Intern Assignment program.
