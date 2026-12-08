# Task Management API

## 1. Project Overview

The Task Management API is a RESTful backend application developed using Java and Spring Boot. It allows users to manage their profiles and tasks through CRUD operations.

The application supports user management, task management, task filtering, password management, request validation, and centralized exception handling.

Data is stored temporarily using in-memory nested HashMap repositories. Each user has an independent task ID sequence, allowing different users to have tasks with the same task ID.

## 2. Technologies Used

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Validation
- Spring Security Crypto (BCrypt)
- Maven
- Postman
- IntelliJ IDEA

## 3. Project Structure

```text
task-management-api
│
├── src
│   └── main
│       ├── java/com/example/task_management_api
│       │   ├── controller
│       │   ├── dto
│       │   ├── exception
│       │   ├── mapper
│       │   ├── model
│       │   ├── repository
│       │   ├── service
│       │   └── TaskManagementApiApplication.java
│       │
│       └── resources
│           └── application.properties
│
├── docs
│   └── API_Scenarios.md
│
├── .gitignore
├── README.md
└── pom.xml
```

**Note:** Automated test files and the actual `.env` file are maintained locally and are not included in the Git repository.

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

## 5. API Endpoints

**Base URL:** `http://localhost:8080`

The following APIs are implemented in the application.

### User APIs

```text
+--------+--------------------------------------+--------------------------------+
| METHOD | ENDPOINT                             | DESCRIPTION                    |
+--------+--------------------------------------+--------------------------------+
| POST   | /api/users                           | Create a user                  |
| GET    | /api/users                           | Retrieve all users             |
| GET    | /api/users/{id}                      | Retrieve a user by ID          |
| PUT    | /api/users/{id}                      | Update user profile details    |
| PUT    | /api/users/{id}/change-password      | Change user password           |
| DELETE | /api/users/{id}                      | Delete a user                  |
+--------+--------------------------------------+--------------------------------+
```

### Task APIs

```text
+--------+----------------------------------------------+--------------------------------+
| METHOD | ENDPOINT                                     | DESCRIPTION                    |
+--------+----------------------------------------------+--------------------------------+
| POST   | /api/tasks                                   | Create a task                  |
| GET    | /api/tasks                                   | Retrieve all tasks grouped     |
|        |                                              | by user ID                     |
| GET    | /api/users/{userId}/tasks/{taskId}           | Retrieve a specific task       |
| PUT    | /api/users/{userId}/tasks/{taskId}           | Update a task                  |
| DELETE | /api/users/{userId}/tasks/{taskId}           | Delete a task                  |
| GET    | /api/tasks/status/{status}                   | Retrieve tasks by status       |
| GET    | /api/tasks/user/{userId}                     | Retrieve tasks by user ID      |
+--------+----------------------------------------------+--------------------------------+
```

**Total APIs: 13**

- User APIs: 6
- Task APIs: 7

## 6. Task Status Values

The API supports the following task statuses:

- `PENDING`
- `IN_PROGRESS`
- `COMPLETED`

Only these predefined status values are accepted.

## 7. Sample Requests and Responses

### Create User

**Method:** `POST`

**Endpoint:** `/api/users`

**Request Body:**

```json
{
  "name": "Harsha",
  "email": "harsha@example.com",
  "password": "Harsha@123"
}
```

**Expected response:** `201 Created`

```json
{
  "id": 1,
  "name": "Harsha",
  "email": "harsha@example.com"
}
```

The response contains only safe user details. The password is never returned.

### Create Task

**Method:** `POST`

**Endpoint:** `/api/tasks`

**Request Body:**

```json
{
  "title": "Complete Mini Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "userId": 1
}
```

**Expected response:** `200 OK`

```json
{
  "id": 1,
  "title": "Complete Mini Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "userId": 1
}
```

### Retrieve All Tasks

**Method:** `GET`

**Endpoint:** `/api/tasks`

Tasks are returned in a nested structure grouped by user ID and task ID.

**Example response:**

```json
{
  "1": {
    "1": {
      "id": 1,
      "title": "Complete Mini Project",
      "description": "Finish Task Management API",
      "status": "PENDING",
      "userId": 1
    },
    "2": {
      "id": 2,
      "title": "Prepare Documentation",
      "description": "Write project documentation",
      "status": "IN_PROGRESS",
      "userId": 1
    }
  },
  "2": {
    "1": {
      "id": 1,
      "title": "Review Java Concepts",
      "description": "Prepare Java interview topics",
      "status": "COMPLETED",
      "userId": 2
    }
  }
}
```

The outer keys represent user IDs, and the inner keys represent task IDs.

