# Contact Management System

A comprehensive full-stack web application for managing contacts efficiently with user authentication, CRUD operations, and import/export functionality.

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Screenshots](#images)
- [Project Structure](#project-structure)
- [Installation & Setup](#installation--setup)
- [API Documentation](#api-documentation)
- [Usage Guide](#usage-guide)
- [Testing](#testing)
- [Deployment](#deployment)
- [Contributing](#contributing)
- [License](#license)

## 🎯 Overview

The Contact Management System is a modern web application that allows users to efficiently manage their contacts. Built with Spring Boot for the backend and React for the frontend, it provides a seamless experience for creating, viewing, updating, and deleting contacts with advanced features like search, pagination, and import/export capabilities.

## ✨ Features

### Authentication & Authorization
- ✅ User registration with email or phone number
- ✅ Secure JWT-based authentication (Access & Refresh tokens)
- ✅ Token auto-refresh mechanism
- ✅ Password change functionality
- ✅ Secure logout with token revocation

### Contact Management
- ✅ Create, read, update, and delete contacts
- ✅ Paginated contact list (10 per page)
- ✅ Search/filter contacts by first name and last name
- ✅ Case-insensitive and partial match search
- ✅ Multiple email addresses per contact with labels
- ✅ Multiple phone numbers per contact with labels
- ✅ Predefined labels (Work, Personal, Home) + custom labels
- ✅ Contact fields: First Name, Last Name, Title, Emails, Phones

### Import/Export
- ✅ Export contacts to CSV format
- ✅ Export contacts to Excel (XLSX) format
- ✅ Import contacts from CSV files
- ✅ Import contacts from Excel files
- ✅ Bulk contact management

### Additional Features
- ✅ User profile management
- ✅ Responsive design (mobile, tablet, desktop)
- ✅ Toast notifications for user feedback
- ✅ Global exception handling
- ✅ Application logging with SLF4J and Logback
- ✅ Unit testing with JUnit and Mockito
- ✅ Code quality analysis with SonarQube

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA & Hibernate**
- **Spring Security**
- **JWT (JSON Web Tokens)**
- **SQL Server**
- **Apache POI** (Excel processing)
- **Apache Commons CSV**
- **Lombok**
- **SLF4J & Logback** (Logging)
- **JUnit 5 & Mockito** (Testing)
- **Maven** (Build tool)

### Frontend
- **React 18**
- **React Router v6**
- **Tailwind CSS**
- **Axios** (HTTP client)
- **React Hook Form** (Form handling)
- **React Toastify** (Notifications)
- **React Icons**
- **Vite** (Build tool)

### Database
- **Microsoft SQL Server**

### Development Tools
- **Git** (Version control)
- **Postman** (API testing)
- **SonarQube** (Code quality)

## 📸 Screenshots

### Login & Registration

#### Login Page
![Login Page](./images/6.png)
*User-friendly login interface with email/phone support*

#### Registration Page
![Registration Page](./images/8.png)
*Simple registration form with validation*

---

### Contact Management

#### Contacts Dashboard
![Contacts Dashboard](./images/1.png)
*Main dashboard showing all contacts with search and pagination*


#### Search Functionality
![Search Contacts](./images/5.png)
*Real-time search with partial matching*

---

### Contact Operations

#### Create Contact Modal
![Create Contact](./images/3.png)
*Modal form for creating new contacts with multiple emails/phones*

#### Edit Contact Modal
![Edit Contact](./images/10.png)
*Pre-filled form for updating existing contacts*

#### Delete Confirmation
![Delete Confirmation](./images/11.png)
*Safety confirmation modal before deletion*

---

### Import/Export

#### Import/Export Modal
![Import Export](./images/4.png)
*One-stop solution for importing and exporting contacts*


---

### User Profile

#### Profile Page
![Profile Page](./images/2.png)
*User profile with personal information*

#### Change Password Modal
![Change Password](./images/9.png)
*Secure password update functionality*

---


### Additional Features

#### Pagination
![Pagination](./images/7.png)
*Smart pagination for large contact lists*


## 📁 Project Structure

### Backend Structure
```
contact-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/contactmanagement/
│   │   │   ├── config/
│   │   │   │   ├── CorsConfig.java
│   │   │   │   └── OpenApiConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── ContactController.java
│   │   │   │   └── UserController.java
│   │   │   ├── model/
│   │   │   │   ├── entity/
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Contact.java
│   │   │   │   │   ├── ContactEmail.java
│   │   │   │   │   ├── ContactPhone.java
│   │   │   │   │   └── RefreshToken.java
│   │   │   │   └── dto/
│   │   │   │       ├── AuthDTO.java
│   │   │   │       ├── ContactDTO.java
│   │   │   │       └── ApiResponse.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── ContactRepository.java
│   │   │   │   ├── ContactEmailRepository.java
│   │   │   │   ├── ContactPhoneRepository.java
│   │   │   │   └── RefreshTokenRepository.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── ContactService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── RefreshTokenService.java
│   │   │   │   ├── JwtService.java
│   │   │   │   └── ExportImportService.java
│   │   │   ├── security/
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── BadRequestException.java
│   │   │   │   ├── UnauthorizedException.java
│   │   │   │   └── DuplicateResourceException.java
│   │   │   ├── util/
│   │   │   │   ├── ValidationUtil.java
│   │   │   │   └── Constants.java
│   │   │   └── ContactManagementApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── logback-spring.xml
│   └── test/
│       └── java/com/contactmanagement/
│           ├── controller/
│           ├── service/
│           │   ├── AuthServiceTest.java
│           │   └── ContactServiceTest.java
│           └── repository/
├── database/
│   └── database-schema.sql
├── logs/
├── pom.xml
├── .gitignore
└── README.md
```

### Frontend Structure
```
contact-management-frontend/
├── public/
├── src/
│   ├── components/
│   │   ├── ChangePasswordModal.jsx
│   │   ├── ContactCard.jsx
│   │   ├── ContactModal.jsx
│   │   ├── DeleteConfirmModal.jsx
│   │   ├── ImportExportModal.jsx
│   │   ├── Navbar.jsx
│   │   ├── Pagination.jsx
│   │   └── ProtectedRoute.jsx
│   ├── context/
│   │   └── AuthContext.jsx
│   ├── pages/
│   │   ├── Contacts.jsx
│   │   ├── Login.jsx
│   │   ├── Profile.jsx
│   │   └── Register.jsx
│   ├── services/
│   │   └── api.js
│   ├── App.jsx
│   ├── main.jsx
│   └── index.css
├── images/
│   ├── banner.png
│   ├── login.png
│   ├── registration.png
│   ├── contacts-dashboard.png
│   ├── contact-card.png
│   ├── create-contact.png
│   ├── edit-contact.png
│   ├── delete-confirmation.png
│   ├── import-export.png
│   ├── profile.png
│   ├── change-password.png
│   ├── mobile-login.png
│   ├── mobile-contacts.png
│   └── tablet-view.png
├── index.html
├── package.json
├── vite.config.js
├── tailwind.config.js
├── postcss.config.js
├── .gitignore
└── README.md
```


### Backend Setup

1. **Clone the repository**
```bash
git clone <repository-url>
cd contact-management-system
```

2. **Setup SQL Server Database**
```sql
-- Run the database-schema.sql file
-- Located in: database/database-schema.sql
```

3. **Configure Database Connection**
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=contact_management_db;encrypt=true;trustServerCertificate=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

4. **Update JWT Secret** (Optional but recommended for production)
```properties
jwt.secret=your_secret_key_here
```

5. **Build the project**
```bash
mvn clean install
```

6. **Run the application**
```bash
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory**
```bash
cd contact-management-frontend
```

2. **Install dependencies**
```bash
npm install
```

3. **Configure API URL** (if needed)
Edit `src/services/api.js`:
```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

4. **Run development server**
```bash
npm run dev
```

The frontend will start on `http://localhost:3000`

5. **Build for production**
```bash
npm run build
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/auth/register` | Register new user | No |
| POST | `/auth/login` | Login user | No |
| POST | `/auth/refresh-token` | Refresh access token | No |
| POST | `/auth/logout` | Logout user | No |

### User Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/users/profile` | Get current user profile | Yes |
| PUT | `/users/change-password` | Change password | Yes |

### Contact Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/contacts` | Create new contact | Yes |
| GET | `/contacts` | Get all contacts (paginated) | Yes |
| GET | `/contacts/{id}` | Get contact by ID | Yes |
| GET | `/contacts/search?query={query}` | Search contacts | Yes |
| PUT | `/contacts/{id}` | Update contact | Yes |
| DELETE | `/contacts/{id}` | Delete contact | Yes |
| GET | `/contacts/export/csv` | Export to CSV | Yes |
| GET | `/contacts/export/excel` | Export to Excel | Yes |
| POST | `/contacts/import/csv` | Import from CSV | Yes |
| POST | `/contacts/import/excel` | Import from Excel | Yes |

### Example API Requests

#### Register User
```json
POST /auth/register
{
  "emailOrPhone": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Create Contact
```json
POST /contacts
Headers: Authorization: Bearer {access_token}
{
  "firstName": "test",
  "lastName": "2",
  "title": "Software Engineer",
  "emails": [
    {
      "email": "hamza@example.com",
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

## 📖 Usage Guide

### 1. User Registration & Login

**Registration:**
1. Navigate to `/register`
2. Enter your details:
   - First Name (optional)
   - Last Name (optional)
   - Email OR Phone Number (required, must be unique)
   - Password (minimum 6 characters)
3. Click "Sign up"
4. You'll be automatically logged in and redirected to contacts page

**Login:**
1. Navigate to `/login`
2. Enter your email or phone number
3. Enter your password
4. Click "Sign in"
5. You'll be redirected to the contacts dashboard

### 2. Managing Contacts

**Create Contact:**
1. Click the "New Contact" button
2. Fill in the required fields:
   - First Name (required)
   - Last Name (required)
   - Title (optional)
3. Add at least one email with label
4. Add at least one phone with label
5. Click "Create"

**Add Multiple Emails/Phones:**
- Click "Add Email" or "Add Phone" buttons
- Choose from predefined labels (Work, Personal, Home)
- Or type a custom label in the custom field
- Remove unwanted fields by clicking the trash icon

**Search Contacts:**
1. Use the search bar at the top
2. Type the contact's first name or last name
3. Press Enter or click "Search"
4. Results update automatically

**Edit Contact:**
1. Click the "Edit" button on any contact card
2. Modify the fields as needed
3. Add or remove emails/phones
4. Click "Update"

**Delete Contact:**
1. Click the "Delete" button on any contact card
2. Confirm the deletion in the popup modal
3. Contact will be permanently removed

### 3. Import/Export Contacts

**Export Contacts:**
1. Click the "Import/Export" button
2. Choose your format:
   - "Export as CSV" for CSV file
   - "Export as Excel" for XLSX file
3. File will download automatically

**Import Contacts:**
1. Click the "Import/Export" button
2. Select file type (CSV or Excel)
3. Click "Choose File" and select your file
4. File format should be:
   ```
   First Name, Last Name, Title, Emails, Phones
   John, Doe, Developer, "john@work.com (Work)", "123-456-7890 (Work)"
   ```
5. Click "Import Contacts"
6. Success message will show number of imported contacts

### 4. Profile Management

**View Profile:**
1. Click on your avatar in the top-right corner
2. Select "Profile"
3. View your personal information

**Change Password:**
1. Click on your avatar
2. Select "Change Password"
3. Enter your current password
4. Enter your new password (minimum 6 characters)
5. Click "Change Password"
6. You'll need to log in again with the new password

**Logout:**
1. Click on your avatar
2. Select "Logout"
3. You'll be redirected to the login page

## 🧪 Testing

### Backend Testing

**Run all tests:**
```bash
mvn test
```

**Run tests with coverage:**
```bash
mvn clean test jacoco:report
```

View coverage report: `target/site/jacoco/index.html`

**Run specific test class:**
```bash
mvn test -Dtest=AuthServiceTest
```

### Frontend Testing

**Manual Testing Checklist:**
- [ ] User can register with email
- [ ] User can register with phone
- [ ] User can login
- [ ] User can create contact
- [ ] User can edit contact
- [ ] User can delete contact
- [ ] Search works correctly
- [ ] Pagination works
- [ ] Export to CSV works
- [ ] Export to Excel works
- [ ] Import from CSV works
- [ ] Import from Excel works
- [ ] Change password works
- [ ] Logout works
- [ ] Responsive on mobile
- [ ] Responsive on tablet

### API Testing with Postman

Import the Postman collection provided in the repository:
```
postman/Contact-Management-API.postman_collection.json
```

**Test Flow:**
1. Register User → Auto-saves tokens
2. Login → Verify authentication
3. Create Contact → Test CRUD
4. Search Contacts → Test search
5. Export/Import → Test file operations
6. Change Password → Test security
7. Logout → Clean session

### SonarQube Analysis

1. **Start SonarQube:**
```bash
docker run -d --name sonarqube -p 9000:9000 sonarqube:latest
```

2. **Run analysis:**
```bash
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=contact-management-system \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=your_token
```

3. **View results:** http://localhost:9000

## 🌐 Deployment

### Backend Deployment

**Option 1: JAR File**
```bash
# Build JAR
mvn clean package

# Run JAR
java -jar target/contact-management-system-1.0.0.jar
```

**Option 2: Docker**
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

```bash
docker build -t contact-management-backend .
docker run -p 8080:8080 contact-management-backend
```

### Frontend Deployment

**Build for production:**
```bash
npm run build
```

### Environment Variables

**Backend (application.properties):**
- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `jwt.secret`
- `cors.allowed-origins`

**Frontend (.env):**
```
VITE_API_URL=https://your-api-url.com/api
```


## 📊 Performance

- **Backend Response Time:** < 200ms
- **Frontend Load Time:** < 2s
- **Database Queries:** Optimized with indexes
- **Pagination:** Efficient large dataset handling
- **File Upload:** Supports files up to 10MB

## 🔒 Security

- JWT-based authentication
- BCrypt password encryption
- CORS configuration
- SQL injection prevention
- XSS protection
- Token expiration and refresh
- Secure password reset
- Input validation and sanitization

---

**Made with ❤️**

*Star ⭐ this repo if you find it helpful!*