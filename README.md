# Pagecraft

Pagecraft is a knowledge management web application built with Java 17, Spring Boot, Thymeleaf, and PostgreSQL. It enables users to organise information into workspaces and manage related pages through a browser-based interface.

## Features

- Create, view, edit, and delete workspaces.
- Create, view, edit, and delete pages within workspaces.
- Organise related information within dedicated workspaces.

## Technology Stack

- Java 17
- Spring Boot
- PostgreSQL
- Spring Data JPA / Hibernate
- Flyway
- Thymeleaf
- Maven
- Docker Compose
- JUnit 5 and Testcontainers

## Architecture

The application follows a layered architecture:

- **Controllers:** Handle HTTP requests and navigation.
- **Services:** Implement application rules and business logic.
- **Repositories:** Manage database access.
- **Entities:** Represent the persistence model.
- **DTOs:** Transfer data between application layers and views.
- **Templates:** Render the user interface using Thymeleaf.

## Project Status

Under development.
