# Contact Management System - React Frontend

A modern, responsive contact management application built with React, Tailwind CSS, and integrated with Spring Boot backend.

## Features

✅ **User Authentication**
- User registration with email or phone number
- Secure login with JWT tokens
- Auto token refresh
- Password change functionality

✅ **Contact Management**
- Create, read, update, and delete contacts
- Search contacts by name (case-insensitive, partial match)
- Pagination (10 contacts per page)
- Multiple emails and phones per contact with labels
- Custom or predefined labels (Work, Personal, Home)

✅ **Import/Export**
- Export contacts to CSV or Excel
- Import contacts from CSV or Excel files

✅ **Modern UI/UX**
- Responsive design (mobile, tablet, desktop)
- Beautiful gradient designs
- Smooth animations and transitions
- Toast notifications for user feedback
- Loading states and error handling

## Tech Stack

- **React 18** - UI library
- **React Router v6** - Routing
- **Tailwind CSS** - Styling
- **Axios** - HTTP client
- **React Hook Form** - Form handling
- **React Toastify** - Notifications
- **React Icons** - Icon library
- **Vite** - Build tool

## Project Structure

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
├── index.html
├── package.json
├── vite.config.js
├── tailwind.config.js
├── postcss.config.js
└── README.md
```

## Installation & Setup

### Prerequisites
- Node.js 16+ and npm/yarn
- Spring Boot backend running on `http://localhost:8080`

### Installation Steps

1. **Clone the repository**
```bash
cd contact-management-frontend
```

2. **Install dependencies**
```bash
npm install
```

3. **Update API URL** (if needed)
   - Open `src/services/api.js`
   - Update `API_BASE_URL` if your backend is on a different port

4. **Run the development server**
```bash
npm run dev
```

The application will start on `http://localhost:3000`

5. **Build for production**
```bash
npm run build
```

## Environment Configuration

The app connects to the backend at `http://localhost:8080/api` by default.

To change this, update the `API_BASE_URL` in `src/services/api.js`:
```javascript
const API_BASE_URL = 'http://your-backend-url/api';
```

## Usage Guide

### 1. Registration
- Navigate to `/register`
- Fill in your details (first name, last name optional)
- Enter email OR phone number (both are unique identifiers)
- Create a password (minimum 6 characters)
- Click "Sign up"

### 2. Login
- Navigate to `/login`
- Enter your email or phone number
- Enter your password
- Click "Sign in"

### 3. Managing Contacts

**Create Contact:**
- Click "New Contact" button
- Fill in first name, last name, title
- Add emails with labels (can add multiple)
- Add phone numbers with labels (can add multiple)
- Click "Create"

**Search Contacts:**
- Use the search bar to find contacts by name
- Search is case-insensitive and supports partial matches

**Edit Contact:**
- Click "Edit" button on contact card
- Modify fields as needed
- Click "Update"

**Delete Contact:**
- Click "Delete" button on contact card
- Confirm deletion in the modal

### 4. Import/Export

**Export:**
- Click "Import/Export" button
- Choose "Export as CSV" or "Export as Excel"
- File will download automatically

**Import:**
- Click "Import/Export" button
- Select file type (CSV or Excel)
- Choose file from your computer
- Click "Import Contacts"

**File Format:**
```
First Name, Last Name, Title, Emails, Phones
John, Doe, Developer, "john@example.com (Work); john.personal@example.com (Personal)", "123-456-7890 (Work); 098-765-4321 (Home)"
```

### 5. Profile Management
- Click on your profile avatar in the navbar
- View your profile information
- Change password
- Logout

## Features in Detail

### Authentication
- JWT-based authentication with access and refresh tokens
- Access token expires in 24 hours
- Automatic token refresh when expired
- Secure logout with token revocation

### Contact Labels
- **Predefined Labels:** Work, Personal, Home
- **Custom Labels:** Users can add custom labels
- Each email/phone can have its own label

### Pagination
- 10 contacts per page
- Smart pagination with page numbers
- Next/Previous navigation
- Jump to first/last page

### Search
- Real-time search as you type
- Case-insensitive matching
- Partial name matching
- Search by first name or last name

### Responsive Design
- Mobile-first approach
- Tablet and desktop optimized
- Touch-friendly interfaces
- Adaptive layouts

## API Integration

All API calls are handled through `src/services/api.js`:

```javascript
// Authentication
authAPI.register(data)
authAPI.login(data)
authAPI.logout(refreshToken)
authAPI.refreshToken(refreshToken)

// User
userAPI.getProfile()
userAPI.changePassword(data)

// Contacts
contactAPI.getAll(page, size)
contactAPI.getById(id)
contactAPI.search(query, page, size)
contactAPI.create(data)
contactAPI.update(id, data)
contactAPI.delete(id)
contactAPI.exportCSV()
contactAPI.exportExcel()
contactAPI.importCSV(file)
contactAPI.importExcel(file)
```

## Troubleshooting

### Backend Connection Issues
- Ensure Spring Boot backend is running on port 8080
- Check CORS configuration in backend
- Verify API_BASE_URL in `src/services/api.js`

### Build Errors
```bash
# Clear node modules and reinstall
rm -rf node_modules package-lock.json
npm install

# Clear cache
npm cache clean --force
```

### Token Issues
- Clear browser localStorage
- Log out and log in again
- Check token expiration settings in backend
