# Task Management API

## 1. Project Overview

The Task Management API is a RESTful backend application developed using Java 21 and Spring Boot 4.2.0. It provides comprehensive user and task management functionality with persistent MySQL storage.

The application supports:
- User management with BCrypt password hashing
- Task management with priority and status tracking
- Advanced filtering using the Specification Pattern
- State-based task workflow using the State Pattern
- Full request validation and centralized exception handling
- 100% test coverage with JaCoCo verification

Data is persisted to a MySQL database using Spring Data JPA with Hibernate ORM.

## 2. Technologies Used

- **Java 21**
- **Spring Boot 4.2.0**
- **Spring Web MVC** - REST API implementation
- **Spring Data JPA** - Database persistence layer
- **Hibernate** - ORM implementation
- **MySQL 8.x** - Production database
- **H2 Database** - In-memory database for testing
- **Spring Validation** - Request validation
- **Spring Security Crypto** - BCrypt password hashing
- **JaCoCo** - Code coverage verification
- **JUnit 5** - Unit and integration testing
- **Mockito** - Mocking framework
- **Maven** - Build and dependency management

## 3. Architecture and Design Patterns

### Database Architecture
The application uses **MySQL** for persistent data storage with Spring Data JPA managing the ORM layer. Entity relationships are defined using JPA annotations with Hibernate as the persistence provider.

**Database Schema:**
- **users** table - Stores user profiles with BCrypt-hashed passwords
- **tasks** table - Stores tasks with foreign key relationship to users

**Entity Relationships:**
- One User → Many Tasks (@ManyToOne bidirectional relationship)
- Lazy loading for performance optimization
- Cascade operations for data integrity

### Design Patterns

#### 1. Specification Pattern
Implements dynamic, composable query construction using JPA Specifications for database-level filtering.

**Location:** `com.example.task_management_api.specification.TaskSpecifications`

**Benefits:**
- Database-level filtering (WHERE clauses in SQL)
- Composable with `.and()` and `.or()` operators
- Type-safe query construction
- Leverages MySQL indexes for performance

**Example:**
```java
Specification<Task> spec = TaskSpecifications.hasUserId(userId)
    .and(TaskSpecifications.hasStatus(TaskStatus.PENDING))
    .and(TaskSpecifications.hasPriority(TaskPriority.HIGH));
List<Task> tasks = taskRepository.findAll(spec);
```

#### 2. State Pattern
Implements task lifecycle management with state-specific behavior encapsulation.

**Location:** `com.example.task_management_api.state`

**States:**
- `PendingState` - Initial task state
- `InProgressState` - Active work state
- `CompletedState` - Finished state

**Benefits:**
- Encapsulates state-specific behavior
- Type-safe state transitions
- Automatic state synchronization with task status
- Extensible for future workflow states

#### 3. Repository Pattern
Separates data access logic using Spring Data JPA repositories with custom query methods.

**Repositories:**
- `UserRepository` / `UserJpaRepository` - User data access
- `TaskRepository` / `TaskJpaRepository` - Task data access with Specification support

#### 4. DTO Pattern
Separates internal domain models from API contracts using Data Transfer Objects.

**DTOs:**
- Request DTOs with validation annotations
- Response DTOs exposing only safe data
- Prevents exposure of sensitive fields (password hashes)

### Testing Architecture

**Test Database:** H2 in-memory database (configured in `application-test.properties`)

**Test Coverage:**
- 168 unit and integration tests
- 100% line coverage (verified by JaCoCo)
- 100% branch coverage (verified by JaCoCo)
- Coverage verification enforced at Maven `verify` phase

**Test Categories:**
- Controller tests (MockMvc integration)
- Service tests (business logic with mocks)
- Repository tests (JPA integration with H2)
- DTO validation tests
- Mapper tests
- Exception handler tests
- State pattern tests
- Specification pattern tests

## 4. Features

### User Management
- Create, retrieve, update, and delete users.
- Retrieve a user by ID.
- Update user profile details.
- Change passwords after verifying the current password.
- Prevent duplicate email addresses.

### Task Management
- Create, retrieve, update, and delete tasks.
- Assign tasks only to existing users.
- Retrieve tasks by user ID.
- Retrieve individual tasks using user ID and task ID.
- Filter tasks by status across all users.
- Maintain independent task ID sequences for each user.
- Prevent changing task ownership through the update endpoint.
- Prevent deletion of users who still have assigned tasks.

