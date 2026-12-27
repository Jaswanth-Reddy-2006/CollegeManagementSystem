class Main {
    public static void main(String[] args) {
        Store.loadAll();
        while (true) {
            Store.clear();
            System.out.println("=== College Management System ===");
            System.out.println("1. Administrator");
            System.out.println("2. Staff");
            System.out.println("3. Student");
            System.out.println("4. Exit");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Enter 1-4."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> Admin.login();
                case 2 -> staffLogin();
                case 3 -> studentLogin();
                case 4 -> { System.out.println("\nBye."); return; }
                default -> { System.out.println("Enter 1-4."); Store.pause(); }
            }
        }
    }

    static void staffLogin() {
        Store.loadStaff();
        Store.loadSalaries();
        String id = Store.readToken("Employee ID: ");
        String pass = Store.readPassword("Password: ");
        Models.Staff st = Store.findStaff(id);
        if (st == null) { System.out.println("\nStaff does not exist."); Store.pause(); return; }
        // Default staff password matches employee ID.
        if (!st.empId.equals(pass)) { System.out.println("\nIncorrect password."); Store.pause(); return; }

        while (true) {
            Store.clear();
            System.out.println("=== Staff Portal (" + id + ") ===");
            System.out.println("1. View My Salary Payments\n2. View My Details\n3. Logout");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Invalid choice."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> {
                    boolean found = false;
                    Admin.printSalaryHeader();
                    for (Models.Salary s : Store.salaries) {
                        if (s.empId.equals(id)) { Admin.printSalaryRow(s); found = true; }
                    }
                    if (!found) System.out.println("No salary payments yet.");
                    Store.pause();
                }
                case 2 -> {
                    Admin.printStaffHeader();
                    Admin.printStaffRow(st);
                    Store.pause();
                }
                case 3 -> { return; }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }

    static void studentLogin() {
        Store.loadStudents();
        Store.loadMarks();
        Store.loadPayments();
        String id = Store.readToken("Student ID: ");
        String pass = Store.readPassword("Password: ");
        Models.Student s = Store.findStudent(id);
        if (s == null) { System.out.println("\nStudent does not exist."); Store.pause(); return; }
        if (!s.pass.equals(pass)) { System.out.println("\nIncorrect password."); Store.pause(); return; }

        while (true) {
            Store.clear();
            System.out.println("=== Student Portal (" + id + ") ===");
            System.out.println("1. View Marks\n2. View Payments\n3. Logout");
            Integer ch = Store.readInt("\nChoice: ");
            if (ch == null) { System.out.println("Invalid choice."); Store.pause(); continue; }
            switch (ch) {
                case 1 -> {
                    boolean found = false;
                    System.out.println();
                    for (Models.Marks m : Store.marksList) {
                        if (m.studentId.equals(id)) { m.print(); found = true; }
                    }
                    if (!found) System.out.println("No marks entered yet.");
                    Store.pause();
                }
                case 2 -> {
                    boolean found = false;
                    System.out.printf("%n%-7s %-8s %-7s %-6s %-26s %s%n",
                            "Bus", "Library", "Lab", "Exam", "Date", "TxnID");
                    for (Models.Payment p : Store.payments) {
                        if (p.studentId.equals(id)) {
                            System.out.printf("%-7d %-8d %-7d %-6d %-26s %d%n",
                                    p.bus, p.library, p.lab, p.exam, p.datetime, p.transId);
                            found = true;
                        }
                    }
                    if (!found) System.out.println("No payments yet.");
                    Store.pause();
                }
                case 3 -> { return; }
                default -> { System.out.println("Invalid choice."); Store.pause(); }
            }
        }
    }
}
