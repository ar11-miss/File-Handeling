import java.io.*;
import java.util.*;

public class FileHandler {

    private static final String FILE_NAME = "students.dat";
    private static final String TEMP_FILE = "students_temp.dat";

    // ─── Load all students from file ───────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public static ArrayList<Student> loadAll() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Student>) ois.readObject();
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] Could not read file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ─── Save all students to file ─────────────────────────────────────────────
    public static boolean saveAll(ArrayList<Student> students) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(students);
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] Could not save file: " + e.getMessage());
            return false;
        }
    }

    // ─── Add a student (checks duplicate ID) ───────────────────────────────────
    public static boolean addStudent(Student student) {
        ArrayList<Student> students = loadAll();
        for (Student s : students) {
            if (s.getId() == student.getId()) {
                System.out.println("[ERROR] Student with ID " + student.getId() + " already exists.");
                return false;
            }
        }
        students.add(student);
        return saveAll(students);
    }

    // ─── Update student using temp file approach ───────────────────────────────
    public static boolean updateStudent(int id, String newName, double newMarks) {
        ArrayList<Student> students = loadAll();
        boolean found = false;

        ArrayList<Student> updated = new ArrayList<>();
        for (Student s : students) {
            if (s.getId() == id) {
                if (!newName.isEmpty()) s.setName(newName);
                if (newMarks >= 0) s.setMarks(newMarks);
                found = true;
            }
            updated.add(s);
        }

        if (!found) {
            System.out.println("[ERROR] Student with ID " + id + " not found.");
            return false;
        }

        // Temp file approach
        File tempFile = new File(TEMP_FILE);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            oos.writeObject(updated);
        } catch (IOException e) {
            System.out.println("[ERROR] Temp file write failed: " + e.getMessage());
            return false;
        }

        File originalFile = new File(FILE_NAME);
        originalFile.delete();
        return tempFile.renameTo(originalFile);
    }

    // ─── Delete student using temp file approach ───────────────────────────────
    public static boolean deleteStudent(int id) {
        ArrayList<Student> students = loadAll();
        boolean found = false;

        ArrayList<Student> remaining = new ArrayList<>();
        for (Student s : students) {
            if (s.getId() == id) {
                found = true;
            } else {
                remaining.add(s);
            }
        }

        if (!found) {
            System.out.println("[ERROR] Student with ID " + id + " not found.");
            return false;
        }

        // Temp file approach
        File tempFile = new File(TEMP_FILE);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            oos.writeObject(remaining);
        } catch (IOException e) {
            System.out.println("[ERROR] Temp file write failed: " + e.getMessage());
            return false;
        }

        File originalFile = new File(FILE_NAME);
        originalFile.delete();
        return tempFile.renameTo(originalFile);
    }

    // ─── Search student by ID ──────────────────────────────────────────────────
    public static Student searchById(int id) {
        for (Student s : loadAll()) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    // ─── Sort students by marks (descending) ──────────────────────────────────
    public static ArrayList<Student> sortedByMarks() {
        ArrayList<Student> students = loadAll();
        students.sort((a, b) -> Double.compare(b.getMarks(), a.getMarks()));
        return students;
    }

    // ─── Get topper ────────────────────────────────────────────────────────────
    public static Student getTopper() {
        ArrayList<Student> students = sortedByMarks();
        return students.isEmpty() ? null : students.get(0);
    }

    // ─── Export to text file ───────────────────────────────────────────────────
    public static boolean exportToText() {
        ArrayList<Student> students = loadAll();
        if (students.isEmpty()) {
            System.out.println("[INFO] No data to export.");
            return false;
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter("students_export.txt"))) {
            pw.println("=== Student Data Export ===");
            pw.printf("%-8s %-22s %-8s%n", "ID", "Name", "Marks");
            pw.println("-".repeat(40));
            for (Student s : students) {
                pw.printf("%-8d %-22s %-8.2f%n", s.getId(), s.getName(), s.getMarks());
            }
            pw.println("-".repeat(40));
            pw.println("Total: " + students.size() + " students");
            System.out.println("[SUCCESS] Exported to students_export.txt");
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] Export failed: " + e.getMessage());
            return false;
        }
    }
}
