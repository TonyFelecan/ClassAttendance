package org.example.classattendance.service;

import org.example.classattendance.entity.Course;
import org.example.classattendance.entity.Student;
import org.example.classattendance.repository.CourseRepository;
import org.example.classattendance.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public DataInitializer(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        // Initialize sample courses if none exist
        if (courseRepository.count() == 0) {
            Course cs101 = new Course();
            cs101.setCourseCode("CS101");
            cs101.setCourseName("Introduction to Computer Science");
            cs101.setProfessorName("Dr. Smith");
            courseRepository.save(cs101);

            Course math201 = new Course();
            math201.setCourseCode("MATH201");
            math201.setCourseName("Calculus II");
            math201.setProfessorName("Dr. Johnson");
            courseRepository.save(math201);

            Course eng102 = new Course();
            eng102.setCourseCode("ENG102");
            eng102.setCourseName("English Composition");
            eng102.setProfessorName("Prof. Williams");
            courseRepository.save(eng102);

            System.out.println("✓ Sample courses initialized");
        }

        // Initialize sample students if none exist
        if (studentRepository.count() == 0) {
            Student student1 = new Student();
            student1.setStudentId("STU001");
            student1.setFirstName("John");
            student1.setLastName("Doe");
            student1.setEmail("doe.john@student.utcluj.ro");
            studentRepository.save(student1);

            Student student2 = new Student();
            student2.setStudentId("STU002");
            student2.setFirstName("Jane");
            student2.setLastName("Smith");
            student2.setEmail("smith.jane@student.utcluj.ro");
            studentRepository.save(student2);

            Student student3 = new Student();
            student3.setStudentId("STU003");
            student3.setFirstName("Bob");
            student3.setLastName("Wilson");
            student3.setEmail("wilson.bob@student.utcluj.ro");
            studentRepository.save(student3);

            Student student4 = new Student();
            student4.setStudentId("STU004");
            student4.setFirstName("Alice");
            student4.setLastName("Brown");
            student4.setEmail("brown.alice@student.utcluj.ro");
            studentRepository.save(student4);

            System.out.println("✓ Sample students initialized");
        }
    }
}