### Change Password

**Method:** `PUT`

**Endpoint:** `/api/users/1/change-password`

**Request Body:**

```json
{
  "currentPassword": "Harsha@123",
  "newPassword": "NewHarsha@456"
}
```

**Expected response:** `200 OK`

```json
{
  "message": "Password updated successfully"
}
```

The current password is verified before the new password is hashed and stored.

## 8. Validation and Exception Handling

The application uses Jakarta Bean Validation to reject invalid incoming requests.

Examples include:

- Required user name and email.
- Valid email format.
- Password strength requirements.
- Required task title and status.
- Maximum title and description lengths.
- Valid task status values.
- Positive user IDs.

The application also uses a centralized `GlobalExceptionHandler` to handle exceptions and return appropriate HTTP responses.

| HTTP Status | Description |
|---|---|
| `200 OK` | Request successful |
| `201 Created` | User successfully created |
| `400 Bad Request` | Invalid request, validation failure, or invalid operation |
| `404 Not Found` | User or task not found |
| `409 Conflict` | Duplicate email or conflicting operation |
| `500 Internal Server Error` | Unexpected server error |

## 9. Password Security

User passwords are hashed using BCrypt before being stored.

The application uses password verification to compare the supplied current password against the stored BCrypt hash.

Response DTOs ensure that password hashes are not exposed through user API responses.

The password update operation is handled separately from profile updates.

## 10. Data Storage

This project uses in-memory storage through Java nested HashMap repositories.

### User Storage

User records are maintained using an in-memory HashMap with automatically generated user IDs.

### Task Storage

Tasks are stored using the structure:

```java
Map<Long, Map<Long, Task>>
```

The structure is organized as follows:

- Outer key: `userId`
- Inner key: `taskId`
- Value: `Task` object

**Example:**

```text
userTasks
    |
    |-- User ID 1
    |      |-- Task ID 1
    |      |-- Task ID 2
    |
    |-- User ID 2
           |-- Task ID 1
           |-- Task ID 2
```

### Task ID Generation

- Each user has an independent task ID sequence.
- Task IDs start from 1 for each user.
- Different users can have tasks with the same task ID.
- The next task ID is maintained independently for each user.
- Deleting a task does not reset or reuse its ID.

### User–Task Relationship

The relationship between users and tasks is maintained using `userId` in the Task model.

The service layer checks whether a user exists before creating or accessing tasks through user-specific operations.

**Storage limitation:** No external database is configured. All data is temporary and is cleared when the application restarts.

## 11. Configuration

The application uses `application.properties` and a root-level `.env` file for configuration.

### application.properties

```properties
spring.config.import=optional:file:.env[.properties]

spring.application.name=${SPRING_APPLICATION_NAME}
server.port=${SERVER_PORT}
```

### .env

Create a `.env` file in the project root with the following configuration:

```properties
SPRING_APPLICATION_NAME=task-management-api
SERVER_PORT=8080
```

The `.env` file is excluded from Git using `.gitignore`. You need to create this file locally after cloning the repository.

**Important:** Do not commit or share actual environment files containing sensitive configuration.

## 12. How to Run the Application

1. Clone or download the project.
2. Open the project in IntelliJ IDEA.
3. Ensure Java 21 is configured.
4. Load the Maven dependencies.
5. Create the root `.env` file with the required configuration.
6. Run `TaskManagementApiApplication.java`.
7. The application starts at:

```text
http://localhost:8080
```

Use Postman to test the API endpoints.

## 13. Testing

The application can be verified using automated tests during local development and manually through Postman.

### Automated Testing

Local development testing uses:

- JUnit for test execution.
- Mockito for mocking dependencies.
- Controller and service layer testing.

**Note:** Automated test source files are maintained locally and are not included in the Git repository.

### Postman Testing

Postman scenarios cover:

- User creation, retrieval, update, and deletion.
- Task creation, retrieval, update, and deletion.
- Task filtering by status.
- Task filtering by user ID.
- Password change and password verification.
- Request validation.
- Exception handling.
- Nested HashMap task ID behavior.
- Password response security.

The Postman test checklist contains 52 planned scenarios. Refer to `docs/API_Scenarios.md` for the documented API scenarios.

## 14. Future Improvements

- Integrate a relational database such as PostgreSQL or MySQL.
- Implement authentication and authorization.
- Add pagination and sorting.
- Add comprehensive integration testing.
- Improve API documentation using OpenAPI/Swagger.
- Introduce persistent storage and database-level relationships.

---

**Project:** Task Management API

**Framework:** Spring Boot

**Language:** Java 21

**Storage:** In-memory nested HashMap