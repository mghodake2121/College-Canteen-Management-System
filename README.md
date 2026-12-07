# College Canteen Management System

## Project Overview

The College Canteen Management System is a standalone desktop application designed to simplify and automate daily canteen operations. It provides an integrated platform for food management, order processing, billing, inventory tracking, and sales reporting.

## Key Features

- Secure admin login with password hashing
- Interactive dashboard
- Food menu management with CRUD operations
- Order processing and automatic price calculation
- Bill generation and payment management
- Inventory tracking and stock replenishment
- Sales reports and graphical analysis
- CSV report export

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java SE 23 |
| Frontend | Java Swing and AWT |
| Backend | Core Java |
| Database | MySQL |
| Connectivity | JDBC |
| Architecture | DAO Pattern |
| IDE | Visual Studio Code |

## Core Java Concepts

- Object-Oriented Programming
- Classes and Objects
- Constructors
- Inheritance
- Encapsulation
- Polymorphism
- Exception Handling
- Multithreading using SwingWorker
- Collections Framework
- File Handling
- Event Handling

## System Architecture

```text
Java Swing / AWT
       |
Core Java Business Logic
       |
Data Access Object (DAO)
       |
JDBC
       |
MySQL Database
```

## Project Structure

```text
College-Canteen-Management-System/
|
|-- Main.java
|-- Login.java
|-- Dashboard.java
|-- FoodMenu.java
|-- OrderManagement.java
|-- Billing.java
|-- Inventory.java
|-- SalesReport.java
|-- DatabaseConnection.java
|-- ValidationUtil.java
|
|-- lib/
    |-- mysql-connector-j-26.10.0.jar
```

## Database Design

Database Name: `canteen_db`

| Table | Description |
|---|---|
| users | Admin authentication details |
| food_items | Food menu and stock details |
| orders | Customer order records |
| order_items | Individual order items |
| bills | Billing and payment records |
| inventory | Stock transaction history |

## Security Features

- PBKDF2 password hashing
- Random password salting
- PreparedStatement for parameterized SQL queries
- Environment variable-based database password configuration
- Database transaction management using commit and rollback

## Installation and Execution

### Prerequisites

- Java Development Kit (JDK 23)
- MySQL Server
- Visual Studio Code or any Java IDE
- MySQL Connector/J

### Database Configuration

Create the `canteen_db` database and its six required tables in MySQL before running the application.

Configure the MySQL password using PowerShell:

```powershell
$env:CANTEEN_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Enter MySQL Password" -AsSecureString)).Password
```

### Compile the Project

```powershell
javac -encoding UTF-8 -d build -cp ".;lib/*" (Get-ChildItem -Filter *.java).Name
```

### Create the Admin Account

For a new database, create the initial admin account:

```powershell
java -cp "build;lib/*" CreateAdmin
```

### Run the Application

```powershell
java -cp "build;lib/*" Main
```

## Project Highlights

- 10 Java source files
- 6 relational database tables
- 7 functional modules
- Standalone desktop application
- Integrated inventory and billing management

## Application Screenshots

The following screenshots demonstrate the user interface
and functionality of the College Canteen Management System.

![Application Screen 1](Java%20project%20screenshots/Screenshot%202026-12-07%20154414.png)

![Application Screen 2](Java%20project%20screenshots/Screenshot%202026-12-07%20154443.png)

![Application Screen 3](Java%20project%20screenshots/Screenshot%202026-12-07%20154458.png)

![Application Screen 4](Java%20project%20screenshots/Screenshot%202026-12-07%20154515.png)

![Application Screen 5](Java%20project%20screenshots/Screenshot%202026-12-07%20154532.png)

![Application Screen 6](Java%20project%20screenshots/Screenshot%202026-12-07%20154549.png)

![Application Screen 7](Java%20project%20screenshots/Screenshot%202026-12-07%20154605.png)

---
## Future Scope

- QR code-based ordering
- Online payment integration
- Role-based access control
- Automated inventory alerts
- Cloud database integration

## Conclusion

The College Canteen Management System demonstrates the practical implementation of Core Java, GUI programming, database connectivity, and software development concepts to solve real-world canteen management challenges.

## Developer

**Mahesh Ghodke**

Master of Computer Applications (MCA)

GitHub: [mghodake2121](https://github.com/mghodake2121)
