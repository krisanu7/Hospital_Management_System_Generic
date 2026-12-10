# Hospital Management System (Java + MySQL)

A console-based Hospital Management System built with **Java**,
**JDBC**, and **MySQL**. The application allows users to manage patient
and doctor records through a menu-driven interface.

## Table of Contents

-   [Project Overview](#project-overview)
-   [Features](#features)
-   [Technology Stack](#technology-stack)
-   [Project Architecture](#project-architecture)
-   [Folder Structure](#folder-structure)
-   [Database Setup](#database-setup)
-   [Configure Database Credentials](#configure-database-credentials)
-   [Add MySQL Connector](#add-mysql-connector)
-   [Compile and Run](#compile-and-run)
-   [How to Use](#how-to-use)
-   [How the Project Works](#how-the-project-works)
-   [OOP and Java Concepts Used](#oop-and-java-concepts-used)
-   [Common Errors and Solutions](#common-errors-and-solutions)
-   [Future Improvements](#future-improvements)

------------------------------------------------------------------------

## Project Overview

The Hospital Management System is a Java application for storing and
managing basic hospital records. It provides separate sections for
**Patient Management** and **Doctor Management**.

The application follows a layered structure inspired by the MVC pattern:

1.  **View** -- displays menus and accepts user input.
2.  **Controller** -- receives requests from the view and coordinates
    operations.
3.  **Repository** -- performs database operations.
4.  **Model** -- represents patients, doctors, and their common person
    details.
5.  **Database** -- MySQL stores records permanently.

Unlike an in-memory application, records saved in MySQL remain available
after the program is closed.

## Features

### Patient Management

-   Add a patient.
-   View all patients.
-   Search for a patient by ID.
-   Update patient information.
-   Delete a patient.

Patient information includes:

-   ID
-   Name
-   Age
-   Phone number
-   Ailment
-   Blood group

### Doctor Management

-   Add a doctor.
-   View all doctors.
-   Search for a doctor by ID.
-   Update doctor information.
-   Delete a doctor.

Doctor information includes:

-   ID
-   Name
-   Age
-   Phone number
-   Specialization
-   Room number

### Other features

-   Menu-driven command-line interface.
-   MySQL database persistence through JDBC.
-   Prepared statements for parameterized SQL queries.
-   Duplicate-ID and record-not-found exception handling.
-   Input validation in the model classes.

## Technology Stack

  -----------------------------------------------------------------------
  Technology                          Purpose
  ----------------------------------- -----------------------------------
  Java (Java 17 or later recommended) Application programming language

  JDBC                                Connects Java to MySQL

  MySQL                               Relational database

  MySQL Connector/J                   JDBC driver

  VS Code / IntelliJ IDEA / Eclipse   Optional development environment

  PowerShell                          Example commands for Windows
  -----------------------------------------------------------------------

## Project Architecture

The application separates responsibilities across layers:

``` text
User
 |
 v
ConsoleView
(View: menus and input/output)
 |
 v
HospitalController
(Controller: coordinates operations)
 |
 +--------------------+
 |                    |
 v                    v
PatientRepository   DoctorRepository
(Repository layer: JDBC CRUD operations)
 |                    |
 +----------+---------+
            |
            v
     DatabaseConnection
            |
            v
       MySQL Database
```

The model classes (`Person`, `Patient`, and `Doctor`) represent the data
passed between these layers.

## Folder Structure

The source layout is expected to look like this:

``` text
HMS_MVC/
│
├── src/
│   └── hospital/
│       ├── Main.java
│       │
│       ├── controller/
│       │   └── HospitalController.java
│       │
│       ├── database/
│       │   └── DatabaseConnection.java
│       │
│       ├── exceptions/
│       │   ├── DuplicateRecordException.java
│       │   └── RecordNotFoundException.java
│       │
│       ├── interfaces/
│       │   └── IRepository.java
│       │
│       ├── model/
│       │   ├── Person.java
│       │   ├── Patient.java
│       │   └── Doctor.java
│       │
│       ├── repository/
│       │   ├── PatientRepository.java
│       │   └── DoctorRepository.java
│       │
│       └── view/
│           └── ConsoleView.java
│
├── lib/
│   └── mysql-connector-j-<version>.jar
│
├── out/                 # Compiled .class files (generated)
├── s.txt                # Java source-file list used by javac
├── .env                 # Optional local configuration; not auto-read by Java
├── .env.example         # Safe configuration template; optional
├── .gitignore
└── README.md
```

`out/` is generated during compilation. The exact Connector/J filename
depends on the version downloaded, so use your actual JAR filename in
the commands below.

## Database Setup

### 1. Install and start MySQL

Install MySQL Server and make sure its service is running. Open MySQL
Workbench or the MySQL command-line client and connect to your local
server.

### 2. Create the database and tables

Run the following SQL:

``` sql
CREATE DATABASE IF NOT EXISTS hospital_management;

USE hospital_management;

CREATE TABLE IF NOT EXISTS patients (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    phone VARCHAR(10) NOT NULL,
    ailment VARCHAR(150) NOT NULL,
    blood_group VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS doctors (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    phone VARCHAR(10) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    room_number VARCHAR(20) NOT NULL
);
```

### 3. Verify the database

Run:

``` sql
USE hospital_management;
SHOW TABLES;
SELECT * FROM patients;
SELECT * FROM doctors;
```

You should see the `patients` and `doctors` tables. The `SELECT` queries
may return no rows when the tables are new; that is normal.

## Configure Database Credentials

The `DatabaseConnection.java` class should use the JDBC URL, username,
and password for your MySQL server. For example, when using environment
variables:

``` java
package hospital.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = System.getenv("DB_URL");
    private static final String USERNAME = System.getenv("DB_USERNAME");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (URL == null || USERNAME == null || PASSWORD == null) {
            throw new IllegalStateException(
                "Database environment variables are missing. Set DB_URL, DB_USERNAME and DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
```

Set the environment variables in **the same PowerShell window** in which
you will run the application:

``` powershell
$env:DB_URL="jdbc:mysql://localhost:3306/hospital_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

Replace `YOUR_MYSQL_PASSWORD` with your own MySQL password. Do not put
your real password in this README or commit it to GitHub.

> **Important about `.env`:** Java's `System.getenv()` reads
> operating-system environment variables. It does **not** automatically
> read values from a `.env` file. The PowerShell commands above set
> environment variables for the current PowerShell session. If you
> prefer automatic `.env` file loading, add and configure a dotenv
> library in the project; simply creating `.env` is not enough.

An example `.env.example` file can contain placeholders only:

``` env
DB_URL=jdbc:mysql://localhost:3306/hospital_management
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

Do not commit a real `.env` file containing credentials.

## Add MySQL Connector

Java needs MySQL Connector/J to communicate with MySQL.

1.  Download the **MySQL Connector/J** ZIP archive from the official
    MySQL website.
2.  Extract the ZIP archive.
3.  Copy the Connector/J JAR file into the project's `lib/` directory.
4.  Note the exact JAR filename.

Official download page: <https://dev.mysql.com/downloads/connector/j/>

For example, if the JAR is named `mysql-connector-j-26.10.0.jar`, the
project should contain:

``` text
lib/
└── mysql-connector-j-26.10.0.jar
```

If your downloaded version has a different filename, replace the example
filename in the commands below with your actual filename.

## Compile and Run

The following commands are for **Windows PowerShell**, run from the
project root directory.

### 1. Open the project folder

``` powershell
cd D:\HMS_MVC_java\HMS_MVC
```

### 2. Check `s.txt`

`s.txt` contains the paths of Java source files that `javac` must
compile. It should include every `.java` source file, including
`DatabaseConnection.java`.

Example:

``` text
src\hospital\Main.java
src\hospital\controller\HospitalController.java
src\hospital\database\DatabaseConnection.java
src\hospital\exceptions\DuplicateRecordException.java
src\hospital\exceptions\RecordNotFoundException.java
src\hospital\interfaces\IRepository.java
src\hospital\model\Doctor.java
src\hospital\model\Patient.java
src\hospital\model\Person.java
src\hospital\repository\DoctorRepository.java
src\hospital\repository\PatientRepository.java
src\hospital\view\ConsoleView.java
```

Do not add `.env`, `.env.example`, `README.md`, SQL files, or JAR files
to `s.txt`. It is a list of Java source files for the compiler.

### 3. Set database environment variables

Run these commands in the same PowerShell window. Use your actual MySQL
password:

``` powershell
$env:DB_URL="jdbc:mysql://localhost:3306/hospital_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

### 4. Compile the project

Example using Connector/J version `26.10.0`:

``` powershell
javac -cp "lib/mysql-connector-j-26.10.0.jar" -d out "@s.txt"
```

If your JAR filename differs, update the command accordingly.

### 5. Run the application

``` powershell
java -cp "out;lib/mysql-connector-j-26.10.0.jar" hospital.Main
```

The `-cp` option supplies the compiled classes and MySQL driver to Java.
On Windows, the classpath entries are separated by a semicolon (`;`).

If compilation succeeds but database operations fail, check the database
service, credentials, environment variables, database name, and table
names.

## How to Use

When the application starts, the main menu appears:

``` text
==== HOSPITAL MANAGEMENT SYSTEM ====
1. Patient Management
2. Doctor Management
0. Exit
Choose:
```

### Patient menu

Choose `1` from the main menu:

``` text
-- PATIENT MENU --
1. Add
2. View all
3. Search by ID
4. Update
5. Delete
0. Back
Choose:
```

For example, to add a patient, choose `1` and enter the requested
information:

``` text
ID: 1
Name: Rahul
Age: 23
10-digit phone: 9876543210
Ailment: Fever
Blood group: B+
```

Use the other menu choices to view, search, update, or delete patient
records.

### Doctor menu

Choose `2` from the main menu. Use the doctor menu to add, view, search,
update, or delete doctor records. Enter the requested doctor details,
including specialization and room number.

### Exit

Choose `0` from the main menu to close the application.

The sample names and values above are illustrative. Use appropriate test
data when trying the application.

## How the Project Works

A typical operation follows this sequence:

1.  The user selects an option in `ConsoleView`.
2.  `ConsoleView` reads the input and calls the appropriate method in
    `HospitalController`.
3.  `HospitalController` uses `PatientRepository` or `DoctorRepository`.
4.  The repository obtains a database connection from
    `DatabaseConnection`.
5.  The repository executes a SQL statement using JDBC.
6.  The result is converted into a model object when required and
    returned through the application layers.
7.  The view displays the result or an error message.

### Example: adding a patient

``` text
User
  |
  v
ConsoleView
  |
  v
HospitalController.addPatient(...)
  |
  v
PatientRepository.save(patient)
  |
  v
DatabaseConnection.getConnection()
  |
  v
PreparedStatement -> INSERT INTO patients ...
  |
  v
MySQL patients table
```

The repository uses a `PreparedStatement` and binds values with
parameters (`?`) rather than building SQL by concatenating user input.

## OOP and Java Concepts Used

### 1. Abstraction

`Person` is an abstract class that contains common person information
and defines the abstract method `getRole()`. It provides a shared base
for `Patient` and `Doctor`.

### 2. Inheritance

`Patient` and `Doctor` extend `Person`, so they reuse common properties
and behavior such as ID, name, age, and phone number.

``` text
          Person (abstract)
             /       \
            /         \
       Patient       Doctor
```

### 3. Encapsulation

Model fields are kept private and accessed through methods such as
getters and setters. This protects the object's internal data and allows
validation to be applied.

### 4. Polymorphism

A `Patient` or `Doctor` can be treated as a `Person` where the shared
parent type is suitable. Overridden methods such as `getRole()` provide
class-specific behavior.

### 5. Interfaces

`IRepository<T, ID>` defines common repository operations such as
`save`, `findAll`, `findById`, `update`, and `delete`. Both repositories
implement this contract.

### 6. Generics

The repository interface uses generic types:

``` java
public interface IRepository<T, ID>
```

-   `T` represents the entity type, such as `Patient` or `Doctor`.
-   `ID` represents the identifier type, such as `Integer`.

This allows the same repository contract to be reused for different
model classes with compile-time type safety.

### 7. Optional

`findById()` returns `Optional<T>`. This makes it possible to represent
a search result that may or may not exist without returning `null`.

### 8. Exception handling

The project includes custom exceptions such as
`DuplicateRecordException` and `RecordNotFoundException` to represent
common application errors.

### 9. JDBC and PreparedStatement

JDBC connects Java to MySQL. `PreparedStatement` executes parameterized
SQL statements and helps prevent SQL injection when values are supplied
as parameters.

### 10. Try-with-resources

Database resources such as `Connection`, `PreparedStatement`, and
`ResultSet` should be managed with try-with-resources so they are closed
automatically.

## Common Errors and Solutions

  ------------------------------------------------------------------------------------------------------
  Error / Symptom                                        Possible cause          What to check
  ------------------------------------------------------ ----------------------- -----------------------
  `Access denied for user`                               Incorrect username or   Check `DB_USERNAME`,
                                                         password, or            `DB_PASSWORD`, and
                                                         insufficient MySQL      MySQL user permissions
                                                         privileges              

  `Unknown database 'hospital_management'`               Database has not been   Run the database
                                                         created or the name is  creation SQL
                                                         incorrect               

  `Table 'hospital_management.patients' doesn't exist`   Required table is       Run the `CREATE TABLE`
                                                         missing or has a        statements and check
                                                         different name          `SHOW TABLES`

  `Communications link failure`                          MySQL server is stopped Start MySQL and verify
                                                         or the host/port is     `localhost:3306`
                                                         incorrect               

  `Database environment variables are missing`           Variables were not set  Set all three `$env:`
                                                         in the current          variables before
                                                         PowerShell session      running Java

  `No suitable driver`                                   Connector/J is missing  Check the JAR file and
                                                         from the runtime        the `java -cp` command
                                                         classpath or JAR path   
                                                         is wrong                

  `Patient ID already exists`                            A patient with that     Choose a different ID
                                                         primary-key ID is       
                                                         already stored          

  `Patient ID ... was not found`                         The requested ID does   Check the ID using the
                                                         not exist               view/search option

  Compilation cannot find a class                        A source file may be    Add the missing `.java`
                                                         missing from `s.txt`    path and compile again
  ------------------------------------------------------------------------------------------------------

For database errors, temporarily printing the exception stack trace with
`e.printStackTrace()` inside the relevant `catch` block can reveal the
underlying JDBC error. Do not expose database passwords when sharing
logs.

## Future Improvements

Possible enhancements include:

-   Add appointment scheduling and billing modules.
-   Add patient admission and discharge management.
-   Add authentication and role-based access for administrators,
    doctors, and staff.
-   Add search by patient name and doctor specialization.
-   Add transaction management for operations involving multiple tables.
-   Add automated tests for controller and repository logic.
-   Build a graphical interface or web-based frontend.
-   Add logging and more detailed validation.

## Security Notes

-   Never commit real database passwords or private credentials to
    GitHub.
-   Keep `.env` in `.gitignore` if you use it for local secrets.
-   Remember that `.env` is not automatically loaded by Java; configure
    a dotenv library or use environment variables.
-   Use a database account with only the permissions the application
    needs rather than using an unrestricted administrative account in a
    deployed environment.
-   Do not use real patient information in public test databases or
    repositories.

------------------------------------------------------------------------

## Author

**Krisanu Samanta**

A Java-based academic project demonstrating object-oriented programming,
layered application design, JDBC, and MySQL CRUD operations.
