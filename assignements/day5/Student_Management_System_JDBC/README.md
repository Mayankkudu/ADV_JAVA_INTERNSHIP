# Student Management System using JDBC

Day 5 Advanced Java internship mini project.

## Setup (Windows PowerShell)

1. Execute `database.sql` in MySQL Workbench. It creates a separate database and does not drop, alter or populate the existing `studentdb` database.
2. Place `DBConnection.java`, `StudentDB.java`, and `database.sql` in your mini project folder. Keep your existing `lib/mysql-connector-j-26.10.0.jar` there. The driver is not bundled in this ZIP.
3. Open PowerShell in that project folder. Compile and run:

```powershell
javac -cp ".;lib/*" -d . DBConnection.java StudentDB.java
java -cp ".;lib/*" StudentDB
```

The program asks for the MySQL password if the `STUDENT_DB_PASSWORD` environment variable is absent. In a terminal with no Java Console, password input is visible. To use a hidden PowerShell prompt instead:

```powershell
$securePassword = Read-Host "Enter MySQL password" -AsSecureString
$env:STUDENT_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
java -cp ".;lib/*" StudentDB
```

If an incorrect environment password was set, remove it with `Remove-Item Env:STUDENT_DB_PASSWORD -ErrorAction SilentlyContinue` and restart the program.

A standalone test is available with `java -cp ".;lib/*" DBConnection`.

## Features

1. Add student (auto-generated ID)
2. View all students (dynamic column headers)
3. Search by ID or partial name
4. Update all editable details by ID
5. Delete by ID with confirmation
6. Display metadata
7. Exit

All SQL resources use try-with-resources. User values are bound using PreparedStatement. Name/course/email are required by the Java input validation; age must be positive and marks are assumed to be out of 100. The SQL schema follows the internship notes apart from the separate database name. This is a local learning project using the existing root account; use a dedicated least-privilege account for production.

## Verification

Compiled with JDK 21. Actual MySQL execution must be tested on your own computer. Example test sequence: add Rahul, view all, search Rahul, update his marks, display metadata, delete with confirmation, exit.
