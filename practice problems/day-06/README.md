# Day 6 Phase 7 — Student DAO
Extract the files into practice problems/day-06/DAO-Pattern. Keep the existing JDBC JAR in day-06/lib. Execute schema.sql in MySQL Workbench, then open PowerShell in DAO-Pattern.

```powershell
javac -cp ".;../lib/*" -d . Student.java DBConnection.java StudentDAO.java Main.java
if ($LASTEXITCODE -eq 0) { java -cp ".;../lib/*" Main }
```

The existing STUDENT_DB_PASSWORD environment variable is optional. Otherwise enter the password when prompted; the Scanner fallback is visible. No driver or credentials are bundled. The separate dao_students table preserves prior tables. Marks are assumed to be out of 100. This is a local educational example, using a single connection with default auto-commit. Live database testing is required on your computer.
