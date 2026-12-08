# Task Management API – Complete Postman Test Scenarios

## 1. Environment Setup

**Base URL:**

```text
http://localhost:8080
```

**Storage:** In-memory nested HashMap

**Task statuses:**
- PENDING
- IN_PROGRESS
- COMPLETED

**Important:** Restart the backend before starting this test sequence. This clears all in-memory users, tasks and ID counters.

### Important implementation details

- User IDs are generated automatically.
- Task IDs are generated independently for each user.
- Task IDs are not reset when a task is deleted.
- Each task belongs to a registered user.
- User responses expose only ID, name and email.
- Task responses use `TaskResponseDTO`, except GET All Tasks, which returns the nested HashMap directly.
- Passwords are stored as BCrypt hashes.
- Invalid requests are handled by validation and the global exception handler.

---

# A. USER API TESTING – 13 SCENARIOS

## A1. Create User 1 – Valid Request

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "Harsha",
  "email": "harsha@example.com",
  "password": "Harsha@123"
}
```

**Expected status:** 201 Created

**Expected response:**

```json
{
  "id": 1,
  "name": "Harsha",
  "email": "harsha@example.com"
}
```

**Expected:** User should be created successfully. Password must not appear in the response.

## A2. Create User 2 – Valid Request

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "Arun",
  "email": "arun@example.com",
  "password": "Arun@123"
}
```

**Expected status:** 201 Created

**Expected response:**

```json
{
  "id": 2,
  "name": "Arun",
  "email": "arun@example.com"
}
```

**Expected:** User 2 should be created successfully.

## A3. Create User – Invalid Email

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "Kumar",
  "email": "invalid-email",
  "password": "Kumar@123"
}
```

**Expected status:** 400 Bad Request

**Expected:** Email validation error. User must not be created.

## A4. Create User – Blank Name

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "",
  "email": "blank@example.com",
  "password": "Blank@123"
}
```

**Expected status:** 400 Bad Request

**Expected:** Name validation error.

## A5. Create User – Blank Password

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "Test User",
  "email": "test@example.com",
  "password": ""
}
```

**Expected status:** 400 Bad Request

**Expected:** Password validation error.

## A6. Create User – Duplicate Email

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "Duplicate User",
  "email": "harsha@example.com",
  "password": "Duplicate@123"
}
```

**Expected status:** 409 Conflict

**Expected:** Duplicate email error. No second user should be created.

## A7. Get All Users

**Method:** GET

**URL:** `/api/users`

**Expected status:** 200 OK

**Expected response:**

```json
[
  {
    "id": 1,
    "name": "Harsha",
    "email": "harsha@example.com"
  },
  {
    "id": 2,
    "name": "Arun",
    "email": "arun@example.com"
  }
]
```

## A8. Get User By Existing ID

**Method:** GET

**URL:** `/api/users/1`

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "name": "Harsha",
  "email": "harsha@example.com"
}
```

## A9. Get User By Nonexistent ID

**Method:** GET

**URL:** `/api/users/999`

**Expected status:** 404 Not Found

**Expected:** User not found error.

## A10. Update Existing User – Profile Details

**Method:** PUT

**URL:** `/api/users/1`

**Request:**

```json
{
  "name": "Harsha V",
  "email": "harsha.v@example.com"
}
```

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "name": "Harsha V",
  "email": "harsha.v@example.com"
}
```

**Expected:** Only name and email should be updated. Password should remain unchanged.

## A11. Update Nonexistent User

**Method:** PUT

**URL:** `/api/users/999`

**Request:**

```json
{
  "name": "Unknown User",
  "email": "unknown@example.com"
}
```

**Expected status:** 404 Not Found

**Expected:** User not found error.

## A12. Update User With Invalid Email

**Method:** PUT

**URL:** `/api/users/1`

**Request:**

```json
{
  "name": "Harsha",
  "email": "wrong-email"
}
```

**Expected status:** 400 Bad Request

