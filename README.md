# E-commerce Platform

A modular and scalable backend system for an e-commerce platform built using Java, Spring Boot, and Clean Architecture principles.  
The project is designed using a multi-module structure to ensure maintainability, testability, and separation of concerns.

---

## Overview

This platform provides core e-commerce functionalities such as:

- User authentication and management
- Product catalog management
- Order processing
- Event-driven architecture
- Modular design with independent business domains

The system follows Domain-Driven Design (DDD) and Clean Architecture concepts to keep business logic independent from frameworks and external technologies.

---

## Technology Stack

- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security
- PostgreSQL
- Flyway for database migrations
- Maven multi-module project
- Docker and Docker Compose
- JWT Authentication
- RESTful APIs

---

## Project Structure

The project is divided into multiple independent modules:

### 1. Bootstrap Module

Location: `bootstrap/`

This is the main entry point of the application.

Responsibilities:

- Application startup
- Global configurations
- OpenAPI/Swagger configuration
- Health check controller

---

### 2. Modules

All business domains are placed under the `modules/` directory.

#### User Module

Location: `modules/user-module/`

Handles:

- User registration and login
- JWT authentication
- Email verification
- Role management
- Security configuration

Main features:

- Authentication and authorization
- User management APIs
- Secure password handling
- Event publishing on user actions

---

#### Product Module

Location: `modules/product-module/`

Handles:

- Product creation and management
- Categories
- Product search
- Publishing products

Key components:

- Product domain model
- REST controllers
- Application use cases
- Persistence layer

---

#### Order Module

Location: `modules/order-module/`

Handles:

- Placing orders
- Order lifecycle
- Order events
- Order status management

Features:

- Event-driven order processing
- Domain events
- Repository abstraction
- Order validation logic

---

### 3. Shared Modules

Common functionality shared across all business modules.

#### Common Domain

Location: `shared/common-domain/`

Contains:

- Base domain models
- Value objects
- Domain exceptions
- Common domain utilities

#### Common Application

Location: `shared/common-application/`

Contains:

- Base use case interfaces
- Event publishing contracts

#### Common Infrastructure

Location: `shared/common-infrastructure/`

Contains:

- API response wrappers
- Base JPA entities
- Security utilities
- Infrastructure-level configurations

---

## Architecture Approach

The project follows:

- Clean Architecture
- Domain-Driven Design
- Layered Architecture
- Event-driven communication
- SOLID principles

Each module is structured into:

- Domain
- Application
- Infrastructure
- Presentation

This ensures that:

- Business logic is framework-independent
- Code is highly testable
- Modules can evolve independently

---

## Database Management

- PostgreSQL is used as the database
- Flyway is used for schema versioning
- Each module has its own migration scripts

Example migration locations:

- User Module: `V1__create_users_table.sql`
- Product Module: `V2__create_product_schema.sql`
- Order Module: `V3__create_order_schema.sql`

---

## Running the Application

### Prerequisites

- Java 17 or higher
- Maven
- Docker
- PostgreSQL

### Running with Docker

Use the provided docker-compose file:

```bash
docker-compose up
