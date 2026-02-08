package it.spaceschool.service;

import it.spaceschool.dao.StudentDAO;
import it.spaceschool.model.Student;

import java.util.Objects;

public class StudentService {

    // ===== Constants (remove magic strings) =====
    private static final String BIRTH_DATE_REQUIRED_MSG = "Birth date is required";
    private static final String BIRTH_DATE_FORMAT_MSG = "Birth date must be in format DD/MM/YYYY";
    private static final String BIRTH_DATE_REGEX = "\\d{2}/\\d{2}/\\d{4}";
    private static final String USER_NOT_FOUND_MSG = "User not found";
    private static final String WRONG_PASSWORD_MSG = "Wrong password";
    private static final String MOTIVATION_REQUIRED_MSG = "Motivation letter is required";

    // ===========================================

    private final StudentDAO studentDAO;
    private final EmailService emailService;

    // Production constructor
    public StudentService(StudentDAO studentDAO) {
        this(studentDAO, new EmailService());
    }

    // Injectable constructor (for tests)
    public StudentService(StudentDAO studentDAO, EmailService emailService) {
        this.studentDAO = Objects.requireNonNull(studentDAO, "StudentDAO cannot be null");
        this.emailService = Objects.requireNonNull(emailService, "EmailService cannot be null");
    }

    // Use case: Register
    public void register(Student student) {
        Objects.requireNonNull(student, "Student cannot be null");

        // Birth date required
        if (student.getBirthDate() == null || student.getBirthDate().isBlank()) {
            throw new IllegalArgumentException(BIRTH_DATE_REQUIRED_MSG);
        }

        // Birth date format validation
        String bd = student.getBirthDate().trim();
        if (!bd.matches(BIRTH_DATE_REGEX)) {
            throw new IllegalArgumentException(BIRTH_DATE_FORMAT_MSG);
        }

        // Unique username
        if (studentDAO.findByUsername(student.getUsername()).isPresent()) {
            throw new IllegalStateException("Username already exists: " + student.getUsername());
        }

        // Unique email
        if (studentDAO.findByEmail(student.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already exists: " + student.getEmail());
        }

        // Motivation letter mandatory
        String path = student.getMotivationLetterPath();
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException(MOTIVATION_REQUIRED_MSG);
        }

        studentDAO.save(student);
    }

    // Use case: Login
    public Student login(String username, String password) {
        Student student = studentDAO.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND_MSG));

        if (!student.passwordMatches(password)) {
            throw new IllegalArgumentException(WRONG_PASSWORD_MSG);
        }

        return student;
    }

    // Use case: Enroll
    public void enrollCourse(Student student, String courseId) {
        student.enroll(courseId);
        studentDAO.update(student);
        emailService.sendCourseRegistrationEmail(student, courseId);
    }
}