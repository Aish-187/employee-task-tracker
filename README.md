# Employee Task Tracker

A command-line Java application for managing employee tasks. Covers Deliverables 1, 8, and 9 of the Task Management System curriculum.

---

## Quick Start

```bash
# Build
mvn package -DskipTests

# Run
java -jar target/employee-task-tracker-1.0.0.jar

# Run with Docker
docker build -t employee-task-tracker .
docker run -it employee-task-tracker
```

---

## Project Structure

```
src/
├── main/java/com/tasktracker/
│   ├── model/        Task.java, TaskStatus.java
│   ├── service/      TaskService.java, TaskServiceImpl.java, TaskNotFoundException.java
│   └── cli/          Application.java, MenuHandler.java
└── test/java/com/tasktracker/
    ├── service/      TaskServiceImplTest.java, TaskServiceValidationTest.java
    ├── cli/          MenuHandlerTest.java
    └── integration/  TaskLifecycleIntegrationTest.java
```

---

## Testing Explanation

### Unit Tests vs Integration Tests

| Type | File | Scope |
|---|---|---|
| Unit | `TaskServiceImplTest` | Single class, no I/O |
| Unit (Mockito) | `MenuHandlerTest` | CLI layer, service mocked |
| Parameterized | `TaskServiceValidationTest` | Multiple inputs, validation rules |
| Integration | `TaskLifecycleIntegrationTest` | Full add→view→complete→delete flow |

### Mocking Explanation

`MenuHandlerTest` uses **Mockito** to replace the real `TaskService` with a mock:

```java
@Mock TaskService taskService;
```

This means:
- The test never touches `TaskServiceImpl`
- We verify **interactions** (`verify(taskService).addTask(...)`)
- The test is fast, deterministic, and isolated

### Coverage Explanation

JaCoCo measures **instruction coverage** (bytecode-level). The build enforces **75% minimum** via `mvn verify`.

```
Layer            Target
Service Layer    ≥ 80%
CLI Layer        ≥ 70%
Overall          ≥ 75%
```

Generate the report:
```bash
mvn test jacoco:report
open target/site/jacoco/index.html
```

---

## CI/CD Pipeline

### Workflow: `.github/workflows/ci-cd.yml`

On every push, the pipeline:

1. **Checkout** code
2. **Lint** – Checkstyle validates code style
3. **Build & Test** – `mvn test`
4. **Coverage Gate** – fails if instruction coverage < 75%
5. **Docker Build** – multi-stage, tagged with `VERSION-buildN-SHA`

On merge to **`main`**:

6. **Deploy** – replaces running container, logs result
7. **Rollback info** – previous tag preserved

On merge to **`dev`**:

6. Deploy to dev environment container

### Failure Simulation (Deliverable 9, Step 4)

To demonstrate pipeline failure:

1. Edit `TaskServiceImpl.java` — change `validateTitle` to never throw:
   ```java
   // BROKEN: removes null check
   private void validateTitle(String title) {}
   ```
2. Push → pipeline **fails** at test step (`rejectsNullTitle` catches it)
3. Revert the change → push → pipeline **passes**

### Manual Rollback

```bash
# List available tags
docker images employee-task-tracker

# Roll back to previous version
docker stop task-tracker-app
docker rm task-tracker-app
docker run -d --name task-tracker-app employee-task-tracker:<PREVIOUS_TAG>
```

---

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `APP_ENV` | `production` | Runtime environment |
| `APP_VERSION` | `1.0.0` | Application version |

---

## Lessons Learned

- **Unit tests** should assert _what_ the result is, not just _that_ it exists.
- **Parameterized tests** eliminate repetitive validation test code.
- **Mocking** isolates the class under test and enables testing of interactions.
- **Coverage gates** block merges before quality regressions reach main.
- **Multi-stage Docker builds** keep the final image small (JRE only, no Maven/JDK).

---

## Test Audit Report

### Coverage Gaps Identified (Before This Work)
- No test for null title input
- No test for already-completed task
- No test for non-existent ID on delete
- No test for CLI layer at all

### Fixes Applied
| Gap | Test Added |
|---|---|
| Null title | `rejectsNullTitle` (parameterized) |
| Already completed | `throwsWhenAlreadyCompleted` |
| Non-existent delete | `deleteTaskThrowsForUnknownId` |
| CLI dispatch | `MenuHandlerTest` (full Mockito suite) |

### Intentional Break Test

Remove ownership check (simulate `markCompleted` always succeeding for any ID):
```java
// REMOVE this check:
Task task = findById(taskId).orElseThrow(() -> new TaskNotFoundException(taskId));
```
Tests that catch it:
- `throwsForUnknownId` in `MarkCompleted` — failure message: `"Task not found with id: 99"`
- `markCompletedThrowsForNonExistentIds` parameterized test

The failure messages clearly identify which assertion caught the break.
