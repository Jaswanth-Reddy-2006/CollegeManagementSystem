# College Management System

Simple console-based College Management System written in Java with flat text-file storage.

## Layout

```
CollegeManagementSystem/
├── src/
│   ├── Main.java     entry point, staff & student portals
│   ├── Admin.java    admin login + student, fee, marks, staff menus
│   ├── Store.java    file load/save, input & validation helpers
│   └── Models.java   Student, Payment, Marks, Staff, Salary classes
├── data/             text files (all existing records preserved)
└── out/              compiled .class files
```

## Build & Run

From `CollegeManagementSystem/`:

```powershell
javac -d out src\*.java
java -cp out Main
```

## Sample Logins

- **Admin**: `admin` / `admin123`
- **Staff**: `6` / `6` or `1` / `1` (default password is employee ID)
- **Student**: `567` / `sree`, `114` / `qwer`, or `72` / `Ravi123`
