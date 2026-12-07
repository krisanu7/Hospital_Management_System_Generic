# Hospital Management System (HMS)

A console-based Hospital Management System written in Java. It provides basic CRUD operations for patient and doctor records using the MVC (Model-View-Controller) pattern and stores data in JSON files.

## Features

- Manage patient records
  - Add a patient
  - View all patients
  - Search for a patient by ID
  - Update patient details
  - Delete a patient
- Manage doctor records
  - Add a doctor
  - View all doctors
  - Search for a doctor by ID
  - Update doctor details
  - Delete a doctor
- Automatic JSON file and directory creation
- Duplicate ID detection
- Record-not-found and input validation
- Persistent data storage

## Technologies

- Java
- Gson 2.13.2
- JSON file storage
- Console-based interface
- MVC architecture

## Requirements

- Java JDK 8 or later
- The included Gson JAR:
  - `lib/gson-2.13.2.jar`

Check the Java installation with:

```powershell
java -version
javac -version
```

## Project Structure

```text
HMS_MVC/
├── data/
│   ├── doctors.json
│   └── patients.json
├── lib/
│   └── gson-2.13.2.jar
├── src/
│   └── hospital/
│       ├── Main.java
│       ├── controller/
│       │   └── HospitalController.java
│       ├── exceptions/
│       │   ├── DuplicateRecordException.java
│       │   └── RecordNotFoundException.java
│       ├── interfaces/
│       │   └── IRepository.java
│       ├── model/
│       │   ├── Doctor.java
│       │   ├── Patient.java
│       │   └── Person.java
│       ├── repository/
│       │   ├── DoctorRepository.java
│       │   ├── JsonRepository.java
│       │   └── PatientRepository.java
│       └── view/
│           └── ConsoleView.java
├── .gitignore
└── README.md
```

## How It Works

The application follows the MVC pattern:

- **Model:** `Person`, `Patient`, and `Doctor` represent hospital records.
- **View:** `ConsoleView` displays menus and handles console input.
- **Controller:** `HospitalController` connects the view to repositories.
- **Repository:** `JsonRepository` performs generic JSON operations.
- **Interface:** `IRepository` defines CRUD operations.

The repositories load and save JSON records on every operation. The application is started from [src/hospital/Main.java](src/hospital/Main.java), which initializes the repositories and console view.

> Run the application from the project root directory. It uses the relative paths `data/patients.json` and `data/doctors.json`.

## Build and Run

Open a terminal in the project root directory (`HMS_MVC`).

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -cp "lib/gson-2.13.2.jar" -d out (Get-ChildItem -Recurse -Path src -Filter *.java).FullName
java -cp "out;lib/gson-2.13.2.jar" hospital.Main
```

### Windows Command Prompt

```bat
if not exist out mkdir out
javac -cp "lib/gson-2.13.2.jar" -d out src\hospital\Main.java src\hospital\controller\*.java src\hospital\exceptions\*.java src\hospital\interfaces\*.java src\hospital\model\*.java src\hospital\repository\*.java src\hospital\view\*.java
java -cp "out;lib/gson-2.13.2.jar" hospital.Main
```

### Linux/macOS

```bash
mkdir -p out
javac -cp "lib/gson-2.13.2.jar" -d out $(find src -name "*.java")
java -cp "out:lib/gson-2.13.2.jar" hospital.Main
```

## Using the Application

At startup, the main menu provides two areas:

```text
==== HOSPITAL MANAGEMENT SYSTEM ====
1. Patient Management
2. Doctor Management
0. Exit
```

Both management menus support:

```text
1. Add
2. View all
3. Search by ID
4. Update
5. Delete
0. Back
```

### Patient Fields

| Field | Validation |
| --- | --- |
| ID | Integer and unique within patient records |
| Name | Cannot be blank |
| Age | Between 0 and 120 |
| Phone | Exactly 10 digits |
| Ailment | Cannot be blank |
| Blood group | `A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, or `O-` |

### Doctor Fields

| Field | Validation |
| --- | --- |
| ID | Integer and unique within doctor records |
| Name | Cannot be blank |
| Age | Between 0 and 120 |
| Phone | Exactly 10 digits |
| Specialization | Cannot be blank |
| Room | Cannot be blank |

## JSON Data

Patient records are stored in [data/patients.json](data/patients.json):

```json
[
  {
    "ailment": "fever",
    "bloodGroup": "B+",
    "id": 101,
    "name": "John Doe",
    "age": 30,
    "phone": "9876543210"
  }
]
```

Doctor records are stored in [data/doctors.json](data/doctors.json):

```json
[
  {
    "specialization": "Cardiology",
    "roomNumber": "12",
    "id": 201,
    "name": "Jane Smith",
    "age": 42,
    "phone": "9123456780"
  }
]
```

The repositories automatically create missing JSON files as `[]`. Keep valid JSON formatting when editing these files manually.

## Error Handling

The application returns readable messages for:

- Duplicate IDs
- Missing patient or doctor IDs
- Invalid integers
- Blank text fields
- Invalid ages
- Invalid 10-digit phone numbers
- Invalid blood groups

## Future Improvements

Possible enhancements include:

- Appointment and billing management
- Database integration
- Login and role-based access
- Search by name or specialization
- Improved numeric and menu input handling
- Automated unit tests
- A graphical or web interface
- Maven or Gradle build configuration

## License

No license has been specified for this project. Add a license file before distributing or publishing the project.
