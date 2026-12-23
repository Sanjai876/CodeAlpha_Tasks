import java.util.*;

public class StudentGradeTracker {
    record Student(String name, double grade) {}
    static final Scanner in = new Scanner(System.in);
    static final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        while (true) {
            System.out.print("\n1.Add  2.Report  3.Remove  4.Exit\nChoice: ");
            switch (in.nextLine().trim()) {
                case "1" -> add();
                case "2" -> report();
                case "3" -> remove();
                case "4" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void add() {
        System.out.print("Name: ");
        String name = in.nextLine().trim();
        System.out.print("Grade (0-100): ");
        try {
            double g = Double.parseDouble(in.nextLine().trim());
            if (name.isEmpty() || !(g >= 0 && g <= 100)) System.out.println("Invalid name or grade.");
            else students.add(new Student(name, g));
        } catch (NumberFormatException e) {
            System.out.println("Grade must be a number.");
        }
    }

    static void remove() {
        System.out.print("Name to remove: ");
        String name = in.nextLine().trim();
        boolean ok = students.removeIf(s -> s.name().equalsIgnoreCase(name));
        System.out.println(ok ? "Removed." : "Not found.");
    }

    static void report() {
        if (students.isEmpty()) { System.out.println("No students yet."); return; }
        DoubleSummaryStatistics st = students.stream().mapToDouble(Student::grade).summaryStatistics();
        System.out.println("\n--- Summary Report ---");
        for (Student s : students) System.out.printf("%-20s %6.2f%n", s.name(), s.grade());
        System.out.printf("Students: %d%nAverage: %.2f%nHighest: %.2f%nLowest: %.2f%n",
                st.getCount(), st.getAverage(), st.getMax(), st.getMin());
    }
}
