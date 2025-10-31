# Spring Boot Project Example

This is an example project based on Spring Boot, demonstrating how to build a backend service with PDF and JSON file processing capabilities.

## Project Features

- Provides PDF file content extraction functionality
- Supports JSON file processing
- Includes a complete user management module (create, query, update, delete)
- Uses Spring Data JPA for database operations
- Provides global exception handling
- Supports pagination and conditional search

## Technology Stack

- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Apache PDFBox (for PDF processing)
- Jackson (for JSON processing)

## Main Features

### PDF Processing
- Upload PDF files
- Extract text content
- Analyze text styles (color, font size, bold, etc.)

### JSON Processing
- Extract data from JSON files
- Export data to Excel files

### User Management
- Create users
- Query user information
- Update user profiles
- Soft delete and hard delete
- Pagination queries
- Conditional search
- User status management

## API Documentation

### User Management API (`/api/users`)
- `POST` Create a user
- `GET /{id}` Get user details
- `GET` Get all users
- `GET /page` Paginate users
- `GET /status/{status}` Query users by status
- `GET /search` Conditionally search users
- `PUT /{id}` Update a user
- `DELETE /{id}` Delete a user
- `POST /{id}/soft-delete` Soft delete a user
- `GET /stats` Get user statistics

### PDF Processing API (`/uploadPdf`)
- `POST` Upload and process a PDF file

### JSON Processing API (`/extractToJson`)
- `POST` Extract data from a JSON file
- `GET /extractToExcel` Extract data and export to Excel

## Exception Handling

- Global exception handling
- Resource not found exceptions
- Duplicate resource exceptions
- Request parameter validation exceptions

## Database Design

- Uses PostgreSQL database
- User table includes indexes (username and email)
- Supports soft deletion

## Security

- Request parameter validation
- Secure exception handling

## How to Run

1. Ensure Java 11+ and PostgreSQL are installed
2. Configure database connection details (in application.properties)
3. Run `./gradlew bootRun` to start the application

## Testing

- Includes basic context loading tests
- APIs can be tested using Postman or curl

## Building

- Built with Gradle
- Run `./gradlew build` to build the project

## Configuration

- All configurations are in application.properties
- Configure database connections, server port, and other settings

This project can serve as a foundational template for Spring Boot backend services; you can extend it with additional features as needed.