### Validation and Security
- Validate incoming request data.
- Handle exceptions centrally.
- Hash passwords using BCrypt.
- Return safe user responses without exposing password hashes.

## 4. API Endpoints

**Base URL:** `http://localhost:8080`

### User Management APIs

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|-------------|
| POST | `/api/users` | Create a new user | 201 Created |
| GET | `/api/users` | Get all users | 200 OK |
| GET | `/api/users/{id}` | Get user by ID | 200 OK |
| PUT | `/api/users/{id}` | Update user profile | 200 OK |
| PATCH | `/api/users/{id}/change-password` | Change password | 200 OK |
| DELETE | `/api/users/{id}` | Delete user | 200 OK |

### Task Management APIs

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|-------------|
| POST | `/api/tasks` | Create a new task | 201 Created |
| GET | `/api/tasks` | Get all tasks (grouped by user) | 200 OK |
| GET | `/api/users/{userId}/tasks/{taskId}` | Get specific task | 200 OK |
| PUT | `/api/users/{userId}/tasks/{taskId}` | Update task | 200 OK |
| DELETE | `/api/users/{userId}/tasks/{taskId}` | Delete task | 204 No Content |

### Task Filtering APIs

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|-------------|
| GET | `/api/tasks/status/{status}` | Filter tasks by status | 200 OK |
| GET | `/api/tasks/priority/{priority}` | Filter tasks by priority | 200 OK |
| GET | `/api/tasks/user/{userId}` | Get tasks for user | 200 OK |
| GET | `/api/tasks/user/{userId}/status/{status}` | Filter by user and status | 200 OK |
| GET | `/api/tasks/user/{userId}/priority/{priority}` | Filter by user and priority | 200 OK |
| GET | `/api/tasks/status/{status}/priority/{priority}` | Filter by status and priority | 200 OK |
| GET | `/api/tasks/user/{userId}/status/{status}/priority/{priority}` | Filter by all three | 200 OK |

## 5. Data Models

### Task Status Enum
- `PENDING` - Task not yet started
- `IN_PROGRESS` - Task currently being worked on
- `COMPLETED` - Task finished

### Task Priority Enum
- `LOW` - Low priority task
- `MEDIUM` - Medium priority task  
- `HIGH` - High priority task

## 6. Request/Response Examples

### Create User

**POST** `/api/users`

**Request:**
```json
{
  "name": "Harsha",
  "email": "harsha@example.com",
  "password": "Harsha@123"
}
```

**Response:** 201 Created
```json
{
  "id": 1,
  "name": "Harsha",
  "email": "harsha@example.com"
}
```

**Note:** Password is hashed with BCrypt and never returned in responses.

### Create Task

**POST** `/api/tasks`

**Request:**
```json
{
  "title": "Complete Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "priority": "HIGH",
  "userId": 1,
  "dueDate": "2024-12-31"
}
```

**Response:** 201 Created
```json
{
  "id": 1,
  "title": "Complete Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "priority": "HIGH",
  "userId": 1,
  "dueDate": "2024-12-31"
}
```

### Get All Tasks (Grouped by User)

**GET** `/api/tasks`

**Response:** 200 OK
```json
{
  "1": {
    "1": {
      "id": 1,
      "title": "Complete Project",
      "description": "Finish Task Management API",
      "status": "PENDING",
      "priority": "HIGH",
      "userId": 1,
      "dueDate": "2024-12-31"
    }
  }
}
```

### Filter Tasks by Status

**GET** `/api/tasks/status/PENDING`

**Response:** 200 OK
```json
[
  {
    "id": 1,
    "title": "Complete Project",
    "description": "Finish Task Management API",
    "status": "PENDING",
    "priority": "HIGH",
    "userId": 1,
    "dueDate": "2024-12-31"
  }
]
```

### Change Password

**PUT** `/api/users/1/change-password`

**Request:**
```json
{
  "currentPassword": "Harsha@123",
  "newPassword": "NewPassword@456"
}
```

**Response:** 200 OK
```json
{
  "message": "Password updated successfully"
}
```

## 7. Validation Rules

The API enforces comprehensive input validation using Jakarta Bean Validation:

### User Validation
- **name**: Required, non-blank, max 100 characters
- **email**: Required, valid email format, unique, max 150 characters
- **password**: Required, min 8 characters, must contain:
  - At least one uppercase letter
  - At least one lowercase letter
  - At least one digit
  - At least one special character