**Expected:** Email validation error.

## A13. Update User With Another User's Email

**Method:** PUT

**URL:** `/api/users/1`

**Request:**

```json
{
  "name": "Harsha",
  "email": "arun@example.com"
}
```

**Expected status:** 409 Conflict

**Expected:** Duplicate email error. Existing user details must remain unchanged.

---

# B. TASK CREATION – 6 SCENARIOS

## B1. Create Task 1 For User 1

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "Complete Mini Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "userId": 1
}
```

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "title": "Complete Mini Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "userId": 1
}
```

**Expected:** Task 1 should be created for User 1.

## B2. Create Task 2 For User 1

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "Prepare Documentation",
  "description": "Write project documentation",
  "status": "IN_PROGRESS",
  "userId": 1
}
```

**Expected status:** 200 OK

**Expected:** Task ID should be 2 for User 1.

## B3. Create Task 1 For User 2

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "Review Java Concepts",
  "description": "Prepare Java interview topics",
  "status": "COMPLETED",
  "userId": 2
}
```

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "title": "Review Java Concepts",
  "description": "Prepare Java interview topics",
  "status": "COMPLETED",
  "userId": 2
}
```

**Important:** User 2 gets Task ID 1 even though User 1 already has Task ID 1.

## B4. Create Task For Nonexistent User

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "Invalid Task",
  "description": "Testing nonexistent user",
  "status": "PENDING",
  "userId": 999
}
```

**Expected status:** 404 Not Found

**Expected:** User not found error. Task must not be created.

## B5. Create Task With Invalid Status

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "Invalid Status Task",
  "description": "Testing invalid status",
  "status": "DONE",
  "userId": 1
}
```

**Expected status:** 400 Bad Request

**Expected:** Status validation error.

## B6. Create Task With Invalid Fields

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "",
  "description": "Testing validation",
  "status": "",
  "userId": 0
}
```

**Expected status:** 400 Bad Request

**Expected:** Validation errors for invalid fields.

---

# C. TASK RETRIEVAL – 6 SCENARIOS

## C1. Get All Tasks

**Method:** GET

**URL:** `/api/tasks`

**Expected status:** 200 OK

**Expected response:**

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

**Expected:** All tasks should be returned, grouped by user ID and then task ID.

**Important:** The outer keys represent user IDs, and the inner keys represent task IDs. JSON object keys are represented as strings.

## C2. Get User 1 – Task 1

**Method:** GET

**URL:** `/api/users/1/tasks/1`

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "title": "Complete Mini Project",
  "description": "Finish Task Management API",
  "status": "PENDING",
  "userId": 1
}
```

## C3. Get User 2 – Task 1

**Method:** GET

**URL:** `/api/users/2/tasks/1`

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "title": "Review Java Concepts",
  "description": "Prepare Java interview topics",
  "status": "COMPLETED",
  "userId": 2
}
```

## C4. Get Task Using Nonexistent User

**Method:** GET

**URL:** `/api/users/999/tasks/1`

**Expected status:** 404 Not Found

**Expected:** User not found error.

## C5. Get Nonexistent Task

**Method:** GET

**URL:** `/api/users/1/tasks/999`

**Expected status:** 404 Not Found

**Expected:** Task not found error.

## C6. Get User 1 – Task 2

**Method:** GET

**URL:** `/api/users/1/tasks/2`

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 2,
  "title": "Prepare Documentation",
  "description": "Write project documentation",
  "status": "IN_PROGRESS",
  "userId": 1
}
```

---

# D. TASK UPDATE – 4 SCENARIOS

## D1. Update User 1 – Task 1

**Method:** PUT

**URL:** `/api/users/1/tasks/1`

**Request:**

```json
{
  "title": "Complete Mini Project",
  "description": "Implementation and testing completed",
  "status": "COMPLETED",
  "userId": 1
}
```

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 1,
  "title": "Complete Mini Project",
  "description": "Implementation and testing completed",
  "status": "COMPLETED",
  "userId": 1
}
```

