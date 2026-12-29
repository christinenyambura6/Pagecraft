# Pagecraft

Pagecraft is a web-based knowledge management application built with Java 17 and Spring Boot. It enables users to organise information into workspaces and create, edit, search, and manage pages through a browser-based interface.

The application provides user authentication, workspace ownership, rich-text editing, automatic saving, and PostgreSQL persistence.

## Features

### Workspace and Page Management
- Create, view, edit, and delete workspaces.
- Create, view, edit, and delete pages within workspaces.
- Search page titles and content within a workspace.

### Rich-Text Editing
- Quill rich-text editor.
- Automatic saving for new and existing pages.
- Autosave status feedback.
- HTML sanitization using Jsoup.

### Authentication and Security
- User registration and login.
- BCrypt password hashing.
- User-specific workspace ownership.
- Authorization checks for workspace and page access.
- CSRF protection.
- Server-side input validation.
- Centralized exception handling.

### Database and Persistence
- PostgreSQL database.
- Flyway-managed database migrations.
- Hibernate schema validation.
- Persistent Docker volume for database storage.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application language |
| Spring Boot 3.5.6 | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA / Hibernate | Database persistence |
| PostgreSQL 17 | Relational database |
| Flyway | Database migrations |
| Thymeleaf | Server-rendered templates |
| Quill 2 | Rich-text editing |
| Jsoup | HTML sanitization |
| Maven | Build and dependency management |
| Docker Compose | Container orchestration |
| JUnit 5 | Automated testing |
| Testcontainers | Integration testing |
| JaCoCo | Code coverage reporting |

## Architecture

Pagecraft follows a layered application architecture:

- **Controllers:** Handle HTTP requests.
- **Services:** Implement business logic.
- **Repositories:** Handle database access.
- **Entities:** Represent persistent database records.
- **DTOs:** Transfer and validate application data.
- **Templates:** Render the browser interface using Thymeleaf.
- **Security:** Manage authentication and authorization.

## Prerequisites

- Git
- Docker and Docker Compose
- Java 17 and Maven for local development and testing.
- Docker running for Testcontainers integration tests.

## Getting Started

### 1. Clone the Repository

    git clone https://gitea.kood.tech/christinenyambura/Pagecraft.git
    cd Pagecraft

### 2. Configure Environment Variables

Copy the example environment file:

    cp .env.example .env

Configure your database credentials in `.env`:

    DB_HOST=postgres
    DB_PORT=5432
    DB_NAME=pagecraft
    DB_USERNAME=pagecraft_user
    DB_PASSWORD=replace_with_a_secure_password

To create an initial administrator account, optionally configure both:

    PAGECRAFT_BOOTSTRAP_EMAIL=admin@example.com
    PAGECRAFT_BOOTSTRAP_PASSWORD=replace_with_a_secure_password

The bootstrap password must contain at least 12 characters and must not exceed 72 UTF-8 bytes.

### 3. Build and Start the Application

    docker compose up --build -d

Check the containers:

    docker compose ps

View application logs:

    docker compose logs -f app

Open http://localhost:8080 in your browser.

### 4. Stop the Application

    docker compose down

To remove the database volume and its stored data:

    docker compose down -v

**Warning:** Removing the volume permanently deletes the database data stored in it.

## Running Tests

Use Java 17 and run:

    export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
    export PATH="$JAVA_HOME/bin:$PATH"
    mvn clean verify

JaCoCo coverage reports are generated at `target/site/jacoco/index.html`.

## Database Migrations

Flyway manages database schema changes.

- `V1__create_workspaces_and_pages.sql` creates the initial workspace and page tables.
- `V2__add_user_accounts_and_workspace_ownership.sql` introduces user accounts and workspace ownership.

Migrations run automatically when the application starts.

## Project Structure

    pagecraft/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/pagecraft/
    │   │   │   ├── config/
    │   │   │   ├── controller/
    │   │   │   ├── dto/
    │   │   │   │   └── form/
    │   │   │   ├── entity/
    │   │   │   ├── repository/
    │   │   │   ├── security/
    │   │   │   ├── service/
    │   │   │   └── validation/
    │   │   └── resources/
    │   │       ├── db/migration/
    │   │       ├── static/
    │   │       ├── templates/
    │   │       └── application.yml
    │   └── test/
    ├── .env.example
    ├── .gitignore
    ├── Dockerfile
    ├── compose.yaml
    ├── pom.xml
    └── README.md

## Security Notes

- Keep database credentials and bootstrap passwords private.
- Never commit the `.env` file.
- Use strong passwords.
- Configure HTTPS and production-specific security settings before deployment.
- Maintain regular database backups.

## Project Status

Actively developed.
