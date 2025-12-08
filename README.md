# Task Manager - Java Full-Stack Application

A production-ready Task Management System built with Spring Boot, PostgreSQL, MongoDB, Redis, and Spring Security with JWT authentication.

## 🎯 Project Overview

This application demonstrates modern Java backend development with multiple database technologies and caching strategies. It's built as part of a comprehensive Java Full-Stack learning path.

## 🏗️ Architecture

```
┌─────────────────┐
│  Spring Boot    │
│   Application   │
└────────┬────────┘
         │
    ┌────┴────┬─────────┬─────────┐
    │         │         │         │
┌───▼───┐ ┌──▼───┐ ┌───▼───┐ ┌──▼───┐
│ Post- │ │ Mongo│ │ Redis │ │Client│
│ greSQL│ │  DB  │ │ Cache │ │      │
└───────┘ └──────┘ └───────┘ └──────┘
```

## 🐳 Docker Setup

**All databases run in Docker containers** for consistent development environments:

### Prerequisites
- Docker Desktop installed and running
- Java 17 or higher
- Maven 3.6+

### Database Services

#### PostgreSQL (Primary Database)
```bash
docker run -d \
  --name postgres \
  -e POSTGRES_DB=taskmanager \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15-alpine
```

**Purpose**: Stores structured data (Users, Tasks)

#### MongoDB (Activity Logs)
```bash
docker run -d \
  --name mongodb \
  -e MONGO_INITDB_DATABASE=taskmanager \
  -p 27017:27017 \
  mongo:7
```

**Purpose**: Flexible document storage for activity logs and analytics

#### Redis (Cache Layer)
```bash
docker run -d \
  --name redis \
  -p 6379:6379 \
  redis:7-alpine
```

**Purpose**: High-performance caching and session storage

### Quick Start - All Services

```bash
# Start all database containers
docker run -d --name postgres -e POSTGRES_DB=taskmanager -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:15-alpine
docker run -d --name mongodb -e MONGO_INITDB_DATABASE=taskmanager -p 27017:27017 mongo:7
docker run -d --name redis -p 6379:6379 redis:7-alpine

# Verify all containers are running
docker ps

# Start Spring Boot application
mvn spring-boot:run
```

### Stop All Services

```bash
docker stop postgres mongodb redis
docker rm postgres mongodb redis
```

## 📦 Tech Stack

### Backend Framework
- **Java 17+** - Programming language
- **Spring Boot 3.x** - Application framework
- **Spring Data JPA** - Database access layer
- **Spring Data MongoDB** - MongoDB integration
- **Spring Data Redis** - Redis caching
- **Spring Cache** - Caching abstraction
- **Spring Security** - Authentication and authorization
- **Spring Boot Actuator** - Application monitoring
- **Lombok** - Reduce boilerplate code
- **Maven** - Build tool

### Security
- **JWT (JSON Web Tokens)** - Stateless authentication
- **BCrypt** - Password encryption
- **HS256 Algorithm** - Token signing

### Testing
- **JUnit 5** - Testing framework
- **Testcontainers** - Integration testing with Docker
- **AssertJ** - Fluent assertions
- **MockMvc** - API testing

### Databases (Docker Images)
- **PostgreSQL 15** - `postgres:15-alpine` - Relational database
- **MongoDB 7** - `mongo:7` - Document database
- **Redis 7** - `redis:7-alpine` - In-memory cache

### Additional Tools
- **Docker** - Containerization
- **Postman** - API testing

## 🗂️ Project Structure

