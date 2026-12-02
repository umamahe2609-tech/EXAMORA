package com.exam.onlineexam.config;

import com.exam.onlineexam.entity.Admin;
import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.entity.Question;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.AdminRepository;
import com.exam.onlineexam.repository.ExamRepository;
import com.exam.onlineexam.repository.QuestionRepository;
import com.exam.onlineexam.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            AdminRepository adminRepository,
            UserRepository userRepository,
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Seed default Admin if not present
        if (adminRepository.findByEmail("admin@exam.com").isEmpty()) {
            Admin admin = new Admin(
                    "System Administrator",
                    "admin@exam.com",
                    passwordEncoder.encode("admin123")
            );
            adminRepository.save(admin);
            System.out.println("Default admin created: admin@exam.com / admin123");
        }

        // Seed default Student if not present
        if (userRepository.findByEmail("student@exam.com").isEmpty()) {
            User student = new User(
                    "Sample Student",
                    "student@exam.com",
                    passwordEncoder.encode("student123"),
                    "STUDENT"
            );
            userRepository.save(student);
            System.out.println("Default student created: student@exam.com / student123");
        }

        // Seed sample Exams and Questions if none exist
        if (examRepository.count() == 0) {
            // Exam 1: Java Core
            Exam javaExam = new Exam(
                    "Java & Object-Oriented Programming",
                    "Test your core knowledge of Java syntax, data types, OOP principles, and basic exception handling.",
                    10 // 10 minutes
            );
            javaExam = examRepository.save(javaExam);

            questionRepository.save(new Question(
                    "Which of the following is NOT a Java primitive data type?",
                    "int",
                    "String",
                    "boolean",
                    "double",
                    "B",
                    javaExam
            ));

            questionRepository.save(new Question(
                    "What is the default value of a boolean variable in Java?",
                    "true",
                    "false",
                    "null",
                    "0",
                    "B",
                    javaExam
            ));

            questionRepository.save(new Question(
                    "Which keyword is used to inherit a class in Java?",
                    "implements",
                    "inherits",
                    "extends",
                    "instanceof",
                    "C",
                    javaExam
            ));

            questionRepository.save(new Question(
                    "Which concept of OOP is achieved through method overloading and method overriding?",
                    "Encapsulation",
                    "Abstraction",
                    "Polymorphism",
                    "Inheritance",
                    "C",
                    javaExam
            ));

            questionRepository.save(new Question(
                    "Which collection class does NOT allow duplicate elements?",
                    "ArrayList",
                    "LinkedList",
                    "HashSet",
                    "Vector",
                    "C",
                    javaExam
            ));

            // Exam 2: Web Development Fundamentals
            Exam webExam = new Exam(
                    "Web Development Fundamentals",
                    "Comprehensive quiz on HTML5 semantics, modern CSS3 styling, and JavaScript logic fundamentals.",
                    15 // 15 minutes
            );
            webExam = examRepository.save(webExam);

            questionRepository.save(new Question(
                    "Which HTML5 tag is used to define an independent, self-contained section of content?",
                    "<section>",
                    "<article>",
                    "<div>",
                    "<aside>",
                    "B",
                    webExam
            ));

            questionRepository.save(new Question(
                    "Which CSS property controls the spacing between content and its border?",
                    "margin",
                    "padding",
                    "spacing",
                    "border-spacing",
                    "B",
                    webExam
            ));

            questionRepository.save(new Question(
                    "Which statement correctly creates a constant variable in JavaScript?",
                    "constant x = 10;",
                    "const x = 10;",
                    "var constant x = 10;",
                    "let final x = 10;",
                    "B",
                    webExam
            ));

            questionRepository.save(new Question(
                    "What does the acronym HTTP stand for?",
                    "Hyper Transfer Text Protocol",
                    "High Text Transfer Protocol",
                    "Hypertext Transfer Protocol",
                    "Hyperlink Text Transformation Process",
                    "C",
                    webExam
            ));

            System.out.println("Sample exams and questions seeded successfully.");
        }
    }
}
