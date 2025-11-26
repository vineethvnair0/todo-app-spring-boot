# Task Manager - Java Full-Stack Application

A production-ready Task Management System built with Spring Boot, PostgreSQL, MongoDB, and Redis.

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
- **Lombok** - Reduce boilerplate code
- **Maven** - Build tool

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
│   └── ActivityLogController.java
├── service/
│   ├── UserService.java
│   ├── TaskService.java
│   └── ActivityLogService.java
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
├── config/
│   ├── RedisConfig.java             (Cache configuration)
│   └── AsyncConfig.java             (Async processing)
└── ToDoApplication.java             (Main class)
```

## 📊 Database Schema

### PostgreSQL Entities

#### User
```java
- id: Long (auto-generated)
- userName: String (unique, 3-50 chars)
- email: String (unique, valid email)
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

## 🔌 API Endpoints

### User Management
```
GET    /api/users              - Get all users (paginated)
GET    /api/users/{id}         - Get user by ID (cached)
POST   /api/users              - Create new user
PUT    /api/users/{id}         - Update user
DELETE /api/users/{id}         - Delete user
GET    /api/users/username/{username} - Get user by username
GET    /api/users/email/{email}       - Get user by email
```

### Task Management
```
GET    /api/tasks              - Get all tasks
GET    /api/tasks/{id}         - Get task by ID (cached)
GET    /api/users/{userId}/tasks - Get tasks for user
POST   /api/tasks              - Create new task
PUT    /api/tasks/{id}         - Update task
DELETE /api/tasks/{id}         - Delete task
GET    /api/tasks/search?term={searchTerm} - Search tasks
```

### Activity Logs
```
GET    /api/activity-logs           - Get all activity logs
GET    /api/activity-logs/user/{userId} - Get user's activities
GET    /api/activity-logs/entity/{entityType}/{entityId} - Get entity activities
```

## ⚙️ Configuration

### application.properties

```properties
# Server Configuration
server.port=8080

# PostgreSQL Configuration (Docker container)
spring.datasource.url=jdbc:postgresql://localhost:5432/taskmanager
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# MongoDB Configuration (Docker container)
spring.data.mongodb.uri=mongodb://localhost:27017/taskmanager
spring.data.mongodb.auto-index-creation=true

# Redis Configuration (Docker container)
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=60000

# Redis Cache Configuration
spring.cache.type=redis
spring.cache.redis.time-to-live=3600000
spring.cache.redis.cache-null-values=false

# Async Configuration
spring.task.execution.pool.core-size=2
spring.task.execution.pool.max-size=5
spring.task.execution.pool.queue-capacity=100
```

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

### Create User
```bash
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "userName": "johndoe",
  "email": "john@example.com"
}
```

### Create Task
```bash
POST http://localhost:8080/api/tasks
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

### Get User (Test Caching)
```bash
# First call - Database query (slow)
GET http://localhost:8080/api/users/1

# Second call - From cache (fast)
GET http://localhost:8080/api/users/1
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

### Next Steps
- [ ] Assignment 3: Authentication & API Documentation
- [ ] Assignment 4: Dockerize entire application
- [ ] Assignment 5: Performance testing with JMeter
- [ ] Assignment 6: Final e-commerce project

## 🛠️ Development Commands

```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Skip tests
mvn clean install -DskipTests

# Run tests only
mvn test

# Package as JAR
mvn clean package
```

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
