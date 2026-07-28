# Todo List

A full-stack task management application built with Spring Boot, React, and
TypeScript. Version 1 provides CRUD operations backed by an in-memory H2
database and a responsive dark-themed interface.

## Features

- View all tasks in a scrollable list
- Create, select, update, and delete tasks
- Track open and completed tasks
- Assign high, medium, or low priority
- Set task descriptions and due dates
- Responsive interface for desktop and mobile
- Request validation and basic API error handling

## Technology

### Backend

- Java 26
- Spring Boot 4.1
- Spring Web MVC
- Spring Data JPA
- Jakarta Validation
- H2 in-memory database
- Maven

### Frontend

- React 19
- TypeScript 6
- Vite 8
- CSS

## Project Structure

```text
.
├── backend/                 Spring Boot REST API
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/ltd/task/
│       │   ├── config/
│       │   ├── common/error/
│       │   └── task/
│       │       ├── controller/
│       │       ├── domain/
│       │       ├── dto/
│       │       ├── repository/
│       │       └── service/
│       └── test/
└── frontend/                React application
    └── src/
        ├── components/
        ├── services/
        └── types/
```

## Prerequisites

Install or configure:

- JDK 26
- Node.js 22.12 or newer; Node.js 24 is recommended
- IntelliJ IDEA or another Java IDE

The backend contains Maven Wrapper scripts, so a separate Maven installation
is not normally required.

## Running the Backend

### IntelliJ IDEA

1. Open `backend/pom.xml`.
2. Right-click the file and select **Add as Maven Project**.
3. Reload the project from the Maven tool window.
4. Open
   `backend/src/main/java/com/ltd/task/TaskApplication.java`.
5. Run `TaskApplication.main()`.

If this repository was previously opened when the backend directory was named
`wip`, unlink the missing `wip/pom.xml` Maven project and import
`backend/pom.xml`. The application run classpath must include
`backend/target/classes`.

### Command line

From the project root on Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
cd backend
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`.

Verify it with:

```text
GET http://localhost:8080/api/v1/tasks
```

An empty database returns:

```json
[]
```

## Running the Frontend

Open a second terminal from the project root:

```powershell
cd frontend
npm install
npm run dev
```

On Windows systems that block PowerShell scripts, use:

```powershell
npm.cmd install
npm.cmd run dev
```

Open `http://localhost:5173`.

The frontend expects the backend at
`http://localhost:8080/api/v1/tasks`. To use another address, copy
`frontend/.env.example` to `frontend/.env.local` and change:

```dotenv
VITE_API_BASE_URL=http://localhost:8080/api/v1/tasks
```

Restart the Vite development server after changing environment variables.

## REST API

Base path:

```text
/api/v1/tasks
```

| Method | Endpoint | Description | Success |
| --- | --- | --- | --- |
| `POST` | `/api/v1/tasks` | Create a task | `201 Created` |
| `GET` | `/api/v1/tasks` | List all tasks | `200 OK` |
| `PUT` | `/api/v1/tasks/{taskId}` | Update a task | `200 OK` |
| `DELETE` | `/api/v1/tasks/{taskId}` | Delete a task | `204 No Content` |

### Create request

```json
{
  "title": "Walk the dog",
  "description": "Rex needs a walk",
  "dueDate": "2026-07-28",
  "priority": "HIGH"
}
```

New tasks receive a generated UUID, start with the `OPEN` status, and receive
server-managed `created` and `updated` timestamps.

### Update request

```json
{
  "title": "Walk the dog",
  "description": "Rex needs a longer walk",
  "dueDate": "2026-07-29",
  "status": "COMPLETE",
  "priority": "MEDIUM"
}
```

Valid status values are `OPEN` and `COMPLETE`. Valid priority values are
`HIGH`, `MEDIUM`, and `LOW`.

## Testing and Validation

Run the backend tests:

```powershell
cd backend
.\mvnw.cmd test
```

Validate the frontend:

```powershell
cd frontend
npm.cmd run lint
npm.cmd run build
```

## Version 1 Data Storage

Tasks are stored only in the H2 in-memory database. All task data is deleted
when the Spring Boot application stops or restarts. External database support
and persistent storage are outside the Version 1 scope.