```
src/main/java/com/example/todo/
├── controller/
│   ├── UserController.java
│   ├── TaskController.java
│   ├── ActivityLogController.java
│   └── AuthController.java          (Authentication endpoints)
├── service/
│   ├── UserService.java
│   ├── TaskService.java
│   ├── ActivityLogService.java
│   └── AuthService.java             (Registration & Login)
├── repository/
│   ├── UserRepository.java          (JPA - PostgreSQL)
│   ├── TaskRepository.java          (JPA - PostgreSQL)
│   └── ActivityLogRepository.java   (MongoDB)
├── model/
│   ├── User.java                    (PostgreSQL Entity)
│   ├── Task.java                    (PostgreSQL Entity)
│   ├── ActivityLog.java             (MongoDB Document)
│   ├── TaskStatus.java              (Enum)
│   ├── TaskPriority.java            (Enum)
│   ├── EntityType.java              (Enum)
│   └── ActionType.java              (Enum)
├── dto/
│   ├── RegisterRequest.java         (User registration)
│   ├── LoginRequest.java            (User login)
│   ├── AuthResponse.java            (JWT token response)
│   └── ErrorResponse.java           (Error responses)
├── security/
│   ├── JwtUtil.java                 (JWT generation & validation)
│   ├── JwtAuthenticationFilter.java (JWT filter)
│   └── CustomUserDetailsService.java (User loading)
├── exception/
│   ├── GlobalExceptionHandler.java  (Centralized error handling)
│   ├── ResourceNotFoundException.java
│   └── DuplicateResourceException.java
├── config/
│   ├── SecurityConfig.java          (Spring Security setup)
│   ├── RedisConfig.java             (Cache configuration)
│   └── AsyncConfig.java             (Async processing)
└── ToDoApplication.java             (Main class)

src/test/java/com/example/todo/
├── config/
│   └── TestContainersConfig.java    (Shared test containers)
└── repository/
    └── UserRepositoryTest.java      (Repository integration tests)
```

## 📊 Database Schema

### PostgreSQL Entities

#### User
```java
- id: Long (auto-generated)
- userName: String (unique, 3-50 chars)
- email: String (unique, valid email)
- password: String (BCrypt encrypted)
- createdAt: LocalDateTime
- tasks: List<Task> (One-to-Many)
```

#### Task
```java
- id: Long (auto-generated)
- title: String (not null, 3-300 chars)
- description: String (max 500 chars)
- taskStatus: TaskStatus (TODO, IN_PROGRESS, COMPLETED)
- taskPriority: TaskPriority (LOW, MEDIUM, HIGH)
- dueDate: LocalDateTime
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
- user: User (Many-to-One)
```

### MongoDB Documents

#### ActivityLog
```java
- id: String (MongoDB ObjectId)
- userId: Long
- entityType: EntityType (USER, TASK)
- entityId: Long
- action: ActionType (CREATE, UPDATE, DELETE)
- timestamp: LocalDateTime
- details: String
```

## 🚀 Features Implemented

### ✅ Assignment 1: Basic CRUD Operations
- [x] User management (CRUD)
- [x] Task management (CRUD)
- [x] One-to-Many relationship (User → Tasks)
- [x] Input validation (@Valid, Bean Validation)
- [x] Pagination and sorting
- [x] Search functionality
- [x] Proper HTTP status codes

### ✅ Assignment 2: MongoDB & Redis Integration
- [x] Activity logging to MongoDB
- [x] Async activity logging (@Async)
- [x] **Manual Redis caching** (User with RedisTemplate)
  - Direct cache control with RedisTemplate
  - Custom cache key pattern: `user:{id}`
  - TTL: 1 hour
- [x] **Automatic Redis caching** (Task with @Cacheable)
  - Declarative caching with annotations
  - Cache key pattern: `tasks::{id}`
  - TTL: 15 minutes (configurable per cache)
- [x] Custom CacheManager with different TTLs
- [x] Cache invalidation on updates/deletes

### 🔄 Assignment 3: Security & Testing (In Progress)

#### Completed ✅
- [x] **Spring Security Integration**
  - JWT-based authentication
  - Stateless session management
  - CORS configuration
  - Public endpoints configuration
