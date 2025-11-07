-- Contact Management System Database Schema
-- SQL Server Script

-- Create Database
CREATE DATABASE contact_management_db;
GO

USE contact_management_db;
GO

-- Users Table
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    email VARCHAR(255) UNIQUE NULL,
    phone_number VARCHAR(50) UNIQUE NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    is_active BIT DEFAULT 1,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT chk_user_identifier CHECK (email IS NOT NULL OR phone_number IS NOT NULL)
);
GO

-- Contacts Table
CREATE TABLE contacts (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    title VARCHAR(100),
    user_id BIGINT NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT fk_contact_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
GO

-- Contact Emails Table
CREATE TABLE contact_emails (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    label VARCHAR(50) NOT NULL,
    contact_id BIGINT NOT NULL,
    CONSTRAINT fk_email_contact FOREIGN KEY (contact_id) REFERENCES contacts(id) ON DELETE CASCADE
);
GO

-- Contact Phones Table
CREATE TABLE contact_phones (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    phone_number VARCHAR(50) NOT NULL,
    label VARCHAR(50) NOT NULL,
    contact_id BIGINT NOT NULL,
    CONSTRAINT fk_phone_contact FOREIGN KEY (contact_id) REFERENCES contacts(id) ON DELETE CASCADE
);
GO

-- Refresh Tokens Table
CREATE TABLE refresh_tokens (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    token VARCHAR(500) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    expiry_date DATETIME2 NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    is_revoked BIT DEFAULT 0,
    CONSTRAINT fk_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
GO

-- Create Indexes for Performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone_number);
CREATE INDEX idx_contacts_user_id ON contacts(user_id);
CREATE INDEX idx_contacts_first_name ON contacts(first_name);
CREATE INDEX idx_contacts_last_name ON contacts(last_name);
CREATE INDEX idx_contact_emails_contact_id ON contact_emails(contact_id);
CREATE INDEX idx_contact_phones_contact_id ON contact_phones(contact_id);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
GO

-- Insert Sample Data (Optional for testing)
-- Note: Password is 'password123' encrypted with BCrypt
INSERT INTO users (email, password, first_name, last_name, is_active)
VALUES ('admin@example.com', '$2a$10$XvjZ5F5zDzGrQfk9vvZxSeu2IB8hZKLz9xvLPjYQfJKfJx8x8x8x8', 'Admin', 'User', 1);
GO

-- Get the user ID
DECLARE @userId BIGINT = (SELECT id FROM users WHERE email = 'admin@example.com');

-- Insert sample contacts
INSERT INTO contacts (first_name, last_name, title, user_id)
VALUES
    ('John', 'Doe', 'Software Engineer', @userId),
    ('Jane', 'Smith', 'Product Manager', @userId),
    ('Bob', 'Johnson', 'Designer', @userId);
GO

-- Get contact IDs
DECLARE @contact1 BIGINT = (SELECT TOP 1 id FROM contacts WHERE first_name = 'John' AND last_name = 'Doe');
DECLARE @contact2 BIGINT = (SELECT TOP 1 id FROM contacts WHERE first_name = 'Jane' AND last_name = 'Smith');
DECLARE @contact3 BIGINT = (SELECT TOP 1 id FROM contacts WHERE first_name = 'Bob' AND last_name = 'Johnson');

-- Insert sample emails
INSERT INTO contact_emails (email, label, contact_id)
VALUES
    ('john.doe@example.com', 'Work', @contact1),
    ('john.personal@example.com', 'Personal', @contact1),
    ('jane.smith@example.com', 'Work', @contact2),
    ('bob.johnson@example.com', 'Work', @contact3);
GO

-- Insert sample phones
INSERT INTO contact_phones (phone_number, label, contact_id)
VALUES
    ('555-0101', 'Work', @contact1),
    ('555-0102', 'Home', @contact1),
    ('555-0201', 'Work', @contact2),
    ('555-0301', 'Personal', @contact3);
GO

PRINT 'Database schema created successfully!';
PRINT 'Sample data inserted for testing.';
GO