## D2. Update User 2 – Task 1

**Method:** PUT

**URL:** `/api/users/2/tasks/1`

**Request:**

```json
{
  "title": "Review Java Concepts",
  "description": "Java revision completed",
  "status": "IN_PROGRESS",
  "userId": 2
}
```

**Expected status:** 200 OK

**Expected:** Only User 2's Task 1 should change.

## D3. Update Nonexistent Task

**Method:** PUT

**URL:** `/api/users/1/tasks/999`

**Request:**

```json
{
  "title": "Unknown Task",
  "description": "Testing missing task",
  "status": "PENDING",
  "userId": 1
}
```

**Expected status:** 404 Not Found

**Expected:** Task not found error.

## D4. Update Task With Different User ID

**Method:** PUT

**URL:** `/api/users/1/tasks/1`

**Request:**

```json
{
  "title": "Changed Owner",
  "description": "Testing user ownership",
  "status": "PENDING",
  "userId": 2
}
```

**Expected status:** 400 Bad Request

**Expected:** `IllegalArgumentException` with the message:

```text
Cannot change task ownership
```

**Expected:** Task ownership must not change.

---

# E. TASK DELETION – 4 SCENARIOS

## E1. Delete User 1 – Task 2

**Method:** DELETE

**URL:** `/api/users/1/tasks/2`

**Expected status:** 200 OK

**Expected response:**

```json
true
```

**Expected:** Task 2 should be removed from User 1's task map.

**Important:** The current controller returns a boolean, not a message object.

## E2. Get Deleted Task

**Method:** GET

**URL:** `/api/users/1/tasks/2`

**Expected status:** 404 Not Found

**Expected:** Task not found error.

## E3. Delete Nonexistent Task

**Method:** DELETE

**URL:** `/api/users/1/tasks/999`

**Expected status:** 404 Not Found

**Expected:** Task not found error.

## E4. Delete Task Using Nonexistent User

**Method:** DELETE

**URL:** `/api/users/999/tasks/1`

**Expected status:** 404 Not Found

**Expected:** User not found error.

**Expected:** The service should reject the request during the user-existence check, before searching for the task.

---

# F. USER DELETION – 2 SCENARIOS

## F1. Delete User Who Has Tasks

**Method:** DELETE

**URL:** `/api/users/1`

**Expected status:** 409 Conflict

**Expected:** Deletion rejected because User 1 still has an assigned task.

**Expected:** User 1 must remain in the repository.

## F2. Create User 3

**Method:** POST

**URL:** `/api/users`

**Request:**

```json
{
  "name": "Kumar",
  "email": "kumar@example.com",
  "password": "Kumar@123"
}
```

**Expected status:** 201 Created

**Expected response:**

```json
{
  "id": 3,
  "name": "Kumar",
  "email": "kumar@example.com"
}
```

**Expected:** User 3 should be created successfully without any assigned tasks.

**Important:** Do not delete User 3 yet. First perform H3 to verify that an existing user with no tasks receives an empty array.

---

# G. FILTER TASKS BY STATUS – 4 SCENARIOS

## G1. Filter PENDING Tasks

**Method:** GET

**URL:** `/api/tasks/status/PENDING`

**Expected status:** 200 OK

**Expected:** Only tasks with PENDING status.

**Note:** After D1, User 1's Task 1 is COMPLETED. User 2's Task 1 is IN_PROGRESS. Therefore, this request should return an empty array at this point.

## G2. Filter IN_PROGRESS Tasks

**Method:** GET

**URL:** `/api/tasks/status/IN_PROGRESS`

**Expected status:** 200 OK

**Expected:** Only tasks with IN_PROGRESS status.

At this stage, User 2's Task 1 should be returned.

## G3. Filter COMPLETED Tasks

**Method:** GET

**URL:** `/api/tasks/status/COMPLETED`

