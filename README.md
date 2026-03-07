# StudentManagementSystem_Project
java and MySQL project
# Student Management System
**Author:** Thando Cebo Melusi Ngcobo  
**Stack:** Java 17 · MySQL 8 · JDBC · Maven

A command-line student record system that manages students, courses, enrolments, and grades using a MySQL database backend.

---

## Architecture

```
com.studentms
├── Main.java                   ← Entry point
├── db/
│   └── DatabaseConnection.java ← Singleton pattern (DB connection)
├── model/
│   ├── Student.java            ← Data models (MVC Model layer)
│   ├── Course.java
│   └── Enrolment.java
├── dao/
│   ├── StudentDAO.java         ← Raw SQL / JDBC (Data Access layer)
│   ├── CourseDAO.java
│   └── EnrolmentDAO.java       ← Complex multi-table JOIN queries
├── service/
│   ├── StudentService.java     ← Business rules / validation
│   ├── CourseService.java
│   └── EnrolmentService.java
└── ui/
    └── ConsoleUI.java          ← Menu-driven console (MVC View+Controller)
```

### Design Patterns Used
- **Singleton** — `DatabaseConnection` ensures a single shared DB connection
- **MVC** — Models, Service (Controller), ConsoleUI (View) are fully separated
- **DAO Pattern** — all SQL is isolated in DAO classes; services never touch raw SQL
- **SOLID Principles** — Single Responsibility per class, Open/Closed for service validation

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 17+ |
| MySQL | 8.0+ |
| Maven | 3.6+ |

---

## Setup

### 1. Set up the database

Open MySQL and run the schema script:

```sql
mysql -u root -p < sql/schema.sql
```

This creates the `student_ms` database, all tables, and some seed data.

### 2. Configure your database credentials

Open `src/main/java/com/studentms/db/DatabaseConnection.java` and update:

```java
private static final String USER     = "root";
private static final String PASSWORD = "";   // ← your MySQL password here
```

### 3. Build and run

```bash
# Option A — Maven (recommended)
mvn compile exec:java

# Option B — Build a runnable JAR
mvn package
java -jar target/student-management-system-1.0.0.jar
```

---

## Features

- **Student CRUD** — Add, view, search, update, delete students
- **Course management** — Add and manage courses with credit values
- **Enrolments** — Enrol students in courses per semester/year
- **Grades** — Record and view marks with auto-calculated grade letters (D/M/P/F)
- **Reports** — Course statistics with average, min, and max grades via SQL aggregation
- **Search** — Full-text search across student names, numbers, and emails

---

## Database Schema

```
students ──< enrolments >── courses
                  │
               grades
```

All foreign keys use `ON DELETE CASCADE` so removing a student cleans up their enrolments and grades automatically.

---

## Grade Scale

| Mark | Letter |
|------|--------|
| 75–100 | D (Distinction) |
| 60–74  | M (Merit) |
| 50–59  | P (Pass) |
| 0–49   | F (Fail) |
