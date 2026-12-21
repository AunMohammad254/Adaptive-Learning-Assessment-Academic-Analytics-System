package com.adaptivelearning.repository;

import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.util.PasswordHasher;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds fictional demo data on first run when the database is empty (SRS 2.5, NFR-07).
 * Demo credentials:
 *   admin / admin123
 *   teacher1 / teacher123, teacher2 / teacher123
 *   student1 / student123, student2 / student123, student3 / student123
 */
public class DemoDataSeeder {
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final QuestionRepository questionRepo;
    private final QuizRepository quizRepo;
    private final AttemptRepository attemptRepo;
    private final AnswerRepository answerRepo;
    private final ActivityLogRepository activityLogRepo;

    public DemoDataSeeder(UserRepository userRepo, CourseRepository courseRepo,
                          EnrollmentRepository enrollmentRepo, QuestionRepository questionRepo,
                          QuizRepository quizRepo, AttemptRepository attemptRepo,
                          AnswerRepository answerRepo, ActivityLogRepository activityLogRepo) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.questionRepo = questionRepo;
        this.quizRepo = quizRepo;
        this.attemptRepo = attemptRepo;
        this.answerRepo = answerRepo;
        this.activityLogRepo = activityLogRepo;
    }

    public void seedIfEmpty() {
        if (userRepo.count() > 0) {
            return;
        }

        // 1. Fictional users (NFR-05 hashed passwords, NFR-07 fictional names)
        User admin = userRepo.save(new User(null, "admin", PasswordHasher.hash("admin123"), "System Administrator", Role.ADMIN, true));
        User teacher1 = userRepo.save(new User(null, "teacher1", PasswordHasher.hash("teacher123"), "Dr. Sara Malik", Role.TEACHER, true));
        User teacher2 = userRepo.save(new User(null, "teacher2", PasswordHasher.hash("teacher123"), "Prof. Tariq Aziz", Role.TEACHER, true));
        User student1 = userRepo.save(new User(null, "student1", PasswordHasher.hash("student123"), "Amina Shah", Role.STUDENT, true));
        User student2 = userRepo.save(new User(null, "student2", PasswordHasher.hash("student123"), "Omar Farooq", Role.STUDENT, true));
        User student3 = userRepo.save(new User(null, "student3", PasswordHasher.hash("student123"), "Hina Noor", Role.STUDENT, true));
        userRepo.save(new User(null, "inactive_student", PasswordHasher.hash("student123"), "Bilal Inactive", Role.STUDENT, false));

        // 2. Courses
        Course cs201 = courseRepo.save(new Course(null, "CS201", "Object-Oriented Programming",
                "Encapsulation, inheritance, polymorphism, interfaces, and design patterns in Java.", teacher1.getId(), false));
        Course cs205 = courseRepo.save(new Course(null, "CS205", "Database Systems",
                "Relational modeling, SQL queries, normalization, and transactions.", teacher1.getId(), false));
        Course cs301 = courseRepo.save(new Course(null, "CS301", "Software Engineering",
                "Requirements engineering, UML modeling, testing, and quality assurance.", teacher2.getId(), false));

        // 3. Enrollments
        LocalDateTime enrolledTime = LocalDateTime.now().minusDays(14);
        for (User s : List.of(student1, student2, student3)) {
            enrollmentRepo.save(new Enrollment(null, s.getId(), cs201.getId(), enrolledTime));
            enrollmentRepo.save(new Enrollment(null, s.getId(), cs205.getId(), enrolledTime));
        }
        enrollmentRepo.save(new Enrollment(null, student1.getId(), cs301.getId(), enrolledTime));

        // 4. Question Bank for CS201 (multiple topics & types so weak-topic practice has 3+ questions)
        Question q1 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which Java keyword prevents a method from being overridden in a subclass?",
                "Inheritance", Difficulty.MEDIUM, 2.0,
                List.of("static", "final", "abstract", "protected"), 1));
        Question q2 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "An abstract class in Java can declare instance fields and constructors.",
                "Abstraction", Difficulty.EASY, 2.0, true));
        Question q3 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which mechanism enables dynamic method dispatch at runtime?",
                "Polymorphism", Difficulty.MEDIUM, 2.0,
                List.of("Method overloading", "Method overriding", "Private fields", "Static imports"), 1));
        Question q4 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "A Java class can implement multiple interfaces at the same time.",
                "Polymorphism", Difficulty.EASY, 2.0, true));
        Question q5 = questionRepo.save(new ShortAnswerQuestion(null, cs201.getId(),
                "Explain runtime polymorphism and provide one short Java example.",
                "Polymorphism", Difficulty.HARD, 5.0,
                new Rubric(List.of(
                        new RubricCriterion("Accurate definition of dynamic dispatch", 3.0),
                        new RubricCriterion("Valid Java code example", 2.0)
                ))));
        Question q6 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which access modifier restricts a field strictly to its declaring class?",
                "Encapsulation", Difficulty.EASY, 2.0,
                List.of("public", "protected", "private", "package-private"), 2));
        Question q7 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "In composition, the child object's lifecycle is tied to the parent object.",
                "Inheritance", Difficulty.MEDIUM, 2.0, true));
        Question q8 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "What happens if a concrete subclass does not implement all abstract methods?",
                "Polymorphism", Difficulty.HARD, 3.0,
                List.of("Compiles with warning", "Compilation error", "Runtime NullPointerException", "Returns null"), 1));

        // Questions for CS205
        Question db1 = questionRepo.save(new MCQQuestion(null, cs205.getId(),
                "Which normal form eliminates transitive dependencies on non-key attributes?",
                "Normalization", Difficulty.MEDIUM, 2.0,
                List.of("1NF", "2NF", "3NF", "UNF"), 2));
        Question db2 = questionRepo.save(new TrueFalseQuestion(null, cs205.getId(),
                "A FOREIGN KEY constraint ensures referential integrity between tables.",
                "Keys & Integrity", Difficulty.EASY, 2.0, true));
        Question db3 = questionRepo.save(new ShortAnswerQuestion(null, cs205.getId(),
                "Explain the difference between INNER JOIN and LEFT JOIN.",
                "SQL Joins", Difficulty.MEDIUM, 4.0,
                new Rubric(List.of(
                        new RubricCriterion("Explains INNER JOIN matching rows", 2.0),
                        new RubricCriterion("Explains LEFT JOIN unmatched rows with NULL", 2.0)
                ))));

        // 5. Quizzes
        LocalDateTime now = LocalDateTime.now();
        Quiz oopQuiz1 = new Quiz(null, cs201.getId(), "OOP Fundamentals Quiz 1", 20,
                now.minusDays(5), now.plusDays(14), QuizStatus.PUBLISHED);
        oopQuiz1.setQuestions(List.of(q1, q2, q3, q6));
        oopQuiz1 = quizRepo.save(oopQuiz1);

        Quiz oopQuiz2 = new Quiz(null, cs201.getId(), "Polymorphism & Design Quiz", 25,
                now.minusDays(2), now.plusDays(14), QuizStatus.PUBLISHED);
        oopQuiz2.setQuestions(List.of(q3, q4, q5));
        oopQuiz2 = quizRepo.save(oopQuiz2);

        Quiz dbQuiz1 = new Quiz(null, cs205.getId(), "SQL & Normalization Check", 15,
                now.minusDays(1), now.plusDays(14), QuizStatus.PUBLISHED);
        dbQuiz1.setQuestions(List.of(db1, db2, db3));
        dbQuiz1 = quizRepo.save(dbQuiz1);

        // 6. Seed realistic Attempts so dashboards, analytics & marking queue have rich demo data
        // Student 1 on oopQuiz1: gets q1(2), q2(2), misses q3(0 -> Polymorphism weak), gets q6(2) => 6/8 (75%)
        Attempt a1 = attemptRepo.save(new Attempt(null, oopQuiz1.getId(), student1.getId(),
                now.minusDays(2), now.minusDays(2).plusMinutes(10), AttemptStatus.GRADED, 6.0, 8.0));
        answerRepo.save(new Answer(null, a1.getId(), q1.getId(), "1", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a1.getId(), q2.getId(), "true", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a1.getId(), q3.getId(), "0", 0.0, 2.0, AnswerStatus.AUTO_GRADED, "Incorrect"));
        answerRepo.save(new Answer(null, a1.getId(), q6.getId(), "2", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));

        // Student 2 on oopQuiz1: 8/8 (100%)
        Attempt a2 = attemptRepo.save(new Attempt(null, oopQuiz1.getId(), student2.getId(),
                now.minusDays(2), now.minusDays(2).plusMinutes(8), AttemptStatus.GRADED, 8.0, 8.0));
        answerRepo.save(new Answer(null, a2.getId(), q1.getId(), "1", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a2.getId(), q2.getId(), "true", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a2.getId(), q3.getId(), "1", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a2.getId(), q6.getId(), "2", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));

        // Student 3 on oopQuiz1: 2/8 (25% - FAIL)
        Attempt a3 = attemptRepo.save(new Attempt(null, oopQuiz1.getId(), student3.getId(),
                now.minusDays(1), now.minusDays(1).plusMinutes(12), AttemptStatus.GRADED, 2.0, 8.0));
        answerRepo.save(new Answer(null, a3.getId(), q1.getId(), "0", 0.0, 2.0, AnswerStatus.AUTO_GRADED, "Incorrect"));
        answerRepo.save(new Answer(null, a3.getId(), q2.getId(), "false", 0.0, 2.0, AnswerStatus.AUTO_GRADED, "Incorrect"));
        answerRepo.save(new Answer(null, a3.getId(), q3.getId(), "0", 0.0, 2.0, AnswerStatus.AUTO_GRADED, "Incorrect"));
        answerRepo.save(new Answer(null, a3.getId(), q6.getId(), "2", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));

        // Student 2 on oopQuiz2: Waiting for teacher rubric marking on q5 (FR-13 demo queue!)
        Attempt a4 = attemptRepo.save(new Attempt(null, oopQuiz2.getId(), student2.getId(),
                now.minusHours(4), now.minusHours(3), AttemptStatus.WAITING_FOR_TEACHER, 4.0, 9.0));
        answerRepo.save(new Answer(null, a4.getId(), q3.getId(), "1", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a4.getId(), q4.getId(), "true", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, a4.getId(), q5.getId(),
                "Runtime polymorphism uses dynamic dispatch so a superclass reference invokes the subclass overridden method, e.g., Question q = new MCQQuestion(); q.grade(ans);",
                null, 5.0, AnswerStatus.WAITING_FOR_TEACHER, null));

        // 7. Activity Log seed
        activityLogRepo.save(new ActivityLog(null, admin.getId(), admin.getUsername(), "SEED_DEMO",
                "Initialized fictional demo dataset on first run", now.minusDays(5)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "PUBLISH_QUIZ",
                "Published quiz: OOP Fundamentals Quiz 1", now.minusDays(5)));
        activityLogRepo.save(new ActivityLog(null, student2.getId(), student2.getUsername(), "SUBMIT_ATTEMPT",
                "Submitted attempt for Polymorphism & Design Quiz", now.minusHours(3)));
    }
}