**Expected status:** 200 OK

**Expected:** Tasks with COMPLETED status.

At this stage, User 1's Task 1 should be returned.

## G4. Filter Using Invalid Status

**Method:** GET

**URL:** `/api/tasks/status/DONE`

**Expected status:** 400 Bad Request

**Expected:** Invalid status error.

**Expected message:**

```text
Status must be PENDING, IN_PROGRESS, or COMPLETED
```

**Important:** The current service validation is case-sensitive. Use uppercase status values for successful requests.

---

# H. FILTER TASKS BY USER – 3 SCENARIOS

## H1. Get User 1 Tasks

**Method:** GET

**URL:** `/api/tasks/user/1`

**Expected status:** 200 OK

**Expected:** User 1's remaining tasks only.

At this point, User 1 should have Task 1 only because Task 2 was deleted.

## H2. Get User 2 Tasks

**Method:** GET

**URL:** `/api/tasks/user/2`

**Expected status:** 200 OK

**Expected:** User 2's tasks only.

User 2 should have Task 1.

## H3. Get User 3 Tasks – Registered User With No Tasks

**Method:** GET

**URL:** `/api/tasks/user/3`

**Expected status:** 200 OK

**Expected response:**

```json
[]
```

**Expected:** Empty array because User 3 exists but has no tasks.

**Important distinction:** An existing user with no tasks receives `200 OK` and `[]`. A nonexistent user receives `404 Not Found`.

---

# I. NESTED HASHMAP VERIFICATION – 3 SCENARIOS

## I1. Verify Same Task ID For Different Users

**Method:** GET

**URLs:**

```text
/api/users/1/tasks/1
/api/users/2/tasks/1
```

**Expected:** Both requests return different tasks.

**Purpose:** Verify that task IDs are unique within each user, not globally.

## I2. Verify Deleting One User's Task Does Not Affect Another User

**Method:** GET

**URL:** `/api/users/2/tasks/1`

**Expected status:** 200 OK

**Expected:** User 2's Task 1 must still exist even though User 1's Task 2 was deleted.

**Purpose:** Verify independent task storage for each user.

## I3. Verify User 1's Next Task ID

**Method:** POST

**URL:** `/api/tasks`

**Request:**

```json
{
  "title": "New User 1 Task",
  "description": "Check task ID generation",
  "status": "PENDING",
  "userId": 1
}
```

**Expected status:** 200 OK

**Expected response:**

```json
{
  "id": 3,
  "title": "New User 1 Task",
  "description": "Check task ID generation",
  "status": "PENDING",
  "userId": 1
}
```

**Purpose:** Verify that deleting Task 2 does not reset the next task ID.

**Expected:** User 1 receives Task ID 3 because the repository maintains an independent increasing counter for each user.

---

# J. SECURITY AND RESPONSE VERIFICATION – 1 SCENARIO

## J1. Verify Password Is Not Exposed

**Method:** GET

**URL:** `/api/users`

**Expected status:** 200 OK

**Expected:** User responses contain only:

- id
- name
- email

The following fields must not appear:

- password
- passwordHash

**Purpose:** Verify that the API does not expose password information.

---

# K. CHANGE PASSWORD API TESTING – 5 SCENARIOS

**Endpoint:** `/api/users/{id}/change-password`

**Method:** PUT

**Purpose:** Allows a user to change their password after verifying their current password.

## K1. Change Password – Valid Current Password

**Method:** PUT

**URL:** `/api/users/1/change-password`

**Request:**

```json
{
  "currentPassword": "Harsha@123",
  "newPassword": "NewHarsha@456"
}
```

**Expected status:** 200 OK

**Expected response:**

```json
{
  "message": "Password updated successfully"
}
```

**Expected:** The new password should be hashed using BCrypt and stored. The raw password must not be stored.

## K2. Change Password – Incorrect Current Password

**Method:** PUT

**URL:** `/api/users/1/change-password`

