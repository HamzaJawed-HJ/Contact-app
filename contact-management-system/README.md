# Contact Management System - Backend

A comprehensive web-based contact management system built with Spring Boot, featuring JWT authentication, RESTful APIs, and complete CRUD operations for managing contacts.

## Features

- **User Authentication & Authorization**
    - User registration with email or phone number
    - JWT-based authentication (Access & Refresh tokens)
    - Password change functionality
    - Secure logout with token revocation

- **Contact Management**
    - Create, read, update, and delete contacts
    - Pagination support (10 contacts per page)
    - Search/filter contacts by first name and last name
    - Multiple emails and phone numbers per contact with labels
    - Each contact includes: First Name, Last Name, Title, Emails, Phone Numbers

- **Export/Import**
    - Export contacts to CSV or Excel (XLSX)
    - Import contacts from CSV or Excel files

- **Security**
    - Spring Security with JWT authentication
    - BCrypt password encryption
    - Role-based access control
    - CORS configuration

- **Logging**
    - SLF4J with Logback
    - File-based logging with rolling policies
    - Separate error logs

- **Testing**
    - Unit tests with JUnit 5 and Mockito
    - Service and repository layer tests

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA & Hibernate**
- **Spring Security**
- **SQL Server**
- **JWT (JSON Web Tokens)**
- **Lombok**
- **Apache POI** (Excel processing)
- **Apache Commons CSV**
- **JUnit 5 & Mockito**
- **SLF4J & Logback**
- **Maven**

## Prerequisites

- JDK 17 or higher
- Maven 3.6+
- SQL Server 2019 or higher
- SonarQube (optional, for code quality analysis)

## Database Setup

1. Create a database in SQL Server:
```sql
CREATE DATABASE contact_management_db;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=contact_management_db;encrypt=true;trustServerCertificate=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Installation & Running

1. Clone the repository
```bash
git clone <repository-url>
cd contact-management-system
```

2. Build the project
```bash
mvn clean install
```

3. Run the application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api`

## API Endpoints

### Authentication APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register a new user |
| POST | `/auth/login` | Login user |
| POST | `/auth/refresh-token` | Refresh access token |
| POST | `/auth/logout` | Logout user |

### User APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users/profile` | Get current user profile |
| PUT | `/users/change-password` | Change password |

### Contact APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/contacts` | Create new contact |
| GET | `/contacts` | Get all contacts (paginated) |
| GET | `/contacts/{id}` | Get contact by ID |
| GET | `/contacts/search?query={query}` | Search contacts |
| PUT | `/contacts/{id}` | Update contact |
| DELETE | `/contacts/{id}` | Delete contact |
| GET | `/contacts/export/csv` | Export contacts to CSV |
| GET | `/contacts/export/excel` | Export contacts to Excel |
| POST | `/contacts/import/csv` | Import contacts from CSV |
| POST | `/contacts/import/excel` | Import contacts from Excel |

## API Request/Response Examples

### 1. Register User
**POST** `/auth/register`
```json
{
  "emailOrPhone": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "user": {
      "id": 1,
      "email": "user@example.com",
      "phoneNumber": null,
      "firstName": "John",
      "lastName": "Doe"
    }
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 2. Create Contact
**POST** `/contacts`
```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "title": "Software Developer",
  "emails": [
    {
      "email": "jane.smith@example.com",
      "label": "Work"
    }
  ],
  "phones": [
    {
      "phoneNumber": "1234567890",
      "label": "Personal"
    }
  ]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Contact created successfully",
  "data": {
    "id": 1,
    "firstName": "Jane",
    "lastName": "Smith",
    "title": "Software Developer",
    "emails": [
      {
        "id": 1,
        "email": "jane.smith@example.com",
        "label": "Work"
      }
    ],
    "phones": [
      {
        "id": 1,
        "phoneNumber": "1234567890",
        "label": "Personal"
      }
    ],
    "createdAt": "2024-01-15 10:30:00",
    "updatedAt": "2024-01-15 10:30:00"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

## Running Tests

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn clean test jacoco:report
```

Test reports will be generated in `target/site/jacoco/index.html`

## SonarQube Integration

1. Start SonarQube server
```bash
# Using Docker
docker run -d --name sonarqube -p 9000:9000 sonarqube:latest
```

2. Run SonarQube analysis
```bash
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=contact-management-system \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=your_sonar_token
```

## Project Structure

```
src/
├── main/
│   ├── java/com/contactmanagement/
│   │   ├── config/              # Configuration classes
│   │   ├── controller/          # REST Controllers
│   │   ├── exception/           # Custom exceptions
│   │   ├── model/
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   └── entity/         # JPA Entities
│   │   ├── repository/         # JPA Repositories
│   │   ├── security/           # Security configuration
│   │   ├── service/            # Business logic
│   │   └── util/               # Utility classes
│   └── resources/
│       ├── application.properties
│       └── logback-spring.xml
└── test/                       # Unit tests
```

## Security Notes

- All passwords are encrypted using BCrypt
- JWT secret key should be changed in production
- Access tokens expire in 24 hours
- Refresh tokens expire in 7 days
- CORS is configured for frontend integration
