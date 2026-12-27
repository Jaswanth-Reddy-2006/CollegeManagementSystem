import java.nio.file.*;
import java.util.*;

class Admin {
    static void login() {
        if (!Files.exists(Path.of(Store.ADMIN_FILE))) {
            System.out.println("\nNo admin account found. Contact the developer.");
            Store.pause();
            return;
        }
        String user = Store.readToken("Admin ID: ");
        String pass = Store.readPassword("Password: ");
        if (user == null || pass == null || pass.isEmpty()) {
            System.out.println("Invalid input.");
            Store.pause();
            return;
        }
        for (String line : Store.readLines(Store.ADMIN_FILE)) {
            String[] t = line.trim().split("\\s+");
            if (t.length == 2 && t[0].equals(user) && t[1].equals(pass)) {
                home(user);
                return;
            }
        }
        System.out.println("\nInvalid credentials.");
        Store.pause();
    }

    static void home(String name) {
        while (true) {
            Store.clear();
            System.out.println("=== Welcome, " + name + " ===");
            System.out.println("1. Student Management");
            System.out.println("2. Staff Management");
            System.out.println("3. Fee Management");
            System.out.println("4. Marks Details");
            System.out.println("5. Logout");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Enter 1-5."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> studentMenu();
                case 2 -> staffMenu();
                case 3 -> feeMenu();
                case 4 -> marksMenu();
                case 5 -> { return; }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }

    // ---------- Students ----------

    static void studentMenu() {
        Store.loadStudents();
        Store.loadPayments();
        Store.loadMarks();
        while (true) {
            Store.clear();
            System.out.println("--- Student Management ---");
            System.out.println("1. Add Student\n2. Modify Student\n3. Delete Student");
            System.out.println("4. Display All Data\n5. Search Students\n6. Save & Exit\n7. Exit");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Invalid choice."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> addStudent();
                case 2 -> modifyStudent();
                case 3 -> deleteStudent();
                case 4 -> displayStudentsAndPayments();
                case 5 -> searchStudents();
                case 6 -> {
                    Store.saveStudentBundle();
                    System.out.println("Saved.");
                    Store.pause();
                    return;
                }
                case 7 -> {
                    if (Store.dirty) {
                        String ans = Store.readLine("Save unsaved changes? (y/n): ");
                        if (ans.equalsIgnoreCase("y")) Store.saveStudentBundle();
                        else { Store.loadStudents(); Store.loadPayments(); Store.loadMarks(); Store.dirty = false; }
                    }
                    return;
                }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }

    static void addStudent() {
        String name = Store.readToken("Name (letters only): ");
        if (!Store.isAlpha(name)) { System.out.println("Invalid name."); Store.pause(); return; }

        String id = Store.readToken("Student ID: ");
        if (!Store.isAlnum(id)) { System.out.println("ID must be alphanumeric."); Store.pause(); return; }
        if (Store.findStudent(id) != null) { System.out.println("ID '" + id + "' already exists."); Store.pause(); return; }

        String br = Store.readToken("Branch (cse/ece/eee/mech/civil/it/aids/aiml/csbs/chem): ");
        if (!Store.isValidBranch(br)) { System.out.println("Invalid branch."); Store.pause(); return; }

        String pass = Store.readToken("Password: ");
        if (pass == null) { System.out.println("Invalid password."); Store.pause(); return; }

        String contact = Store.readToken("Contact (10 digits): ");
        if (!Store.isPhone(contact)) { System.out.println("Contact must be 10 digits."); Store.pause(); return; }

        Integer year = Store.readInt("Year (1-4): ");
        if (year == null || year < 1 || year > 4) { System.out.println("Year must be 1-4."); Store.pause(); return; }

        Store.students.add(new Models.Student(name, id, br.toLowerCase(), pass, contact, year));
        Store.payments.add(new Models.Payment(id, Store.DEF_BUS, Store.DEF_LIB, Store.DEF_LAB, Store.DEF_EXAM, Store.now(), 0));
        Store.dirty = true;
        System.out.println("\nAdded " + name + " (" + id + "). Use 'Save & Exit' to save.");
        Store.pause();
    }

    static void modifyStudent() {
        String id = Store.readToken("Student ID: ");
        Models.Student s = Store.findStudent(id);
        if (s == null) { System.out.println("Student not found."); Store.pause(); return; }

        while (true) {
            System.out.println("\nCurrent: " + s);
            if (!Store.readLine("Modify? (y/n): ").equalsIgnoreCase("y")) break;

            System.out.println("1.Name  2.ID  3.Branch  4.Password  5.Contact  6.Year");
            Integer f = Store.readInt("Field: ");
            if (f == null) { System.out.println("Invalid choice."); continue; }

            switch (f) {
                case 1 -> {
                    String v = Store.readToken("New name: ");
                    if (Store.isAlpha(v)) { s.name = v; Store.dirty = true; }
                    else System.out.println("Invalid name.");
                }
                case 2 -> {
                    String newId = Store.readToken("New ID: ");
                    if (!Store.isAlnum(newId) || (!newId.equals(s.id) && Store.findStudent(newId) != null)) {
                        System.out.println("Invalid or duplicate ID.");
                    } else {
                        String oldId = s.id;
                        s.id = newId;
                        for (Models.Payment p : Store.payments) if (p.studentId.equals(oldId)) p.studentId = newId;
                        for (Models.Marks m : Store.marksList) if (m.studentId.equals(oldId)) m.studentId = newId;
                        Store.dirty = true;
                    }
                }
                case 3 -> {
                    String v = Store.readToken("New branch: ");
                    if (Store.isValidBranch(v)) { s.branch = v.toLowerCase(); Store.dirty = true; }
                    else System.out.println("Invalid branch.");
                }
                case 4 -> {
                    String v = Store.readToken("New password: ");
                    if (v != null) { s.pass = v; Store.dirty = true; }
                    else System.out.println("Invalid password.");
                }
                case 5 -> {
                    String v = Store.readToken("New contact (10 digits): ");
                    if (Store.isPhone(v)) { s.contact = v; Store.dirty = true; }
                    else System.out.println("Invalid contact.");
                }
                case 6 -> {
                    Integer v = Store.readInt("New year (1-4): ");
                    if (v != null && v >= 1 && v <= 4) { s.year = v; Store.dirty = true; }
                    else System.out.println("Invalid year.");
                }
                default -> System.out.println("Invalid choice.");
            }
        }
        Store.pause();
    }

    static void deleteStudent() {
        String id = Store.readToken("Delete Student ID: ");
        Models.Student s = Store.findStudent(id);
        if (s == null) { System.out.println("Student not found."); Store.pause(); return; }
        Store.students.remove(s);
        Store.dirty = true;
        System.out.println("Deleted '" + id + "'. Use 'Save & Exit' to save.");
        Store.pause();
    }

    static void displayStudentsAndPayments() {
        System.out.println("\nStudents:");
        if (Store.students.isEmpty()) System.out.println("  (none)");
        for (Models.Student s : Store.students)
            System.out.printf("  %-10s ID:%-6s Branch:%-6s Pass:%-10s Contact:%-11s Year:%d%n",
                    s.name, s.id, s.branch, s.pass, s.contact, s.year);

        System.out.println("\nPayments:");
        if (Store.payments.isEmpty()) System.out.println("  (none)");
        for (Models.Payment p : Store.payments)
            System.out.printf("  ID:%-6s Bus:%-6d Lib:%-5d Lab:%-6d Exam:%-5d %s  Txn:%d%n",
                    p.studentId, p.bus, p.library, p.lab, p.exam, p.datetime, p.transId);
        Store.pause();
    }

    static void searchStudents() {
        System.out.println("\n1. Branch  2. Year  3. Branch & Year  4. ID  5. Back");
        Integer opt = Store.readInt("Choice: ");
        if (opt == null || opt == 5) return;

        boolean found = false;
        switch (opt) {
            case 1 -> {
                String br = Store.readToken("Branch: ");
                System.out.println();
                for (Models.Student s : Store.students)
                    if (s.branch.equalsIgnoreCase(br)) { s.printShort(); found = true; }
            }
            case 2 -> {
                Integer yr = Store.readInt("Year (1-4): ");
                if (yr == null) return;
                System.out.println();
                for (Models.Student s : Store.students)
                    if (s.year == yr) { s.printShort(); found = true; }
            }
            case 3 -> {
                String br = Store.readToken("Branch: ");
                Integer yr = Store.readInt("Year (1-4): ");
                if (yr == null) return;
                System.out.println();
                for (Models.Student s : Store.students)
                    if (s.branch.equalsIgnoreCase(br) && s.year == yr) { s.printShort(); found = true; }
            }
            case 4 -> {
                String id = Store.readToken("Student ID: ");
                System.out.println();
                Models.Student s = Store.findStudent(id);
                if (s != null) { s.printShort(); found = true; }
            }
            default -> { System.out.println("Invalid choice."); Store.pause(); return; }
        }
        if (!found) System.out.println("No matching students.");
        Store.pause();
    }

    // ---------- Fees ----------

    static void feeMenu() {
        Store.loadPayments();
        Store.loadStudents();
        while (true) {
            Store.clear();
            System.out.println("--- Fee Management ---");
            System.out.println("1. Make Payment\n2. View History\n3. Display Dues\n4. Display All Dues\n5. Exit");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Invalid choice."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> makePayment();
                case 2 -> viewHistory();
                case 3 -> {
                    String id = Store.readToken("Student ID: ");
                    System.out.println();
                    printDues(id);
                    Store.pause();
                }
                case 4 -> {
                    System.out.println("\nAll Student Dues:");
                    if (Store.students.isEmpty()) System.out.println("No students found.");
                    for (Models.Student s : Store.students) printDues(s.id);
                    Store.pause();
                }
                case 5 -> { return; }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }

    static void printDues(String id) {
        Models.Payment p = Store.latestPayment(id);
        if (p == null) { System.out.println("No payment record for '" + id + "'."); return; }
        if (p.bus == 0 && p.library == 0 && p.lab == 0 && p.exam == 0)
            System.out.println(id + ": no dues.\n");
        else
            System.out.printf("%s dues -> Bus: %d | Library: %d | Lab: %d | Exam: %d%n%n",
                    id, p.bus, p.library, p.lab, p.exam);
    }

    static void makePayment() {
        String id = Store.readToken("Student ID: ");
        Models.Payment latest = Store.latestPayment(id);
        if (latest == null) { System.out.println("No payment record for '" + id + "'."); Store.pause(); return; }

        System.out.printf("%nDues for %s:%n1. Bus: %d%n2. Library: %d%n3. Lab: %d%n4. Exam: %d%n5. Cancel%n",
                id, latest.bus, latest.library, latest.lab, latest.exam);
        Integer pick = Store.readInt("\nPay towards: ");
        if (pick == null || pick < 1 || pick > 5) { System.out.println("Invalid choice."); Store.pause(); return; }
        if (pick == 5) return;

        int due = switch (pick) {
            case 1 -> latest.bus;
            case 2 -> latest.library;
            case 3 -> latest.lab;
            default -> latest.exam;
        };
        if (due <= 0) { System.out.println("Already paid."); Store.pause(); return; }

        Integer amt = Store.readInt("Amount (1-" + due + "): ");
        if (amt == null || amt <= 0 || amt > due) {
            System.out.println("Enter an amount between 1 and " + due + ".");
            Store.pause();
            return;
        }

        Store.lastTransId++;
        Models.Payment p = new Models.Payment(latest.studentId, latest.bus, latest.library, latest.lab, latest.exam,
                Store.now(), Store.lastTransId);
        switch (pick) {
            case 1 -> p.bus -= amt;
            case 2 -> p.library -= amt;
            case 3 -> p.lab -= amt;
            default -> p.exam -= amt;
        }
        Store.payments.add(p);
        Store.appendLine(Store.PAYMENTS_FILE, p.toString());
        Store.saveCounts();

        System.out.println("\nPayment recorded.");
        p.print();
        Store.pause();
    }

    static void viewHistory() {
        Store.clear();
        System.out.println("--- Payment History ---\n1. By Student ID\n2. By Transaction ID\n3. By Date\n4. Back");
        Integer opt = Store.readInt("\nChoice: ");
        if (opt == null || opt == 4) return;

        boolean found = false;
        switch (opt) {
            case 1 -> {
                String id = Store.readToken("Student ID: ");
                System.out.println();
                for (Models.Payment p : Store.payments)
                    if (p.studentId.equals(id)) { p.print(); found = true; }
            }
            case 2 -> {
                Integer tid = Store.readInt("Transaction ID: ");
                if (tid == null) { System.out.println("Invalid ID."); Store.pause(); return; }
                System.out.println();
                for (Models.Payment p : Store.payments)
                    if (p.transId == tid) { p.print(); found = true; }
            }
            case 3 -> {
                Integer mm = Store.readInt("Month (1-12): ");
                Integer dd = Store.readInt("Day (1-31): ");
                if (mm == null || mm < 1 || mm > 12 || dd == null || dd < 1 || dd > 31) {
                    System.out.println("Invalid date.");
                    Store.pause();
                    return;
                }
                String mName = Store.MONTHS[mm - 1];
                System.out.println();
                for (Models.Payment p : Store.payments) {
                    String[] dt = p.datetime.split("\\s+");
                    if (dt.length >= 3 && dt[1].equalsIgnoreCase(mName) && Integer.parseInt(dt[2]) == dd) {
                        p.print();
                        found = true;
                    }
                }
            }
            default -> { System.out.println("Invalid choice."); Store.pause(); return; }
        }
        if (!found) System.out.println("No matching transactions.");
        Store.pause();
    }

    // ---------- Marks ----------

    static void marksMenu() {
        Store.loadStudents();
        Store.loadMarks();
        while (true) {
            Store.clear();
            System.out.println("--- Marks Details ---\n1. Add Marks\n2. Display Marks\n3. Exit");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Invalid choice."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> addMarks();
                case 2 -> displayMarks();
                case 3 -> { return; }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }

    static void addMarks() {
        String id = Store.readToken("Student ID: ");
        if (Store.findStudent(id) == null) { System.out.println("Student not found."); Store.pause(); return; }

        Integer sem = Store.readInt("Semester (1-8): ");
        if (sem == null || sem < 1 || sem > 8) { System.out.println("Semester must be 1-8."); Store.pause(); return; }

        for (Models.Marks m : Store.marksList) {
            if (m.studentId.equals(id) && m.sem == sem) {
                System.out.println("Marks already exist for " + id + ", sem " + sem + ".");
                Store.pause();
                return;
            }
        }

        String[] labels = {"Sub 1", "Sub 2", "Sub 3", "Sub 4", "Sub 5", "Sub 6", "Lab 1", "Lab 2"};
        int[] scores = new int[8];
        for (int i = 0; i < 8; i++) {
            Integer v = Store.readInt(labels[i] + " (0-100): ");
            if (v == null || v < 0 || v > 100) {
                System.out.println("Marks must be 0-100.");
                Store.pause();
                return;
            }
            scores[i] = v;
        }

        Models.Marks m = new Models.Marks(id, sem, scores);
        Store.marksList.add(m);
        Store.appendLine(Store.MARKS_FILE, m.toString());
        System.out.println("\nMarks saved for " + id + " (sem " + sem + ").");
        Store.pause();
    }

    static void displayMarks() {
        Store.clear();
        System.out.println("--- Display Marks ---\n1. By Student ID\n2. By Semester\n3. Back");
        Integer opt = Store.readInt("\nChoice: ");
        if (opt == null || opt == 3) return;

        boolean found = false;
        if (opt == 1) {
            String id = Store.readToken("Student ID: ");
            System.out.println();
            for (Models.Marks m : Store.marksList)
                if (m.studentId.equals(id)) { m.print(); found = true; }
        } else if (opt == 2) {
            Integer sem = Store.readInt("Semester (1-8): ");
            if (sem == null || sem < 1 || sem > 8) { System.out.println("Invalid semester."); Store.pause(); return; }
            System.out.println();
            for (Models.Marks m : Store.marksList)
                if (m.sem == sem) { m.print(); found = true; }
        } else {
            System.out.println("Invalid choice.");
            Store.pause();
            return;
        }
        if (!found) System.out.println("No marks found.");
        Store.pause();
    }

    // ---------- Staff ----------

    static void staffMenu() {
        Store.loadStaff();
        Store.loadSalaries();
        while (true) {
            Store.clear();
            System.out.println("--- Staff Management ---");
            System.out.println("1. Add Staff\n2. Make Salary Payment\n3. Display Staff Info\n4. Display Salary Info\n5. Exit");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Invalid choice."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> addStaff();
                case 2 -> makeSalaryPayment();
                case 3 -> displayStaffInfo();
                case 4 -> displaySalaryInfo();
                case 5 -> { return; }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }

    static void addStaff() {
        String name = Store.readToken("Name (letters only): ");
        if (!Store.isAlpha(name)) { System.out.println("Invalid name."); Store.pause(); return; }

        String id = Store.readToken("Employee ID: ");
        if (!Store.isAlnum(id) || Store.findStaff(id) != null) {
            System.out.println("Invalid or duplicate ID.");
            Store.pause();
            return;
        }

        String br = Store.readToken("Branch (cse/ece/eee/mech/civil/it/aids/aiml/csbs/chem): ");
        if (!Store.isValidBranch(br)) { System.out.println("Invalid branch."); Store.pause(); return; }

        String desig = Store.readToken("Designation (e.g., pro/asst/hod/lab): ");
        if (desig == null) { System.out.println("Invalid designation."); Store.pause(); return; }

        Integer sal = Store.readInt("Salary: ");
        if (sal == null || sal < 0) { System.out.println("Invalid salary."); Store.pause(); return; }

        Models.Staff st = new Models.Staff(name, id, br.toLowerCase(), desig, sal);
        Store.staffList.add(st);
        Store.appendLine(Store.STAFF_FILE, st.toString());
        System.out.println("\nAdded staff " + name + " (" + id + ").");
        Store.pause();
    }

    static void makeSalaryPayment() {
        String id = Store.readToken("Employee ID: ");
        if (Store.findStaff(id) == null) { System.out.println("Employee not found."); Store.pause(); return; }

        String mon = Store.readToken("Month (jan..dec): ");
        if (!Store.isValidMonth(mon)) { System.out.println("Use a 3-letter month."); Store.pause(); return; }

        Integer basic = Store.readInt("Basic Salary: ");
        Integer hra = Store.readInt("HRA: ");
        Integer ta = Store.readInt("TA: ");
        Integer pf = Store.readInt("PF: ");
        Integer lop = Store.readInt("Loss of Pay: ");
        if (basic == null || hra == null || ta == null || pf == null || lop == null ||
                basic < 0 || hra < 0 || ta < 0 || pf < 0 || lop < 0) {
            System.out.println("All amounts must be non-negative.");
            Store.pause();
            return;
        }

        int net = basic + hra + ta - pf - lop;
        if (net < 0) { System.out.println("Deductions exceed earnings."); Store.pause(); return; }

        Models.Salary s = new Models.Salary(id, mon.toLowerCase(), basic, hra, ta, pf, lop, net);
        Store.salaries.add(s);
        Store.appendLine(Store.SALARY_FILE, s.toString());
        System.out.println("\nSalary recorded. Net credited: " + net);
        Store.pause();
    }

    static void displayStaffInfo() {
        System.out.println("\n1. By Employee ID  2. By Designation  3. Back");
        Integer opt = Store.readInt("Choice: ");
        if (opt == null || opt == 3) return;

        boolean found = false;
        if (opt == 1) {
            String id = Store.readToken("Employee ID: ");
            Models.Staff st = Store.findStaff(id);
            if (st != null) {
                printStaffHeader();
                printStaffRow(st);
                found = true;
            }
        } else if (opt == 2) {
            String d = Store.readToken("Designation: ");
            printStaffHeader();
            for (Models.Staff st : Store.staffList) {
                if (st.designation.equalsIgnoreCase(d)) { printStaffRow(st); found = true; }
            }
        } else {
            System.out.println("Invalid choice.");
            Store.pause();
            return;
        }
        if (!found) System.out.println("No matching staff.");
        Store.pause();
    }

    static void displaySalaryInfo() {
        System.out.println("\n1. By Employee ID  2. By Month  3. Back");
        Integer opt = Store.readInt("Choice: ");
        if (opt == null || opt == 3) return;

        boolean found = false;
        if (opt == 1) {
            String id = Store.readToken("Employee ID: ");
            printSalaryHeader();
            for (Models.Salary s : Store.salaries) {
                if (s.empId.equals(id)) { printSalaryRow(s); found = true; }
            }
        } else if (opt == 2) {
            String mon = Store.readToken("Month (jan..dec): ");
            int total = 0;
            printSalaryHeader();
            for (Models.Salary s : Store.salaries) {
                if (s.month.equalsIgnoreCase(mon)) {
                    printSalaryRow(s);
                    total += s.net;
                    found = true;
                }
            }
            if (found) System.out.println("\nTotal expense (" + mon + "): " + total);
        } else {
            System.out.println("Invalid choice.");
            Store.pause();
            return;
        }
        if (!found) System.out.println("No salary records found.");
        Store.pause();
    }

    static void printStaffHeader() {
        System.out.printf("%n%-12s %-8s %-8s %-12s %-8s%n", "Name", "EmpID", "Branch", "Designation", "Salary");
    }

    static void printStaffRow(Models.Staff st) {
        System.out.printf("%-12s %-8s %-8s %-12s %-8d%n",
                st.name, st.empId, st.branch, st.designation, st.salary);
    }

    static void printSalaryHeader() {
        System.out.printf("%n%-8s %-6s %-8s %-6s %-6s %-6s %-6s %-8s%n",
                "EmpID", "Month", "Basic", "HRA", "TA", "PF", "LOP", "Net");
    }

    static void printSalaryRow(Models.Salary s) {
        System.out.printf("%-8s %-6s %-8d %-6d %-6d %-6d %-6d %-8d%n",
                s.empId, s.month, s.basic, s.hra, s.ta, s.pf, s.lop, s.net);
    }
}