### Task Validation
- **title**: Required, non-blank, max 150 characters
- **description**: Optional, max 500 characters
- **status**: Required, must be PENDING, IN_PROGRESS, or COMPLETED
- **priority**: Required, must be LOW, MEDIUM, or HIGH
- **userId**: Required, must be positive integer, user must exist
- **dueDate**: Required, valid date format

## 8. Error Handling

The application uses centralized exception handling via `GlobalExceptionHandler`:

| HTTP Status | Error Scenario |
|-------------|----------------|
| **400 Bad Request** | Validation errors, invalid input, ownership change attempt |
| **404 Not Found** | User or task not found |
| **409 Conflict** | Duplicate email, deleting user with tasks |
| **500 Internal Server Error** | Unexpected errors |

**Error Response Format:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/users"
}
```

## 9. Security

### Password Security
- **BCrypt hashing** with automatically generated salt
- Passwords never stored in plaintext
- Password verification using `BCryptPasswordEncoder.matches()`
- Passwords never exposed in API responses
- Current password verification required for password changes

### Data Security
- DTOs separate domain models from API contracts
- Response DTOs exclude sensitive fields
- User password hashes never returned
- Input validation prevents injection attacks
- JPA parameterized queries prevent SQL injection

## 10. Database Configuration

### Production Database (MySQL)

The application uses MySQL 8.x for persistent storage. Configuration is managed via `.env` file:

```properties
# .env (not tracked in Git)
SPRING_APPLICATION_NAME=task-management-api
SERVER_PORT=8080

DB_URL=jdbc:mysql://localhost:3306/task_management
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

**JPA Configuration:**
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

**Database Schema** is automatically created/updated by Hibernate based on JPA entity annotations.

### Test Database (H2)

Tests use an in-memory H2 database configured in `application-test.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:task_management_test
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
```

**Benefits:**
- Fast test execution
- Isolated test environment
- No external database required for CI/CD
- Schema created fresh for each test run

## 11. Testing and Coverage

### Test Suite Statistics
- **Total Tests:** 168
- **Line Coverage:** 100%
- **Branch Coverage:** 100%
- **Coverage Tool:** JaCoCo 0.8.13
- **Coverage Enforcement:** Automatic verification at Maven `verify` phase

### Test Categories

| Category | Test Count | Framework |
|----------|-----------|-----------|
| Controller Tests | 26 | MockMvc + Spring Boot Test |
| Service Tests | 28 | JUnit 5 + Mockito |
| Repository Tests | 28 | Spring Data JPA + H2 |
| DTO Tests | 15 | JUnit 5 |
| Mapper Tests | 5 | JUnit 5 |
| Exception Tests | 6 | JUnit 5 |
| Model Tests | 20 | JUnit 5 |
| State Pattern Tests | 31 | JUnit 5 |
| Specification Tests | 16 | Spring Data JPA + H2 |
| Integration Tests | 5 | Spring Boot Test |

### Running Tests

```bash
# Run all tests
./mvnw test

# Run with coverage report
./mvnw verify

# View coverage report
open target/site/jacoco/index.html
```

### Coverage Thresholds

JaCoCo enforces 100% coverage thresholds:

```xml
<limit>
    <counter>LINE</counter>
    <value>COVEREDRATIO</value>
    <minimum>1.00</minimum>
</limit>
<limit>
    <counter>BRANCH</counter>
    <value>COVEREDRATIO</value>
    <minimum>1.00</minimum>
</limit>
```

Build fails if coverage drops below 100%.

## 12. How to Run the Application

### Prerequisites
- Java 21 or higher
- MySQL 8.x server running
- Maven 3.6+ (or use included Maven wrapper)
- Git

### Setup Steps

1. **Clone the Repository**
   ```bash
   git clone https://github.com/Harsha-Havela/task-management-api-springboot.git
   cd task-management-api-springboot
   ```

2. **Create MySQL Database**
   ```sql
   CREATE DATABASE task_management;
   ```

3. **Configure Environment Variables**
   
   Create a `.env` file in the project root:
   ```properties
   SPRING_APPLICATION_NAME=task-management-api
   SERVER_PORT=8080
   
   DB_URL=jdbc:mysql://localhost:3306/task_management
   DB_USERNAME=your_mysql_username
   DB_PASSWORD=your_mysql_password
   ```

4. **Build the Project**
   ```bash
   ./mvnw clean install
   ```

5. **Run Tests (Optional)**
   ```bash
   ./mvnw test
   ```

6. **Start the Application**
   ```bash
   ./mvnw spring-boot:run
   ```

   Or run the JAR:
   ```bash
   java -jar target/task-management-api-0.0.1-SNAPSHOT.jar
   ```