- [x] **JWT Authentication**
  - Token generation and validation
  - 24-hour token expiration
  - HS256 signing algorithm
  - Custom JWT filter
- [x] **Authentication Endpoints**
  - User registration with password encryption
  - User login with JWT token response
  - BCrypt password hashing
- [x] **Global Exception Handling**
  - Centralized error responses
  - Custom exceptions (404, 409)
  - Validation error handling
  - Authentication error handling
- [x] **Spring Boot Actuator**
  - Health monitoring
  - Application info endpoint
  - Metrics exposure
- [x] **Testing Infrastructure**
  - Testcontainers for integration testing
  - PostgreSQL, MongoDB, Redis containers
  - AssertJ assertions
  - Repository tests

#### To Do 📝
- [ ] API documentation with Swagger/OpenAPI
- [ ] Request/response logging interceptor
- [ ] API rate limiting
- [ ] Complete integration test coverage (API tests, service tests)

## 🔌 API Endpoints

### Authentication (Public - No JWT Required)
```
POST   /api/auth/register      - Register new user
POST   /api/auth/login         - Login and get JWT token
```

### Spring Boot Actuator (Public - Monitoring)
```
GET    /actuator/health        - Application health status
GET    /actuator/info          - Application information
GET    /actuator/metrics       - Application metrics
GET    /actuator               - All available actuator endpoints
```

### User Management (Protected - JWT Required)
```
GET    /api/users              - Get all users (paginated)
GET    /api/users/{id}         - Get user by ID (cached)
POST   /api/users              - Create new user
PUT    /api/users/{id}         - Update user
DELETE /api/users/{id}         - Delete user
GET    /api/users/username/{username} - Get user by username
GET    /api/users/email/{email}       - Get user by email
```

### Task Management (Protected - JWT Required)
```
GET    /api/tasks              - Get all tasks
GET    /api/tasks/{id}         - Get task by ID (cached)
GET    /api/users/{userId}/tasks - Get tasks for user
POST   /api/tasks              - Create new task
PUT    /api/tasks/{id}         - Update task
DELETE /api/tasks/{id}         - Delete task
GET    /api/tasks/search?term={searchTerm} - Search tasks
```

### Activity Logs (Protected - JWT Required)
```
GET    /api/activity-logs           - Get all activity logs
GET    /api/activity-logs/user/{userId} - Get user's activities
GET    /api/activity-logs/entity/{entityType}/{entityId} - Get entity activities
```

## ⚙️ Configuration

### application.yml

```yaml
# Spring Boot Actuator
management:
  endpoints:
    web:
      exposure:
        include: "*"  # All endpoints (development only!)
      base-path: /actuator
  endpoint:
    health:
      show-details: always

# Application
spring:
  application:
    name: taskmanager

  # PostgreSQL (Docker container)
  datasource:
    url: jdbc:postgresql://localhost:5432/taskmanager
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver

  # JPA/Hibernate
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect

  # MongoDB (Docker container)
  data:
    mongodb:
      uri: mongodb://localhost:27017/taskmanager

    # Redis (Docker container)
    redis:
      host: localhost
      port: 6379
      timeout: 60000

  # Redis Cache
  cache:
    type: redis
    redis:
      time-to-live: 3600000
      cache-null-values: false

# Server
server:
  port: 8080

# Async Configuration
async:
  executor:
    core-pool-size: 2
    max-pool-size: 5
    queue-capacity: 100
    thread-name-prefix: async-log-

# JWT Configuration
jwt:
  secret: your-secret-key-at-least-256-bits-long-for-HS256-algorithm-change-in-production
  expiration: 86400000  # 24 hours in milliseconds
```

⚠️ **Security Note**: Change the JWT secret before deploying to production!

## 🎯 Caching Strategy

### Two Caching Approaches (Learning Purpose)

