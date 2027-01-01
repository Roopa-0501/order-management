# Order Management System

A Spring Boot-based Order Management application developed as part of my **HexaCluster Internship Preparation**.

This project brings together backend development, database management, software testing, containerization and CI automation through a practical application.

## Project Overview

The Order Management System provides REST APIs for user authentication and order management. It uses JWT-based authentication, PostgreSQL for persistent storage, and a layered backend architecture.

The project also incorporates automated testing at multiple levels and Docker-based deployment.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Unit Testing | JUnit 5, Mockito |
| Integration Testing | Spring Boot Test, TestRestTemplate |
| End-to-End Testing | Python, Playwright, Chromium |
| Database Verification | psycopg |
| Containerization | Docker |
| Container Orchestration | Docker Compose |
| CI Automation | GitHub Actions |
| Build Tool | Maven |

## Key Features

- User registration and authentication.
- JWT-based authentication and authorization.
- REST APIs for order creation and management.
- PostgreSQL database integration.
- Persistent order storage.
- Automated testing across multiple levels.
- Dockerized Spring Boot application.
- Docker Compose configuration for application and database services.
- GitHub Actions workflow for automated testing.

## Testing Strategy

The project implements three levels of testing:

### 1. Unit Testing
- JUnit 5 and Mockito.
- Tests business logic independently.
- Covers order and authentication service behavior.

### 2. Integration Testing
- Spring Boot Test and TestRestTemplate.
- Uses a real PostgreSQL test database.
- Verifies API, service, repository and database interactions.

### 3. End-to-End Testing
- Python, Playwright and Chromium.
- Exercises the application's HTTP workflow through a browser.
- Verifies order persistence directly in PostgreSQL using psycopg.

## Docker and Containerization

The application uses a multi-stage Dockerfile:

- Maven and JDK are used during the build stage.
- A lightweight Java runtime is used in the final image.
- The application runs as a non-root user.

Docker Compose coordinates the application and PostgreSQL database containers.

To start the application:

```bash
docker compose up -d --build
```

To check running containers:

```bash
docker compose ps
```

To view application logs:

```bash
docker compose logs -f app
```

## Continuous Integration

GitHub Actions automates the testing workflow.

The CI pipeline includes:

1. Checking out the repository.
2. Setting up Java and Maven.
3. Building the application.
4. Running unit tests.
5. Running PostgreSQL integration tests.
6. Setting up Python and Playwright.
7. Running browser-to-database tests.

The workflow is triggered by pushes to the development branch and pull requests targeting the main branch.

## Learning Objectives – HexaCluster Preparation

This project serves as a practical implementation of concepts studied during my HexaCluster preparation.

| Area | Concepts Practised |
|---|---|
| Linux | System services, processes and networking |
| Git & GitHub | Branching, merging, conflict resolution and pull requests |
| Backend Development | REST APIs, authentication and authorization |
| Database | PostgreSQL, SQL and persistence |
| Software Testing | Unit, integration and end-to-end testing |
| Automation | Bash scripting and test harnesses |
| Docker | Dockerfiles, images and containers |
| Docker Compose | Multi-container application management |
| CI | GitHub Actions and automated test execution |

## Running Locally

### Prerequisites

- Java 21
- Docker Engine
- Docker Compose
- Git

### Setup

Clone the repository:

```bash
git clone <repository-url>
cd order-management
```

Create a `.env` file in the project root with the required environment variables:

```env
DB_PASSWORD=<your-database-password>
JWT_SECRET=<your-jwt-secret>
```

Start the application:

```bash
docker compose up -d --build
```

The application will be available at:

```text
http://localhost:8080
```

## Project Purpose

The primary objective of this project is to strengthen practical software engineering skills by integrating backend development, database operations, testing, containerization and CI automation into a single application.