7. **Verify Application is Running**
   
   The application starts at: `http://localhost:8080`

### Testing the API

Use Postman, cURL, or any REST client to test the endpoints.

**Example cURL:**
```bash
# Create a user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@example.com","password":"Test@123"}'

# Get all users
curl http://localhost:8080/api/users
```

## 13. Project Structure

```
task-management-api/
├── src/
│   ├── main/
│   │   ├── java/com/example/task_management_api/
│   │   │   ├── config/           # Configuration classes
│   │   │   │   └── PasswordConfig.java
│   │   │   ├── controller/       # REST Controllers
│   │   │   │   ├── TaskController.java
│   │   │   │   └── UserController.java
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   │   ├── ChangePasswordRequestDTO.java
│   │   │   │   ├── TaskRequestDTO.java
│   │   │   │   ├── TaskResponseDTO.java
│   │   │   │   ├── UserRequestDTO.java
│   │   │   │   ├── UserResponseDTO.java
│   │   │   │   └── UserUpdateRequestDTO.java
│   │   │   ├── exception/        # Exception handling
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── mapper/           # DTO ↔ Entity mappers
│   │   │   │   ├── TaskMapper.java
│   │   │   │   └── UserMapper.java
│   │   │   ├── model/            # JPA Entities
│   │   │   │   ├── Task.java
│   │   │   │   ├── TaskPriority.java
│   │   │   │   ├── TaskStatus.java
│   │   │   │   └── User.java
│   │   │   ├── repository/       # Data access layer
│   │   │   │   ├── TaskJpaRepository.java
│   │   │   │   ├── TaskRepository.java
│   │   │   │   ├── UserJpaRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── service/          # Business logic
│   │   │   │   ├── TaskExistenceChecker.java
│   │   │   │   ├── TaskService.java
│   │   │   │   └── UserService.java
│   │   │   ├── specification/    # JPA Specifications
│   │   │   │   └── TaskSpecifications.java
│   │   │   ├── state/            # State Pattern
│   │   │   │   ├── CompletedState.java
│   │   │   │   ├── InProgressState.java
│   │   │   │   ├── PendingState.java
│   │   │   │   ├── TaskState.java
│   │   │   │   └── TaskStateFactory.java
│   │   │   └── TaskManagementApiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/example/task_management_api/  # 27 test files
│       └── resources/
│           └── application-test.properties
├── docs/
│   ├── API_Scenarios.md
│   └── Task_Management_API.postman_collection.json
├── .env                          # Local config (not in Git)
├── .gitignore
├── pom.xml
└── README.md
```

## 14. API Documentation

Complete API documentation with request/response examples is available in:
- **Postman Collection:** `docs/Task_Management_API.postman_collection.json`
- **Test Scenarios:** `docs/API_Scenarios.md`

Import the Postman collection to test all endpoints with pre-configured requests.

## 15. CI/CD Readiness

The project is prepared for Continuous Integration and Deployment:

- ✅ **100% test coverage** with JaCoCo verification
- ✅ **H2 in-memory database** for fast CI test execution
- ✅ **Maven wrapper** included for consistent builds
- ✅ **Environment variables** for configuration management
- ✅ **Docker-ready** architecture with external database
- ✅ **No test dependencies** on external services
- ✅ **Build verification** enforces coverage thresholds

**Next Steps:**
- GitHub Actions workflows for CI/CD
- SonarQube integration for code quality
- Docker containerization
- AWS deployment configuration

## 16. Future Enhancements

- [ ] JWT-based authentication and authorization
- [ ] Role-based access control (RBAC)
- [ ] Task assignment and collaboration features
- [ ] Email notifications for task deadlines
- [ ] Task comments and activity history
- [ ] File attachments for tasks
- [ ] Advanced search and filtering
- [ ] RESTful HATEOAS implementation
- [ ] OpenAPI/Swagger documentation
- [ ] GraphQL API endpoint
- [ ] Webhook integrations
- [ ] Rate limiting
- [ ] API versioning
- [ ] Pagination for large datasets
- [ ] Task templates and recurring tasks

---

**Repository:** [https://github.com/Harsha-Havela/task-management-api-springboot](https://github.com/Harsha-Havela/task-management-api-springboot)

**Author:** Harsha Havela

**Framework:** Spring Boot 4.2.0

**Language:** Java 21

**Database:** MySQL 8.x with Spring Data JPA

**License:** MIT