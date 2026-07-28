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

### Option 1: Docker (Recommended)

- Docker Desktop or Docker Engine 20.10+
- No JDK, Node.js, or IDE required

### Option 2: Local Development

- JDK 26
- Node.js 22.12 or newer; Node.js 24 is recommended
- IntelliJ IDEA or another Java IDE

The backend contains Maven Wrapper scripts, so a separate Maven installation
is not normally required.

## Quick Start with Docker

### Run Both Services

From the project root, start the entire application with a single command:

```bash
docker compose up -d
```

This builds and starts:
- **Backend API**: http://localhost:8080/api/v1/tasks
- **Frontend UI**: http://localhost:80 (or http://localhost)

### Verify Services

```bash
# Check running containers
docker compose ps

# View logs
docker compose logs -f backend    # Backend logs
docker compose logs -f frontend   # Frontend logs
docker compose logs -f            # All logs
```

### Stop Services

```bash
docker compose down
```

### Rebuild Images

If you make changes to the source code:

```bash
docker compose build
docker compose up -d
```

### View Image Sizes

```bash
docker images javatodoapp-*
```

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

## Docker Architecture

### Images

- **javatodoapp-backend**: Multi-stage Maven build (155MB) → JRE runtime
  - Builder stage compiles Spring Boot application
  - Runtime stage includes only JRE and compiled JAR
  - Exposes port 8080

- **javatodoapp-frontend**: Multi-stage Node.js build (26.1MB) → Nginx runtime
  - Builder stage installs dependencies and runs Vite build
  - Runtime stage includes only Nginx and static assets
  - Exposes port 80

### Networking

- Both services run on a shared Docker network (`todo-network`)
- Frontend reaches backend via hostname `backend:8080` (internal network)
- Health checks ensure service readiness before dependent services start

### Build Optimization

- **Layer caching**: Dependencies installed separately from source for faster rebuilds
- **.dockerignore**: Excludes git, node_modules, dist, and IDE files from build context
- **Multi-stage builds**: Production images contain only runtime requirements

## Troubleshooting

### Port Already in Use

If port 8080 (backend) or 80 (frontend) is in use, edit `docker-compose.yml`:

```yaml
services:
  backend:
    ports:
      - "8888:8080"  # Map host 8888 to container 8080
  frontend:
    ports:
      - "3000:80"    # Map host 3000 to container 80
```

Then access frontend at http://localhost:3000.

### Services Won't Start

```bash
# Check health status
docker compose ps

# View error logs
docker compose logs backend
docker compose logs frontend

# Full reset (removes images and volumes)
docker compose down -v
docker system prune -a
docker compose up -d
```

### Frontend Can't Reach Backend

The frontend automatically connects to `http://backend:8080/api/v1/tasks` within the Docker network. If accessing from outside the container (browser), use `http://localhost:8080/api/v1/tasks`.
