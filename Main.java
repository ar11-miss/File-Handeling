import java.util.*;

public class Main {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Student Management System - MIT    ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> advancedFeatures();
                case 7 -> {
                    System.out.println("\n[EXIT] Thank you. Goodbye!");
                    running = false;
                }
                default -> System.out.println("[ERROR] Invalid option. Try again.");
            }
        }
        sc.close();
    }

    // ─── Menu ──────────────────────────────────────────────────────────────────
    private static void printMenu() {
        System.out.println("\n┌──────────────────────────────┐");
        System.out.println("│          MAIN MENU           │");
        System.out.println("├──────────────────────────────┤");
        System.out.println("│  1. Add Student              │");
        System.out.println("│  2. View All Students        │");
        System.out.println("│  3. Search Student           │");
        System.out.println("│  4. Update Student           │");
        System.out.println("│  5. Delete Student           │");
        System.out.println("│  6. Advanced Features        │");
        System.out.println("│  7. Exit                     │");
        System.out.println("└──────────────────────────────┘");
    }

    // ─── 1. Add Student ────────────────────────────────────────────────────────
    private static void addStudent() {
        System.out.println("\n--- Add Student ---");

        int id = -1;
        while (id <= 0) {
            id = readInt("Enter Student ID: ");
            if (id <= 0) System.out.println("[RETRY] ID must be a positive integer.");
        }

        String name = "";
        while (name.isBlank()) {
            System.out.print("Enter Name: ");
            name = sc.nextLine().trim();
            if (name.isBlank()) System.out.println("[RETRY] Name cannot be empty.");
        }

        double marks = -1;
        while (marks < 0 || marks > 100) {
            marks = readDouble("Enter Marks (0-100): ");
            if (marks < 0 || marks > 100) System.out.println("[RETRY] Marks must be between 0 and 100.");
        }

        Student student = new Student(id, name, marks);
        if (FileHandler.addStudent(student)) {
            System.out.println("[SUCCESS] Student added successfully!");
        }
    }

    // ─── 2. View All Students ──────────────────────────────────────────────────
    private static void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        ArrayList<Student> students = FileHandler.loadAll();
        if (students.isEmpty()) {
            System.out.println("[INFO] No student records found.");
            return;
        }
        printTable(students);
        System.out.println("Total: " + students.size() + " student(s)");
    }

    // ─── 3. Search Student ─────────────────────────────────────────────────────
    private static void searchStudent() {
        System.out.println("\n--- Search Student ---");
        int id = readInt("Enter Student ID to search: ");
        Student s = FileHandler.searchById(id);
        if (s != null) {
            System.out.println("\n+-------+----------------------+--------+");
            System.out.println("| ID    | Name                 | Marks  |");
            System.out.println("+-------+----------------------+--------+");
            System.out.println(s);
            System.out.println("+-------+----------------------+--------+");
        } else {
            System.out.println("[INFO] No student found with ID: " + id);
        }
    }

    // ─── 4. Update Student ────────────────────────────────────────────────────
    private static void updateStudent() {
        System.out.println("\n--- Update Student ---");
        int id = readInt("Enter Student ID to update: ");

        Student existing = FileHandler.searchById(id);
        if (existing == null) {
            System.out.println("[ERROR] Student with ID " + id + " not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.print("New Name (press Enter to keep '" + existing.getName() + "'): ");
        String newName = sc.nextLine().trim();

        double newMarks = -1;
        String marksInput;
        while (true) {
            System.out.print("New Marks (press Enter to keep " + existing.getMarks() + "): ");
            marksInput = sc.nextLine().trim();
            if (marksInput.isEmpty()) { newMarks = -1; break; }
            try {
                newMarks = Double.parseDouble(marksInput);
                if (newMarks < 0 || newMarks > 100) {
                    System.out.println("[RETRY] Marks must be between 0 and 100.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("[RETRY] Invalid number.");
            }
        }

        if (FileHandler.updateStudent(id, newName, newMarks)) {
            System.out.println("[SUCCESS] Student updated successfully!");
        }
    }

    // ─── 5. Delete Student ────────────────────────────────────────────────────
    private static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int id = readInt("Enter Student ID to delete: ");
        System.out.print("Are you sure you want to delete ID " + id + "? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (confirm.equals("yes")) {
            if (FileHandler.deleteStudent(id)) {
                System.out.println("[SUCCESS] Student deleted successfully!");
            }
        } else {
            System.out.println("[INFO] Delete cancelled.");
        }
    }

    // ─── 6. Advanced Features ─────────────────────────────────────────────────
    private static void advancedFeatures() {
        System.out.println("\n┌────────────────────────────┐");
        System.out.println("│     ADVANCED FEATURES      │");
        System.out.println("├────────────────────────────┤");
        System.out.println("│  1. Sort by Marks          │");
        System.out.println("│  2. Show Topper            │");
        System.out.println("│  3. Count Total Students   │");
        System.out.println("│  4. Export to Text File    │");
        System.out.println("│  5. Back                   │");
        System.out.println("└────────────────────────────┘");

        int choice = readInt("Enter choice: ");
        switch (choice) {
            case 1 -> {
                ArrayList<Student> sorted = FileHandler.sortedByMarks();
                System.out.println("\n--- Students Sorted by Marks (High to Low) ---");
                if (sorted.isEmpty()) System.out.println("[INFO] No records.");
                else printTable(sorted);
            }
            case 2 -> {
                Student topper = FileHandler.getTopper();
                if (topper == null) System.out.println("[INFO] No records.");
                else System.out.println("\n[TOPPER] " + topper.getName() + " | Marks: " + topper.getMarks());
            }
            case 3 -> System.out.println("\n[INFO] Total students: " + FileHandler.loadAll().size());
            case 4 -> FileHandler.exportToText();
            case 5 -> { /* back */ }
            default -> System.out.println("[ERROR] Invalid option.");
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private static void printTable(ArrayList<Student> students) {
        System.out.println("+-------+----------------------+--------+");
        System.out.println("| ID    | Name                 | Marks  |");
        System.out.println("+-------+----------------------+--------+");
        for (Student s : students) System.out.println(s);
        System.out.println("+-------+----------------------+--------+");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[RETRY] Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[RETRY] Please enter a valid number.");
            }
        }
    }
}
