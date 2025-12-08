# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added - Testing Infrastructure

#### Test Dependencies
- Added Testcontainers for integration testing with real databases
  - testcontainers-bom (1.20.4) for version management
  - PostgreSQL Testcontainers module
  - MongoDB Testcontainers module
  - JUnit Jupiter integration for Testcontainers
  - Redis Testcontainers (1.6.4)
- Added AssertJ for fluent assertions
- Spring Boot Starter Test included

#### Test Configuration
- Created `TestContainersConfig` for shared container management
  - PostgreSQL container (postgres:15-alpine)
  - MongoDB container (mongo:7)
  - Redis container (redis:7-alpine)
  - `@DynamicPropertySource` for runtime property injection
  - Singleton containers shared across all tests (performance optimization)
  - Container lifecycle management with @AfterAll

#### Repository Tests
- Created `UserRepositoryTest` with `@DataJpaTest`
  - Tests save operation with real PostgreSQL database
  - Uses Testcontainers for database isolation
  - AssertJ assertions for fluent test validation

### Added - Assignment 3 (In Progress): Security & Authentication

#### Spring Security Integration
- Added Spring Security dependencies
- Created `SecurityConfig` with JWT-based authentication
- Configured public endpoints (/api/auth/**, /actuator/**)
- Stateless session management
- CORS configuration
- CSRF disabled for REST API

#### JWT Authentication
- Implemented `JwtUtil` for token generation and validation
  - Token expiration: 24 hours (configurable)
  - HS256 algorithm
  - Extract username from token
  - Token validation logic
- Created `JwtAuthenticationFilter`
  - Extends OncePerRequestFilter
  - Extracts JWT from Authorization header
  - Validates token and sets SecurityContext
- Implemented `CustomUserDetailsService`
  - Loads user from UserRepository
  - Integrates with Spring Security

#### Authentication Endpoints
- Created `AuthController` (/api/auth)
  - POST /api/auth/register - User registration
  - POST /api/auth/login - User login
- Created DTOs:
  - `RegisterRequest` (userName, email, password with validation)
  - `LoginRequest` (userName, password)
  - `AuthResponse` (token, userId, userName, email)

#### Authentication Service
- Implemented `AuthService`
  - register() - Creates new user with password encryption
  - login() - Authenticates user and generates JWT token
  - Password encoding with BCryptPasswordEncoder
  - Duplicate user validation

#### Global Exception Handling
- Created `GlobalExceptionHandler` with @RestControllerAdvice
- Implemented custom exceptions:
  - `ResourceNotFoundException` (404)
  - `DuplicateResourceException` (409)
- Created `ErrorResponse` DTO for consistent error responses
- Handles validation errors (400)
- Handles authentication errors (401)

#### Spring Boot Actuator
- Added spring-boot-starter-actuator dependency
- Configured actuator endpoints in application.yml
  - Base path: /actuator
  - Exposed all endpoints (development only)
  - Health details always shown
  - Shutdown endpoint disabled for safety
  - Info endpoint with env, java, OS details

### Changed
- Migrated from application.properties to application.yml
- Added JWT configuration properties (secret, expiration)
- Updated User model with password field
- Enhanced UserController and TaskController with security
- Updated UserService and TaskService for integration with security

#### HTTPS/SSL Configuration
- Enabled SSL/TLS encryption for secure communication
- Generated self-signed certificate for development (keystore.p12)
  - Key store type: PKCS12
  - Key alias: tomcat
  - Certificate algorithm: RSA 2048-bit
- Changed server port from 8080 to 8443 (HTTPS)
- Added keystore files to .gitignore for security
- Protected against credential theft over plain HTTP
- Prevents man-in-the-middle attacks in development

### To Do - Assignment 3 Remaining
- [ ] API documentation with Swagger/OpenAPI
- [ ] Request/response logging interceptor
- [ ] API rate limiting
- [ ] Complete integration test coverage

### Security Notes
⚠️ **Development Configuration** - Update before production:
- Change JWT secret key (current is placeholder)
- Replace self-signed certificate with CA-signed certificate
- Restrict actuator endpoints exposure
- Implement rate limiting
- Add proper CORS configuration
- Use environment variables for sensitive data

## [0.2.0] - 2024-11-25

### Added - Assignment 2: MongoDB & Redis Integration

#### MongoDB Integration
- Added Spring Data MongoDB dependency
- Created `ActivityLog` MongoDB document model
  - Fields: id, userId, entityType, entityId, action, timestamp, details
  - Support for USER and TASK entity types
  - Support for CREATE, UPDATE, DELETE actions
- Implemented `ActivityLogRepository` extending MongoRepository
- Implemented `ActivityLogService` with async logging capability
  - `@Async` annotation for non-blocking activity logging
  - Methods: logActivity, getUserActivityLogs, getEntityActivityLogs, getAllActivityLogs
- Created `ActivityLogController` with REST endpoints
  - GET `/api/activity-logs` - Get all activities (paginated, sorted by timestamp)
  - GET `/api/activity-logs/user/{userId}` - Get user's activity history
  - GET `/api/activity-logs/entity/{entityType}/{entityId}` - Get entity's activity history
- Integrated activity logging into UserService and TaskService
  - Logs all CREATE, UPDATE, DELETE operations
  - Captures user context and details

#### Redis Caching - Manual Approach (User Entity)
- Added Spring Data Redis and Spring Cache dependencies
- Created `RedisConfig` configuration class
  - Custom `RedisTemplate<String, User>` bean with Jackson serialization
  - Configured ObjectMapper with JavaTimeModule for LocalDateTime support
  - Field-level visibility configuration for Lombok compatibility
- Implemented manual caching in `UserService`
  - Cache key pattern: `user:{id}`
  - TTL: 1 hour (3600 seconds)
  - Cache operations in: getUserById, createUser, updateUser, deleteUser
  - Explicit cache hit/miss logging
- Cache eviction on user updates and deletes

#### Redis Caching - Automatic Approach (Task Entity)
- Added `@EnableCaching` to `ToDoApplication`
- Made `Task` and `User` entities implement `Serializable`
- Implemented declarative caching in `TaskService`
  - `@Cacheable(value = "tasks", key = "#id")` on getTaskById
  - `@CachePut(value = "tasks", key = "#result.id")` on createTask
  - `@CachePut(value = "tasks", key = "#id")` on updateTask
  - `@CacheEvict(value = "tasks", key = "#id")` on deleteTask
- Created custom `CacheManager` bean in RedisConfig
  - Different TTLs per cache type:
    - User cache: 2 hours
    - Task cache: 15 minutes
    - Default: 30 minutes
  - Centralized cache configuration management

#### Async Processing
- Created `AsyncConfig` configuration class
  - Thread pool configuration with customizable settings
  - Core pool size: 2 (configurable via properties)
  - Max pool size: 5 (configurable via properties)
  - Queue capacity: 100 (configurable via properties)
  - Thread naming: `async-log-{number}`
- Enabled async execution with `@EnableAsync`

#### Enum Types
- Added `EntityType` enum (USER, TASK)
- Added `ActionType` enum (CREATE, UPDATE, DELETE)

### Changed
- Updated `application.properties` with MongoDB and Redis configuration
  - MongoDB URI: mongodb://localhost:27017/taskmanager
  - Redis host: localhost, port: 6379
  - Cache type: redis
  - Default TTL: 3600000ms (1 hour)
- Enhanced `UserService` and `TaskService` to log activities
- Updated model entities to support serialization

### Technical Details
- Docker images used:
  - PostgreSQL: `postgres:15-alpine`
  - MongoDB: `mongo:7`
  - Redis: `redis:7-alpine`

## [0.1.0] - 2024-11-20

### Added - Assignment 1: Basic CRUD with Spring Boot + PostgreSQL

#### Project Initialization
- Created Spring Boot 3.4.1 application with Maven
- Java version: 17
- Project package: `com.example.todo`
- Project name: Task Manager API

#### Dependencies
- spring-boot-starter-web - REST API support
- spring-boot-starter-data-jpa - Database access
- spring-boot-starter-validation - Input validation
- postgresql - PostgreSQL JDBC driver
- lombok - Reduce boilerplate code

#### Database Setup
- PostgreSQL database: `taskmanager`
- Configured Hibernate DDL auto-update
- SQL logging enabled for development

#### Domain Models

##### User Entity
- Fields:
  - id: Long (auto-generated)
  - userName: String (unique, 3-50 characters)
  - email: String (unique, valid email format)
  - createdAt: LocalDateTime
- One-to-Many relationship with Task
- Validation annotations: @NotBlank, @Size, @Email
- Lombok annotations: @Data, @Entity, @NoArgsConstructor, @AllArgsConstructor

##### Task Entity
- Fields:
  - id: Long (auto-generated)
  - title: String (not null, 3-300 characters)
  - description: String (optional, max 500 characters)
  - taskStatus: TaskStatus enum (TODO, IN_PROGRESS, COMPLETED)
  - taskPriority: TaskPriority enum (LOW, MEDIUM, HIGH)
  - dueDate: LocalDateTime (optional)
  - createdAt: LocalDateTime (auto-set)
  - updatedAt: LocalDateTime (auto-updated)
- Many-to-One relationship with User
- JPA lifecycle callbacks: @PrePersist, @PreUpdate
- Validation annotations
- Lombok annotations

##### Enums
- TaskStatus: TODO, IN_PROGRESS, COMPLETED
- TaskPriority: LOW, MEDIUM, HIGH

#### Repositories
- `UserRepository` extends JpaRepository<User, Long>
  - Custom query methods:
    - findByUserName(String userName)
    - findByEmail(String email)
    - existsByUserName(String userName)
    - existsByEmail(String email)

- `TaskRepository` extends JpaRepository<Task, Long>
  - Custom query methods:
    - findByUser(User user, Pageable pageable)
    - findByTaskStatus(TaskStatus status)
    - findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String desc, Pageable pageable)

#### Service Layer

##### UserService
- CRUD operations: createUser, getAllUsers, getUserById, updateUser, deleteUser
- Business logic:
  - Duplicate username/email validation
  - Only check duplicates if value is changing (for updates)
- Helper methods: getUserByUsername, getUserByEmail
- Pagination support

##### TaskService
- CRUD operations: createTask, getAllTasks, getTaskById, updateTask, deleteTask
- Additional features:
  - getTasksByUser (paginated)
  - getTasksByStatus
  - searchTasks (by title/description)
- User validation before task creation

#### REST Controllers

##### UserController (`/api/users`)
- GET `/api/users` - Get all users (paginated, default size: 5)
- GET `/api/users/{id}` - Get user by ID
- GET `/api/users/username/{username}` - Get user by username
- GET `/api/users/email/{email}` - Get user by email
- POST `/api/users` - Create new user
- PUT `/api/users/{id}` - Update user
- DELETE `/api/users/{id}` - Delete user

##### TaskController (`/api/tasks`)
- GET `/api/tasks` - Get all tasks
- GET `/api/tasks/{id}` - Get task by ID
- GET `/api/users/{userId}/tasks` - Get tasks for specific user (paginated)
- GET `/api/tasks/search?term={searchTerm}` - Search tasks (paginated)
- POST `/api/tasks` - Create new task
- PUT `/api/tasks/{id}` - Update task
- DELETE `/api/tasks/{id}` - Delete task

#### Features Implemented
- ✅ Complete CRUD operations for Users and Tasks
- ✅ Input validation with Bean Validation (@Valid)
- ✅ Proper HTTP status codes (200, 201, 404, etc.)
- ✅ Pagination and sorting for list endpoints
- ✅ Search functionality
- ✅ One-to-Many/Many-to-One relationships
- ✅ Duplicate prevention (username, email)
- ✅ Clean separation of concerns (Controller → Service → Repository)
- ✅ RESTful API design
- ✅ Lombok integration for cleaner code

### Configuration
- Server port: 8080
- PostgreSQL connection:
  - URL: jdbc:postgresql://localhost:5432/taskmanager
  - Username: postgres
  - Password: postgres
- Hibernate:
  - DDL auto: update
  - Show SQL: true
  - Format SQL: true

### Project Structure
```
src/main/java/com/example/todo/
├── controller/
│   ├── UserController.java
│   └── TaskController.java
├── service/
│   ├── UserService.java
│   └── TaskService.java
├── repository/
│   ├── UserRepository.java
│   └── TaskRepository.java
├── model/
│   ├── User.java
│   ├── Task.java
│   ├── TaskStatus.java
│   └── TaskPriority.java
└── ToDoApplication.java
```

### Docker Setup
- PostgreSQL 15 container configuration
- Exposed port: 5432
- Database initialization on first run

## [0.0.1] - 2024-11-19

### Added
- Initial project setup
- Basic Spring Boot application structure
- Maven build configuration (pom.xml)
- Application properties configuration

---

## Version History Summary

- **v0.2.0** - MongoDB integration for activity logs + Redis caching (manual & automatic)
- **v0.1.0** - Complete CRUD API with PostgreSQL, JPA relationships, validation
- **v0.0.1** - Initial project setup

## Future Roadmap

### Assignment 3 (Planned)
- [ ] Spring Security integration
- [ ] JWT authentication
- [ ] Role-based authorization
- [ ] API documentation with Swagger/OpenAPI
- [ ] Global exception handling
- [ ] Request/response logging
- [ ] API rate limiting

### Assignment 4 (Planned)
- [ ] Complete Docker containerization
- [ ] Docker Compose multi-container setup
- [ ] Health checks for all services
- [ ] Environment-specific configurations

### Assignment 5 (Planned)
- [ ] JMeter performance testing
- [ ] Load testing scenarios
- [ ] Performance optimization
- [ ] Bottleneck identification

### Assignment 6 (Planned)
- [ ] E-commerce backend project
- [ ] Payment integration
- [ ] Advanced features

---

**Note**: All database services (PostgreSQL, MongoDB, Redis) run in Docker containers for consistent development environments.
