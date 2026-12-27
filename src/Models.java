class Models {
    static class Student {
        String name, id, branch, pass, contact;
        int year;

        Student(String name, String id, String branch, String pass, String contact, int year) {
            this.name = name;
            this.id = id;
            this.branch = branch;
            this.pass = pass;
            this.contact = contact;
            this.year = year;
        }

        public String toString() {
            return name + " " + id + " " + branch + " " + pass + " " + contact + " " + year;
        }

        void printShort() {
            System.out.printf("Name: %-12s ID: %-8s Branch: %-6s Year: %d  Contact: %s%n",
                    name, id, branch, year, contact);
        }
    }

    static class Payment {
        String studentId, datetime;
        int bus, library, lab, exam, transId;

        Payment(String studentId, int bus, int library, int lab, int exam, String datetime, int transId) {
            this.studentId = studentId;
            this.bus = bus;
            this.library = library;
            this.lab = lab;
            this.exam = exam;
            this.datetime = datetime;
            this.transId = transId;
        }

        public String toString() {
            return studentId + " " + bus + " " + library + " " + lab + " " + exam + " " + datetime + " " + transId;
        }

        void print() {
            System.out.printf("ID: %s | Bus: %d | Library: %d | Lab: %d | Exam: %d%n",
                    studentId, bus, library, lab, exam);
            System.out.printf("  Date: %s | Txn ID: %d%n%n", datetime, transId);
        }
    }

    static class Marks {
        String studentId;
        int sem;
        int[] scores; // 6 subjects + 2 labs

        Marks(String studentId, int sem, int[] scores) {
            this.studentId = studentId;
            this.sem = sem;
            this.scores = scores;
        }

        int backlogs() {
            int count = 0;
            for (int s : scores)
                if (s < 50) count++;
            return count;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder(studentId + " " + sem);
            for (int s : scores) sb.append(" ").append(s);
            return sb.toString();
        }

        void print() {
            System.out.printf("ID: %s | Sem: %d%n", studentId, sem);
            System.out.printf("  Subjects: %d  %d  %d  %d  %d  %d%n",
                    scores[0], scores[1], scores[2], scores[3], scores[4], scores[5]);
            System.out.printf("  Labs    : %d  %d%n", scores[6], scores[7]);
            System.out.printf("  Backlogs: %d%n%n", backlogs());
        }
    }

    static class Staff {
        String name, empId, branch, designation;
        int salary;

        Staff(String name, String empId, String branch, String designation, int salary) {
            this.name = name;
            this.empId = empId;
            this.branch = branch;
            this.designation = designation;
            this.salary = salary;
        }

        public String toString() {
            return name + " " + empId + " " + branch + " " + designation + " " + salary;
        }
    }

    static class Salary {
        String empId, month;
        int basic, hra, ta, pf, lop, net;

        Salary(String empId, String month, int basic, int hra, int ta, int pf, int lop, int net) {
            this.empId = empId;
            this.month = month;
            this.basic = basic;
            this.hra = hra;
            this.ta = ta;
            this.pf = pf;
            this.lop = lop;
            this.net = net;
        }

        public String toString() {
            return empId + " " + month + " " + basic + " " + hra + " " + ta + " " + pf + " " + lop + " " + net;
        }
    }
}
