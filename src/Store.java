import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Store {
    static final String ADMIN_FILE = "data/validate.txt";
    static final String STUDENTS_FILE = "data/details.txt";
    static final String IDS_FILE = "data/studentids.txt";
    static final String PAYMENTS_FILE = "data/payments.txt";
    static final String COUNTS_FILE = "data/recordcount.txt";
    static final String MARKS_FILE = "data/marks_details.txt";
    static final String STAFF_FILE = "data/staff.txt";
    static final String SALARY_FILE = "data/salinfo.txt";

    static final int DEF_BUS = 20000, DEF_LIB = 5000, DEF_LAB = 10000, DEF_EXAM = 1000;
    static final Set<String> BRANCHES = Set.of(
            "cse", "ece", "eee", "mech", "civil", "it", "aids", "aiml", "csbs", "chem");
    static final String[] MONTHS = {
            "jan", "feb", "mar", "apr", "may", "jun",
            "jul", "aug", "sep", "oct", "nov", "dec"
    };
    static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss yyyy", Locale.ENGLISH);

    static final Scanner IN = new Scanner(System.in);

    static List<Models.Student> students = new ArrayList<>();
    static List<Models.Payment> payments = new ArrayList<>();
    static List<Models.Marks> marksList = new ArrayList<>();
    static List<Models.Staff> staffList = new ArrayList<>();
    static List<Models.Salary> salaries = new ArrayList<>();
    static int lastTransId = 0;
    static boolean dirty = false;

    static void clear() {
        System.out.print("\033[H\033[J");
        System.out.flush();
    }

    static void pause() {
        System.out.print("\nPress Enter to continue...");
        if (IN.hasNextLine()) IN.nextLine();
    }

    static String readLine(String prompt) {
        System.out.print(prompt);
        return IN.hasNextLine() ? IN.nextLine().trim() : "";
    }

    static String readToken(String prompt) {
        String line = readLine(prompt);
        if (line.isEmpty() || line.contains(" ") || line.contains("\t")) return null;
        return line;
    }

    static Integer readInt(String prompt) {
        String line = readLine(prompt);
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] pw = console.readPassword("%s", prompt);
            return pw == null ? null : new String(pw).trim();
        }
        return readToken(prompt);
    }

    static String now() {
        return LocalDateTime.now().format(DT_FMT);
    }

    static boolean isAlpha(String s) {
        return s != null && s.matches("[a-zA-Z]+");
    }

    static boolean isAlnum(String s) {
        return s != null && s.matches("[a-zA-Z0-9]+");
    }

    static boolean isPhone(String s) {
        return s != null && s.matches("\\d{10}");
    }

    static boolean isValidBranch(String b) {
        return b != null && BRANCHES.contains(b.toLowerCase());
    }

    static boolean isValidMonth(String m) {
        if (m == null) return false;
        return Arrays.asList(MONTHS).contains(m.toLowerCase());
    }

    static List<String> readLines(String path) {
        try {
            Path p = Path.of(path);
            return Files.exists(p) ? Files.readAllLines(p) : List.of();
        } catch (IOException e) {
            return List.of();
        }
    }

    static void writeLines(String path, List<?> items) {
        try {
            Path p = Path.of(path);
            if (p.getParent() != null) Files.createDirectories(p.getParent());
            List<String> lines = new ArrayList<>();
            for (Object item : items) lines.add(item.toString());
            Files.write(p, lines);
        } catch (IOException e) {
            System.out.println("Error writing " + path);
        }
    }

    static void appendLine(String path, String line) {
        try {
            Path p = Path.of(path);
            if (p.getParent() != null) Files.createDirectories(p.getParent());
            Files.writeString(p, line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Error updating " + path);
        }
    }

    static void loadAll() {
        loadStudents();
        loadPayments();
        loadMarks();
        loadStaff();
        loadSalaries();
        dirty = false;
    }

    static void loadStudents() {
        students.clear();
        for (String line : readLines(STUDENTS_FILE)) {
            String[] t = line.trim().split("\\s+");
            if (t.length == 6) {
                students.add(new Models.Student(t[0], t[1], t[2], t[3], t[4], Integer.parseInt(t[5])));
            }
        }
    }

    static void loadPayments() {
        payments.clear();
        lastTransId = 0;
        List<String> countLines = readLines(COUNTS_FILE);
        if (!countLines.isEmpty()) {
            String[] c = countLines.get(0).trim().split("\\s+");
            if (c.length == 3) lastTransId = Integer.parseInt(c[2]);
        }
        for (String line : readLines(PAYMENTS_FILE)) {
            String[] t = line.trim().split("\\s+");
            if (t.length == 11) {
                String dt = t[5] + " " + t[6] + " " + t[7] + " " + t[8] + " " + t[9];
                int tid = Integer.parseInt(t[10]);
                payments.add(new Models.Payment(t[0], Integer.parseInt(t[1]), Integer.parseInt(t[2]),
                        Integer.parseInt(t[3]), Integer.parseInt(t[4]), dt, tid));
                if (tid > lastTransId) lastTransId = tid;
            }
        }
    }

    static void loadMarks() {
        marksList.clear();
        for (String line : readLines(MARKS_FILE)) {
            String[] t = line.trim().split("\\s+");
            if (t.length == 10) {
                int[] sc = new int[8];
                for (int i = 0; i < 8; i++) sc[i] = Integer.parseInt(t[i + 2]);
                marksList.add(new Models.Marks(t[0], Integer.parseInt(t[1]), sc));
            }
        }
    }

    static void loadStaff() {
        staffList.clear();
        for (String line : readLines(STAFF_FILE)) {
            String[] t = line.trim().split("\\s+");
            if (t.length == 5) {
                staffList.add(new Models.Staff(t[0], t[1], t[2], t[3], Integer.parseInt(t[4])));
            }
        }
    }

    static void loadSalaries() {
        salaries.clear();
        for (String line : readLines(SALARY_FILE)) {
            String[] t = line.trim().split("\\s+");
            if (t.length == 8) {
                salaries.add(new Models.Salary(t[0], t[1], Integer.parseInt(t[2]),
                        Integer.parseInt(t[3]), Integer.parseInt(t[4]), Integer.parseInt(t[5]),
                        Integer.parseInt(t[6]), Integer.parseInt(t[7])));
            }
        }
    }

    static void saveCounts() {
        writeLines(COUNTS_FILE, List.of(students.size() + " " + payments.size() + " " + lastTransId));
    }

    static void saveStudentBundle() {
        writeLines(STUDENTS_FILE, students);
        writeLines(PAYMENTS_FILE, payments);
        writeLines(MARKS_FILE, marksList);
        List<String> ids = new ArrayList<>();
        for (Models.Student s : students) ids.add(s.id);
        writeLines(IDS_FILE, ids);
        saveCounts();
        dirty = false;
    }

    static Models.Student findStudent(String id) {
        for (Models.Student s : students)
            if (s.id.equals(id)) return s;
        return null;
    }

    static Models.Staff findStaff(String id) {
        for (Models.Staff st : staffList)
            if (st.empId.equals(id)) return st;
        return null;
    }

    static Models.Payment latestPayment(String id) {
        Models.Payment latest = null;
        for (Models.Payment p : payments)
            if (p.studentId.equals(id)) latest = p;
        return latest;
    }
}