#### 1. Manual Caching - User Entity
**Implementation**: RedisTemplate with explicit cache operations
```java
@Service
public class UserService {
    private final RedisTemplate<String, User> userRedisTemplate;
    private static final Duration CACHE_TTL = Duration.ofHours(1);
    private static final String CACHE_KEY_PREFIX = "user:";

    public User getUserById(Long id) {
        // 1. Check cache
        String cacheKey = CACHE_KEY_PREFIX + id;
        User cached = userRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;

        // 2. Query database
        User user = userRepository.findById(id)...

        // 3. Store in cache
        userRedisTemplate.opsForValue().set(cacheKey, user, CACHE_TTL);
        return user;
    }
}
```
**Advantages**: Full control, custom logic, explicit cache management

#### 2. Automatic Caching - Task Entity
**Implementation**: Spring Cache annotations
```java
@Service
public class TaskService {
    @Cacheable(value = "tasks", key = "#id")
    public Task getTaskById(Long id) { ... }

    @CachePut(value = "tasks", key = "#result.id")
    public Task createTask(Task task) { ... }

    @CachePut(value = "tasks", key = "#id")
    public Task updateTask(Long id, Task task) { ... }

    @CacheEvict(value = "tasks", key = "#id")
    public void deleteTask(Long id) { ... }
}
```
**Advantages**: Less code, declarative, Spring-managed

### Cache TTL Configuration
```java
@Configuration
public class RedisConfig {
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        cacheConfigs.put("user", defaultConfig().entryTtl(Duration.ofHours(2)));
        cacheConfigs.put("tasks", defaultConfig().entryTtl(Duration.ofMinutes(15)));
        return RedisCacheManager.builder(factory)
            .cacheDefaults(defaultConfig().entryTtl(Duration.ofMinutes(30)))
            .withInitialCacheConfigurations(cacheConfigs)
            .build();
    }
}
```

**Cache TTLs**:
- User cache: 2 hours (infrequent changes)
- Task cache: 15 minutes (frequent updates)
- Default: 30 minutes (other caches)

## 📝 Testing with Postman

### Step 1: Register a New User
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "userName": "johndoe",
  "email": "john@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "userName": "johndoe",
  "email": "john@example.com"
}
```

### Step 2: Login (Get JWT Token)
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "userName": "johndoe",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "userName": "johndoe",
  "email": "john@example.com"
}
```

### Step 3: Use JWT Token for Protected Endpoints

**Important**: Copy the token from login response and add to Authorization header!

### Get User (Protected - Requires JWT)
```bash
GET http://localhost:8080/api/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Create Task (Protected - Requires JWT)
```bash
POST http://localhost:8080/api/tasks
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "title": "Complete assignment",
  "description": "Finish Redis integration",
  "taskStatus": "TODO",
  "taskPriority": "HIGH",
  "dueDate": "2024-12-31T23:59:59",
  "user": {
    "id": 1
  }
}
```

### Test Actuator Endpoints (Public - No JWT)
```bash
# Health check
GET http://localhost:8080/actuator/health

# Application info
GET http://localhost:8080/actuator/info

# All endpoints
GET http://localhost:8080/actuator
```

### Test Caching
```bash
# First call - Database query (slower)
GET http://localhost:8080/api/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

# Second call - From Redis cache (faster)
GET http://localhost:8080/api/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Error Scenarios

**No JWT Token (401 Unauthorized)**
```bash
GET http://localhost:8080/api/users/1
# Missing Authorization header → 401 Unauthorized
```

**Invalid JWT Token (401 Unauthorized)**
```bash
GET http://localhost:8080/api/users/1
Authorization: Bearer invalid-token-here
# Invalid token → 401 Unauthorized
```

**Duplicate Username (409 Conflict)**
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "userName": "johndoe",  # Already exists
  "email": "another@example.com",
  "password": "password123"
}
# Response: 409 Conflict - "Username already exists"
```

## 🐛 Troubleshooting

### Database Connection Issues

#### PostgreSQL
```bash
# Check if container is running
docker ps | grep postgres

