import java.util.*;
import java.io.*;

/**
 * Java Student Management System
 * Edition: Demo Suite
 * Compile: javac *.java
 * Run:     java Main
 */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final String DATA_FILE = "students.csv";
    private static List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        loadFromFile();
        printBanner();
        mainMenu();
        saveToFile();
        System.out.println("\n✅ Data saved. Goodbye!");
    }

    // ── MENUS ──────────────────────────────────────────────

    static void mainMenu() {
        while (true) {
            System.out.println("\n┌─────────────────────────────────┐");
            System.out.println("│     STUDENT MANAGEMENT SYSTEM   │");
            System.out.println("├─────────────────────────────────┤");
            System.out.println("│  1. Add New Student             │");
            System.out.println("│  2. View All Students           │");
            System.out.println("│  3. Search Student              │");
            System.out.println("│  4. Update Student              │");
            System.out.println("│  5. Delete Student              │");
            System.out.println("│  6. Add Grades to Student       │");
            System.out.println("│  7. View Top Students           │");
            System.out.println("│  8. Class Statistics            │");
            System.out.println("│  0. Exit                        │");
            System.out.println("└─────────────────────────────────┘");
            System.out.print("  Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addStudent(); break;
                case "2": viewAll(); break;
                case "3": searchStudent(); break;
                case "4": updateStudent(); break;
                case "5": deleteStudent(); break;
                case "6": addGrades(); break;
                case "7": topStudents(); break;
                case "8": statistics(); break;
                case "0": return;
                default: System.out.println("❌ Invalid option.");
            }
        }
    }

    // ── OPERATIONS ─────────────────────────────────────────

    static void addStudent() {
        System.out.println("\n── Add New Student ──");
        System.out.print("Name  : "); String name = sc.nextLine().trim();
        System.out.print("Age   : ");
        int age = 0;
        try { age = Integer.parseInt(sc.nextLine().trim()); } catch(Exception e) { age = 0; }
        System.out.print("Email : "); String email = sc.nextLine().trim();

        if (name.isEmpty()) { System.out.println("❌ Name cannot be empty."); return; }
        Student s = new Student(name, age, email);
        students.add(s);
        saveToFile();
        System.out.println("✅ Student added! ID: " + s.getId());
    }

    static void viewAll() {
        if (students.isEmpty()) { System.out.println("\n📭 No students registered."); return; }
        System.out.println("\n── All Students (" + students.size() + " total) ──");
        students.stream()
            .sorted(Comparator.comparingInt(Student::getId))
            .forEach(System.out::println);
    }

    static void searchStudent() {
        System.out.println("\n── Search Student ──");
        System.out.print("Search by (1) ID  (2) Name: ");
        String opt = sc.nextLine().trim();

        if ("1".equals(opt)) {
            System.out.print("Enter ID: ");
            try {
                int id = Integer.parseInt(sc.nextLine().trim());
                Student found = findById(id);
                if (found != null) System.out.println(found);
                else System.out.println("❌ Student with ID " + id + " not found.");
            } catch(Exception e) { System.out.println("❌ Invalid ID."); }

        } else if ("2".equals(opt)) {
            System.out.print("Enter name: ");
            String name = sc.nextLine().trim().toLowerCase();
            List<Student> results = new ArrayList<>();
            for (Student s : students)
                if (s.getName().toLowerCase().contains(name)) results.add(s);
            if (results.isEmpty()) System.out.println("❌ No students found.");
            else results.forEach(System.out::println);
        }
    }

    static void updateStudent() {
        System.out.print("\nEnter Student ID to update: ");
        Student s = findByInput();
        if (s == null) return;

        System.out.println("Current: " + s.getName() + " | " + s.getAge() + " | " + s.getEmail());
        System.out.print("New Name  (Enter to skip): "); String name = sc.nextLine().trim();
        System.out.print("New Age   (Enter to skip): "); String ageStr = sc.nextLine().trim();
        System.out.print("New Email (Enter to skip): "); String email = sc.nextLine().trim();

        if (!name.isEmpty()) s.setName(name);
        if (!ageStr.isEmpty()) try { s.setAge(Integer.parseInt(ageStr)); } catch(Exception ignored) {}
        if (!email.isEmpty()) s.setEmail(email);
        saveToFile();
        System.out.println("✅ Student updated!");
        System.out.println(s);
    }

    static void deleteStudent() {
        System.out.print("\nEnter Student ID to delete: ");
        Student s = findByInput();
        if (s == null) return;
        System.out.print("Delete " + s.getName() + "? (y/n): ");
        if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
            students.remove(s);
            saveToFile();
            System.out.println("🗑️ Student deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    static void addGrades() {
        System.out.print("\nEnter Student ID: ");
        Student s = findByInput();
        if (s == null) return;
        System.out.println("Adding grades for: " + s.getName());
        while (true) {
            System.out.print("Subject (or 'done'): ");
            String subj = sc.nextLine().trim();
            if ("done".equalsIgnoreCase(subj)) break;
            System.out.print("Mark (0-100): ");
            try {
                double mark = Double.parseDouble(sc.nextLine().trim());
                if (mark < 0 || mark > 100) { System.out.println("❌ Mark must be 0-100."); continue; }
                s.addGrade(subj, mark);
                saveToFile();
                System.out.println("✅ Added: " + subj + " → " + mark);
            } catch(Exception e) { System.out.println("❌ Invalid mark."); }
        }
        System.out.println("Updated: " + s);
    }

    static void topStudents() {
        if (students.isEmpty()) { System.out.println("\n📭 No students."); return; }
        System.out.println("\n── Top Students by GPA ──");
        students.stream()
            .filter(s -> s.getGPA() > 0)
            .sorted((a, b) -> Double.compare(b.getGPA(), a.getGPA()))
            .limit(5)
            .forEach(s -> System.out.printf("  #%d %-20s GPA: %.2f (%s)%n",
                s.getId(), s.getName(), s.getGPA(), s.getLetterGrade()));
    }

    static void statistics() {
        if (students.isEmpty()) { System.out.println("\n📭 No students."); return; }
        long withGrades = students.stream().filter(s -> s.getGPA() > 0).count();
        double avgGpa = students.stream().filter(s -> s.getGPA() > 0)
            .mapToDouble(Student::getGPA).average().orElse(0);
        Student top = students.stream().filter(s -> s.getGPA() > 0)
            .max(Comparator.comparingDouble(Student::getGPA)).orElse(null);

        System.out.println("\n── Class Statistics ──");
        System.out.printf("  Total Students  : %d%n", students.size());
        System.out.printf("  With Grades     : %d%n", withGrades);
        System.out.printf("  Class Average   : %.2f%%%n", avgGpa);
        if (top != null) System.out.printf("  Top Student     : %s (%.2f%%)%n", top.getName(), top.getGPA());

        Map<String,Long> gradeCount = new LinkedHashMap<>();
        String[] grades = {"A+","A","B","C","D","F"};
        for (String g : grades) {
            long c = students.stream().filter(s -> s.getLetterGrade().equals(g)).count();
            if (c > 0) gradeCount.put(g, c);
        }
        if (!gradeCount.isEmpty()) {
            System.out.println("  Grade Distribution:");
            gradeCount.forEach((g, c) -> System.out.printf("    %2s : %s (%d)%n", g, "█".repeat(c.intValue()), c));
        }
    }

    // ── HELPERS ────────────────────────────────────────────

    static Student findById(int id) {
        return students.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
    }

    static Student findByInput() {
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Student s = findById(id);
            if (s == null) System.out.println("❌ Student not found.");
            return s;
        } catch(Exception e) { System.out.println("❌ Invalid ID."); return null; }
    }

    // ── FILE I/O ───────────────────────────────────────────

    static void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Student s : students) pw.println(s.toCSV());
        } catch (IOException e) {
            System.out.println("⚠️ Could not save: " + e.getMessage());
        }
    }

    static void loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Student s = Student.fromCSV(line);
                    if (s != null) students.add(s);
                }
            }
            System.out.println("📂 Loaded " + students.size() + " student(s) from file.");
        } catch (IOException e) {
            System.out.println("⚠️ Could not load data: " + e.getMessage());
        }
    }

    static void printBanner() {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║   STUDENT MANAGEMENT SYSTEM v1.0     ║");
        System.out.println("║   Edition: Demo Suite                 ║");
        System.out.println("║   Language: Java                      ║");
        System.out.println("╚═══════════════════════════════════════╝");
    }
}
