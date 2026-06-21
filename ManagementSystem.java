package StudentMANAGEMENT;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ManagementSystem {
    private List<Student> students = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<Enrollment> enrollments = new ArrayList<>();
    private static int nextStudentId = 1;

    public static void main(String[] args) {
        // You need to create instances of the other classes for this to run
        ManagementSystem system = new ManagementSystem();
        system.run();
    }
    
    // The main run() method with the menu is the same as before...
    public void run() {
        Scanner scanner = new Scanner(System.in);
        while (true) {

            System.out.println("1. Add New Student");
            System.out.println("2. Add New Course");
            System.out.println("3. Enroll Student in Course");
            System.out.println("4. View Student's Enrolled Courses");
            System.out.println("5. View Course's Enrolled Students");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {
                case 1: addStudent(scanner); break;
                case 2: addCourse(scanner); break;
                case 3: enrollStudent(scanner); break;
                case 4: viewStudentCourses(scanner); break;
                case 5: viewCourseStudents(scanner); break;
                case 6:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }


    private void enrollStudent(Scanner scanner) {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine();
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Error: Student not found.");
            return;
        }

        System.out.print("Enter course code: ");
        String courseCode = scanner.nextLine();
        Course course = findCourseByCode(courseCode);
        if (course == null) {
            System.out.println("Error: Course not found.");
            return;
        }

        // --- NEW LOGIC: Check capacity against the central enrollment list ---
        long currentEnrollment = enrollments.stream()
                .filter(e -> e.getCourse().equals(course))
                .count();

        if (currentEnrollment >= course.getCapacity()) {
            System.out.println("Error: Failed to enroll. The course is full.");
            return;
        }

        Enrollment newEnrollment = new Enrollment(student, course);
        enrollments.add(newEnrollment);
        System.out.println("Student enrolled successfully on " + newEnrollment.getEnrollmentDate());
    }

    private void viewStudentCourses(Scanner scanner) {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine();
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Error: Student not found.");
            return;
        }
        System.out.println("\nCourses for " + student.getName() + "");
        
        List<Course> enrolledCourses = enrollments.stream()
                .filter(e -> e.getStudent().equals(student))
                .map(Enrollment::getCourse)
                .collect(Collectors.toList());

        if (enrolledCourses.isEmpty()) {
            System.out.println("  No courses enrolled.");
        } else {
            enrolledCourses.forEach(course -> System.out.println("  - " + course));
        }
    }

    private void viewCourseStudents(Scanner scanner) {
        System.out.print("Enter course code: ");
        String courseCode = scanner.nextLine();
        Course course = findCourseByCode(courseCode);
        if (course == null) {
            System.out.println("Error: Course not found.");
            return;
        }
        System.out.println("\n--- Roster for " + course.getCourseName() + " ---");
        
        List<Student> enrolledStudents = enrollments.stream()
                .filter(e -> e.getCourse().equals(course))
                .map(Enrollment::getStudent)
                .collect(Collectors.toList());
        
        if (enrolledStudents.isEmpty()) {
            System.out.println("  No students enrolled.");
        } else {
            enrolledStudents.forEach(student -> System.out.println("  - " + student));
        }
    }
    
    private void addStudent(Scanner scanner) {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();
        String studentId = "S" + String.format("%03d", nextStudentId++);
        students.add(new Student(studentId, name));
        System.out.println("Student added successfully! ID: " + studentId);
    }
    
    private void addCourse(Scanner scanner) {
        System.out.print("Enter course code (e.g., CS101): ");
        String code = scanner.nextLine();
        System.out.print("Enter course name: ");
        String name = scanner.nextLine();
        System.out.print("Enter course capacity: ");
        int capacity = scanner.nextInt();
        scanner.nextLine();
        courses.add(new Course(code, name, capacity));
        System.out.println("Course added successfully!");
    }

    private Student findStudentById(String id) {
        return students.stream().filter(s -> s.getStudentId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    private Course findCourseByCode(String code) {
        return courses.stream().filter(c -> c.getCourseCode().equalsIgnoreCase(code)).findFirst().orElse(null);
    }
}
