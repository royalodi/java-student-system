import java.util.*;
import java.io.*;

// Student.java — Data model
class Student {
    private static int nextId = 1;
    private int id;
    private String name;
    private int age;
    private String email;
    private Map<String, Double> grades;

    public Student(String name, int age, String email) {
        this.id = nextId++;
        this.name = name;
        this.age = age;
        this.email = email;
        this.grades = new LinkedHashMap<>();
    }

    // Reconstruct from file with existing ID
    public Student(int id, String name, int age, String email) {
        this.id = id;
        if (id >= nextId) nextId = id + 1;
        this.name = name;
        this.age = age;
        this.email = email;
        this.grades = new LinkedHashMap<>();
    }

    public void addGrade(String subject, double mark) { grades.put(subject, mark); }

    public double getGPA() {
        if (grades.isEmpty()) return 0.0;
        double sum = grades.values().stream().mapToDouble(Double::doubleValue).sum();
        return sum / grades.size();
    }

    public String getLetterGrade() {
        double gpa = getGPA();
        if (gpa >= 90) return "A+";
        if (gpa >= 80) return "A";
        if (gpa >= 70) return "B";
        if (gpa >= 60) return "C";
        if (gpa >= 50) return "D";
        return "F";
    }

    // Getters & setters
    public int getId()         { return id; }
    public String getName()    { return name; }
    public int getAge()        { return age; }
    public String getEmail()   { return email; }
    public Map<String,Double> getGrades() { return grades; }
    public void setName(String n)  { this.name = n; }
    public void setAge(int a)      { this.age = a; }
    public void setEmail(String e) { this.email = e; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("┌─────────────────────────────────────┐%n"));
        sb.append(String.format("│  ID: %-5d  %-25s │%n", id, name));
        sb.append(String.format("│  Age: %-3d  Email: %-20s │%n", age, email));
        sb.append(String.format("│  GPA: %-6.2f  Grade: %-3s              │%n", getGPA(), getLetterGrade()));
        if (!grades.isEmpty()) {
            sb.append(String.format("│  Subjects:                          │%n"));
            for (Map.Entry<String,Double> e : grades.entrySet()) {
                sb.append(String.format("│    • %-15s → %5.1f         │%n", e.getKey(), e.getValue()));
            }
        }
        sb.append(String.format("└─────────────────────────────────────┘%n"));
        return sb.toString();
    }

    public String toCSV() {
        StringBuilder g = new StringBuilder();
        for (Map.Entry<String,Double> e : grades.entrySet()) {
            String safeSubj = e.getKey().replace(",", " ").replace(":", " ").replace(";", " ");
            g.append(safeSubj).append(":").append(e.getValue()).append(";");
        }
        return id + "," + name.replace(",", " ") + "," + age + "," + email.replace(",", " ") + "," + g.toString();
    }

    public static Student fromCSV(String line) {
        try {
            String[] parts = line.split(",", 5);
            if (parts.length < 4) return null;
            Student s = new Student(Integer.parseInt(parts[0].trim()), parts[1].trim(),
                                    Integer.parseInt(parts[2].trim()), parts[3].trim());
            if (parts.length == 5 && !parts[4].trim().isEmpty()) {
                for (String g : parts[4].split(";")) {
                    if (g.contains(":")) {
                        String[] kv = g.split(":", 2);
                        s.addGrade(kv[0], Double.parseDouble(kv[1]));
                    }
                }
            }
            return s;
        } catch (Exception e) {
            return null;
        }
    }
}