**Request:**

```json
{
  "currentPassword": "Wrong@123",
  "newPassword": "AnotherNew@456"
}
```

**Expected status:** 400 Bad Request

**Expected:** Current password verification fails. The stored password hash must remain unchanged.

## K3. Change Password – Invalid New Password

**Method:** PUT

**URL:** `/api/users/1/change-password`

**Request:**

```json
{
  "currentPassword": "NewHarsha@456",
  "newPassword": "weak"
}
```

**Expected status:** 400 Bad Request

**Expected:** New password validation error.

Password must contain at least:

- One uppercase letter
- One lowercase letter
- One digit
- One supported special character
- Eight characters

The password must not be updated.

## K4. Change Password – Nonexistent User

**Method:** PUT

**URL:** `/api/users/999/change-password`

**Request:**

```json
{
  "currentPassword": "OldPassword@123",
  "newPassword": "NewPassword@456"
}
```

**Expected status:** 404 Not Found

**Expected:** User not found error. No password should be updated.

## K5. Verify Old and New Passwords

**Purpose:** Verify that a successful password change actually updates the stored password hash.

After K1 succeeds:

1. Verify the old password no longer matches the stored hash.
2. Verify the new password matches the stored hash.
3. Verify that the password hash is not returned by any user response endpoint.

**Expected:**

- Old password: Does not match.
- New password: Matches.
- API response: Does not expose password or passwordHash.

**Note:** Password matching should be verified through service tests or a controlled test method, not by exposing the stored hash through a public API.

---

# F3. DELETE USER 3 – No Assigned Tasks

**Execute this scenario after H3.**

**Method:** DELETE

**URL:** `/api/users/3`

**Expected status:** 200 OK

**Expected response:**

```json
{
  "message": "User with ID 3 deleted successfully"
}
```

**Expected:** User 3 should be deleted successfully because the user has no assigned tasks.

---

# L. EXPECTED ERROR STATUS SUMMARY

| Error scenario | Expected status |
|---|---:|
| Invalid email | 400 |
| Blank required field | 400 |
| Invalid task status during creation | 400 |
| Invalid status during filtering | 400 |
| Invalid user ID in task request (zero or negative) | 400 |
| Invalid new password | 400 |
| Incorrect current password | 400 |
| Duplicate email | 409 |
| Deleting user with assigned tasks | 409 |
| Nonexistent user | 404 |
| Nonexistent task | 404 |
| Task ownership change attempt | 400 |
| Unexpected server exception | 500 |

**Error response body:** The exact JSON fields and messages depend on the project's `GlobalExceptionHandler`. Record the actual response body returned by Postman rather than assuming a particular error JSON structure.

---

# M. FINAL TEST SUMMARY

| Category | Scenarios |
|---|---:|
| User API | 13 |
| Task creation | 6 |
| Task retrieval | 6 |
| Task update | 4 |
| Task deletion | 4 |
| User deletion | 3 |
| Status filtering | 4 |
| User filtering | 3 |
| Nested HashMap verification | 3 |
| Password response verification | 1 |
| Password change | 5 |
| **Total** | **52** |

## Testing Instructions

1. Restart the backend to clear in-memory data.
2. Execute scenarios in the listed order.
3. Follow the dependency noted for User 3: create User 3, test the empty task list, then delete User 3.
4. Use the same users and tasks created in earlier scenarios.
5. Record the actual HTTP status and response body.
6. Mark each scenario PASS or FAIL.
7. If a scenario fails, investigate the implementation before changing the expected result.
8. Confirm that the status setters in `Task.java` and `TaskRequestDTO.java` correctly assign `this.status = status`.
9. Verify that successful task updates actually change the status before proceeding with status-filter tests.

**Important:** These scenarios describe the expected behavior of the current implementation. They are a testing checklist, not evidence that all 52 scenarios have already passed.

Use this document as the complete Postman review checklist for the Task Management API.