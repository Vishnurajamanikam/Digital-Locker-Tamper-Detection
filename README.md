# 🔐 Digital Identity Locker with Tamper Detection

A secure web-based application that allows users to upload, store, and manage digital identity documents. The system uses **SHA-256 cryptographic hashing** to detect any unauthorized modifications to stored files.

---

## 📋 Table of Contents

- [Description](#description)
- [Features](#features)
- [Technologies Used](#technologies-used)
- [System Workflow](#system-workflow)
- [How Tamper Detection Works](#how-tamper-detection-works)
- [Tamper Detection Demo](#tamper-detection-demo)
- [Project Structure](#project-structure)
- [Setup and Installation](#setup-and-installation)
- [Default Admin Credentials](#default-admin-credentials)
- [Important Notes](#important-notes)

---

## 📄 Description

**Digital Identity Locker with Tamper Detection** is a full-stack web application built using Java Spring Boot (backend) and HTML/CSS/JavaScript (frontend). It provides a secure personal document locker where users can upload and manage identity documents such as Aadhar cards, passports, driving licences, and other PDFs or images.

Every uploaded document is protected by a **SHA-256 cryptographic hash**. When a document is accessed (viewed, downloaded, or verified), the system recalculates the hash and compares it with the stored hash. Any mismatch triggers a **Tampering Detected** alert, ensuring full data integrity.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔐 User Registration & Login | Secure account creation and session-based authentication |
| 📤 Document Upload | Upload PDF, JPG, and PNG identity documents |
| 🔍 Tamper Detection | SHA-256 hash comparison on every file access |
| 👁️ View Documents | Inline document viewer in the browser |
| ⬇️ Download Documents | Secure document download |
| ✏️ Edit / Replace Documents | Replace a document and regenerate its hash |
| 🗑️ Delete Documents | Remove documents from the locker |
| 🛡️ Admin Panel | Admin can view all users and all uploaded documents |
| ⚠️ Tampered Alerts | Admin panel shows all documents flagged as tampered |

---

## 🛠️ Technologies Used

### Frontend
- **HTML5** — Structure and layout
- **CSS3** — Custom styling with modern design (dark theme, glassmorphism, animations)
- **JavaScript (Vanilla)** — Dynamic UI, API calls, tamper detection display

### Backend
- **Java 17+** — Core programming language
- **Spring Boot 3** — REST API framework
- **Spring Session** — Session-based access control
- **Spring Security (BCrypt)** — Password hashing
- **Spring Data JPA** — Database ORM
- **MessageDigest (SHA-256)** — Cryptographic hashing for tamper detection

### Database
- **MySQL** — Relational database for users and document metadata

---

## 🔄 System Workflow

### 👤 User Flow

```
1. User registers → (Name, Email, Password)
2. User logs in → Session is created
3. User uploads document (PDF / JPG / PNG)
4. System generates SHA-256 hash → Stores hash in database
5. User can view, download, verify, or delete documents
6. On every access → Hash is recalculated and compared
7. Result: ✔ Secure  OR  ⚠ Tampering Detected
```

### 🛡️ Admin Flow

```
1. Admin logs in with admin credentials
2. Admin views all registered users
3. Admin views all uploaded documents across all users
4. Admin sees tampered document alerts
5. Admin can view any document inline
```

---

## 🔐 How Tamper Detection Works

```
┌─────────────────────────────────────────────────────────┐
│                   TAMPER DETECTION FLOW                 │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  Step 1: User uploads document                          │
│          ↓                                              │
│  Step 2: System reads file → generates SHA-256 hash     │
│          ↓                                              │
│  Step 3: Hash stored in database alongside metadata     │
│                                                         │
│  ────────────────────────────────────────────────────   │
│                                                         │
│  Step 4: User accesses document (View / Download)       │
│          ↓                                              │
│  Step 5: System re-reads file → recalculates SHA-256    │
│          ↓                                              │
│  Step 6: Compare current hash vs stored hash            │
│          ↓                                              │
│  ┌───────────────┐        ┌────────────────────────┐    │
│  │  Hash Matches │        │   Hash Mismatch        │    │
│  │  ✔ SECURE     │        │   ⚠ TAMPERING DETECTED │    │
│  └───────────────┘        └────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

---

## 🧪 Tamper Detection Demo (How to Test)

### Method 1 — Modify File Content

1. Upload any document (PDF or image) from the dashboard
2. Navigate to the uploads folder on the server:
   ```
   d:\DigitalLocker\uploads\<userId>\
   ```
3. Open the uploaded file in any text editor or hex editor and modify its content
4. Save the file
5. Go back to the dashboard and click **View** or **Verify** on that document
6. **Result → ⚠ Tampering Detected**

### Method 2 — Replace File with Another

1. Upload a document from the dashboard
2. Go to the uploads folder:
   ```
   d:\DigitalLocker\uploads\<userId>\
   ```
3. Replace the uploaded file with a completely different file (using the same filename)
4. Open the document from the dashboard
5. **Result → ⚠ Tampering Detected**

### Method 3 — Verify Button (Manual Check)

1. Upload a document
2. Click the **Verify** button on the document row
3. The system runs the hash comparison immediately
4. If the file is untouched → **✔ Document Secure**
5. If the file was modified → **⚠ Tampering Detected**

---

## 📁 Project Structure

```
DigitalLocker/
├── src/
│   ├── main/
│   │   ├── java/com/digitallocker/
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java        ← Registration, Login, Logout
│   │   │   │   ├── DocumentController.java    ← Upload, View, Download, Verify, Delete
│   │   │   │   ├── AdminController.java       ← Admin Panel APIs
│   │   │   │   └── PageController.java        ← Static page routing
│   │   │   ├── model/
│   │   │   │   ├── User.java                  ← User entity
│   │   │   │   └── Document.java              ← Document entity (with hash)
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── DocumentRepository.java
│   │   │   ├── service/
│   │   │   │   ├── UserService.java           ← User business logic
│   │   │   │   └── DocumentService.java       ← SHA-256 hashing & tamper detection
│   │   │   └── config/
│   │   │       └── SecurityConfig.java        ← Spring Security config
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── index.html                 ← Landing page
│   │       │   ├── login.html                 ← Login page
│   │       │   ├── register.html              ← Registration page
│   │       │   ├── dashboard.html             ← User document dashboard
│   │       │   ├── admin.html                 ← Admin panel
│   │       │   ├── css/style.css              ← Global stylesheet
│   │       │   └── js/app.js                  ← Shared JavaScript utilities
│   │       └── application.properties         ← DB config, upload path
├── uploads/                                   ← Uploaded files stored here
├── pom.xml
└── README.md
```

---

## ⚙️ Setup and Installation

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/digital-identity-locker.git
cd digital-identity-locker
```

### 2. Configure the Database

Create a MySQL database:

```sql
CREATE DATABASE digital_locker;
```

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/digital_locker
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
file.upload-dir=uploads
```

### 3. Build and Run

```bash
mvn spring-boot:run
```

The application will start at: **http://localhost:8080**

---

## 🔑 Default Admin Credentials

| Field    | Value                        |
|----------|------------------------------|
| Email    | `admin@digitallocker.com`    |
| Password | `admin123`                   |

> The admin account is created automatically on first startup.

---

## ⚠️ Important Notes

- **SHA-256 hash values are never shown to users** — they are used internally for security verification only.
- The hash is generated at upload time and stored securely in the database.
- Any direct modification of the physical file (outside the system) will be detected on the next access.
- Files are stored on disk under the `uploads/` directory organized by user ID.
- The system supports **PDF, JPG, and PNG** file formats up to **10MB** per file.
- Session-based authentication ensures only logged-in users can access their documents.

---

## 📸 Key Pages

| Page | URL | Description |
|------|-----|-------------|
| Home | `/` | Landing page with feature overview |
| Login | `/login.html` | User login |
| Register | `/register.html` | New user registration |
| Dashboard | `/dashboard.html` | Document management |
| Admin Panel | `/admin.html` | Admin dashboard |

---

## 🎓 Project Info

> **MCA Final Year Project**
> **Digital Identity Locker with Tamper Detection**
> © 2026 — All rights reserved.