# View logs
docker logs postgres

# Connect to PostgreSQL
docker exec -it postgres psql -U postgres -d taskmanager
```

#### MongoDB
```bash
# Check if container is running
docker ps | grep mongodb

# View logs
docker logs mongodb

# Connect to MongoDB
docker exec -it mongodb mongosh taskmanager
```

#### Redis
```bash
# Check if container is running
docker ps | grep redis

# View logs
docker logs redis

# Connect to Redis CLI
docker exec -it redis redis-cli

# Check cached keys
docker exec -it redis redis-cli
127.0.0.1:6379> KEYS *
127.0.0.1:6379> TTL tasks::1
127.0.0.1:6379> GET user:1
```

### Common Errors

**Error**: `Connection refused` to PostgreSQL
```bash
# Solution: Start PostgreSQL container
docker start postgres
```

**Error**: `Java version mismatch`
```bash
# Solution: Use Java 17
java -version
export JAVA_HOME=/path/to/java17
```

**Error**: Lombok not working in IDE
```bash
# Solution: Enable annotation processing
# IntelliJ: Settings → Build → Compiler → Annotation Processors → Enable
# Rebuild project
mvn clean install
```

## 🔍 Monitoring Cache Performance

### Redis CLI Commands
```bash
# View all keys
KEYS *

# Check TTL
TTL tasks::1
TTL user:10

# Get cached value
GET user:1

# Clear all cache
FLUSHDB

# Get cache statistics
INFO stats
```

### Application Logs
Watch for cache hit/miss logs:
```
Cache HIT for user: 10
Cache MISS for task: 1
```

## 📚 Learning Path

This project covers:

### Assignment 1 ✅
- Spring Boot setup
- PostgreSQL integration
- JPA relationships
- CRUD operations
- Validation

### Assignment 2 ✅
- MongoDB integration
- Redis caching (manual & automatic)
- Multi-database architecture
- Async processing
- Cache strategies & TTL configuration

### Assignment 3 🔄 (In Progress)
- ✅ Spring Security with JWT
- ✅ User authentication (register/login)
- ✅ Password encryption (BCrypt)
- ✅ Global exception handling
- ✅ Spring Boot Actuator
- ✅ Testcontainers setup
- ✅ Repository integration tests
- ⏳ API integration tests
- ⏳ Service unit tests
- ⏳ Swagger/OpenAPI documentation
- ⏳ Request/response logging
- ⏳ API rate limiting

### Next Steps
- [ ] Assignment 4: Dockerize entire application (Docker Compose)
- [ ] Assignment 5: Performance testing with JMeter
- [ ] Assignment 6: Final e-commerce project

## 🛠️ Development Commands

### Build & Run
```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Skip tests
mvn clean install -DskipTests

# Package as JAR
mvn clean package
```

### Testing Commands
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserRepositoryTest

# Run tests with coverage
mvn clean test

# Run tests in parallel
mvn test -T 4

# Run integration tests only
mvn verify -DskipUnitTests
```

**Note**: Tests use Testcontainers, which require Docker Desktop running!

## 📖 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Guide](https://spring.io/guides/gs/accessing-data-jpa/)
- [Spring Data MongoDB](https://spring.io/projects/spring-data-mongodb)
- [Spring Cache Abstraction](https://spring.io/guides/gs/caching/)
- [Redis Documentation](https://redis.io/docs/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [MongoDB Documentation](https://www.mongodb.com/docs/)

## 👨‍💻 Author

Built as part of Java Full-Stack Training Program

## 📄 License

This is a learning project - feel free to use and modify!

---

**🎓 Learning Notes:**
- Manual caching gives more control but requires more code
- Automatic caching (@Cacheable) is declarative and cleaner
- Always consider cache invalidation strategy
- Different data types benefit from different databases
- Docker makes database setup consistent and portable
