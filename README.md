# Advanced Java Internship

A structured repository for daily assignments, practice modules, and projects completed during the Advanced Java internship.

## Repository Structure

```text
ADV_JAVA_INTERNSHIP/
├── assignments/
│   ├── day-01/
│   └── day-02/
│       └── MyApp_Assignement/
├── projects/
│   └── README.md
├── scripts/
│   └── upload.ps1
├── .gitignore
└── README.md
```

## Daily Assignments

| Day | Topic / Module | Folder | Status |
| --- | --- | --- | --- |
| Day 01 | Setup / Initial Exercises | [assignments/day-01](./assignments/day-01) | Pending upload |
| Day 02 | Jakarta Servlet 6.0 Web App (`MyApp_Assignement`) | [assignments/day-02](./assignments/day-02) | Added |

## Projects

| Project | Description | Folder | Status |
| --- | --- | --- | --- |
| Library Management System | Internship project | [projects](./projects) | Ready to move in |

## How to Upload Daily Work

### Option 1: Using the helper script (PowerShell)
```powershell
.\scripts\upload.ps1 -Message "Day 03: JDBC / JSP assignment"
```

### Option 2: Standard Git commands
```powershell
git add .
git commit -m "Day 03: Add assignment"
git push
```

## Adding a New Day or Project
1. Create a new folder under `assignments/day-XX/` (or `projects/<project-name>/`).
2. Add your source files (`pom.xml`, `src/`, and an optional `README.md`).
3. Update the tables above in this `README.md`.
4. Commit and push your changes.
