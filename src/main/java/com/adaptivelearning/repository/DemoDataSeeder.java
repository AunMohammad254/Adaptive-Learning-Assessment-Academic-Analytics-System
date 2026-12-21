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
 * Seeds a rich, fictional demo dataset on first run when the database is empty (SRS 2.5, NFR-07).
 * Includes multiple roles, active & archived courses, 36+ questions across MCQ/TF/ShortAnswer,
 * draft/open/upcoming/closed quizzes, 25+ attempts spread over 28 days for heatmaps & charts,
 * 6 pending short answers for rubric marking, and rich activity logs.
 *
 * Demo credentials:
 *   admin / admin123
 *   teacher1 / teacher123, teacher2 / teacher123, teacher3 / teacher123
 *   student1 / student123 .. student8 / student123 (plus inactive_student / student123)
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

        // 1. Fictional Users (NFR-05 hashed passwords, NFR-07 fictional names)
        String adminHash = PasswordHasher.hash("admin123");
        String teacherHash = PasswordHasher.hash("teacher123");
        String studentHash = PasswordHasher.hash("student123");

        User admin = userRepo.save(new User(null, "admin", adminHash, "System Administrator", Role.ADMIN, true));
        User admin2 = userRepo.save(new User(null, "registrar", adminHash, "Nadia Qureshi", Role.ADMIN, true));

        User teacher1 = userRepo.save(new User(null, "teacher1", teacherHash, "Dr. Sara Malik", Role.TEACHER, true));
        User teacher2 = userRepo.save(new User(null, "teacher2", teacherHash, "Prof. Tariq Aziz", Role.TEACHER, true));
        User teacher3 = userRepo.save(new User(null, "teacher3", teacherHash, "Dr. Kamran Siddiqui", Role.TEACHER, true));

        User s1 = userRepo.save(new User(null, "student1", studentHash, "Amina Shah", Role.STUDENT, true));
        User s2 = userRepo.save(new User(null, "student2", studentHash, "Omar Farooq", Role.STUDENT, true));
        User s3 = userRepo.save(new User(null, "student3", studentHash, "Hina Noor", Role.STUDENT, true));
        User s4 = userRepo.save(new User(null, "student4", studentHash, "Zainab Raza", Role.STUDENT, true));
        User s5 = userRepo.save(new User(null, "student5", studentHash, "Hamza Iqbal", Role.STUDENT, true));
        User s6 = userRepo.save(new User(null, "student6", studentHash, "Mariam Javed", Role.STUDENT, true));
        User s7 = userRepo.save(new User(null, "student7", studentHash, "Usman Tariq", Role.STUDENT, true));
        User s8 = userRepo.save(new User(null, "student8", studentHash, "Sana Khalid", Role.STUDENT, true));
        userRepo.save(new User(null, "inactive_student", studentHash, "Bilal Inactive", Role.STUDENT, false));

        List<User> activeStudents = List.of(s1, s2, s3, s4, s5, s6, s7, s8);

        // 2. Courses (5 active + 1 archived to demonstrate FR-03)
        Course cs201 = courseRepo.save(new Course(null, "CS201", "Object-Oriented Programming",
                "Encapsulation, inheritance, polymorphism, interfaces, SOLID principles, and JavaFX architecture.", teacher1.getId(), false));
        Course cs205 = courseRepo.save(new Course(null, "CS205", "Database Systems",
                "Relational modeling, ER diagrams, SQL queries, normalization (1NF–3NF), and indexing.", teacher1.getId(), false));
        Course cs210 = courseRepo.save(new Course(null, "CS210", "Data Structures & Algorithms",
                "Lists, trees, heaps, hash tables, sorting algorithms, and Big-O complexity analysis.", teacher1.getId(), false));
        Course cs301 = courseRepo.save(new Course(null, "CS301", "Software Engineering",
                "Requirements engineering, UML modeling, layered architecture, and JUnit testing.", teacher2.getId(), false));
        Course cs305 = courseRepo.save(new Course(null, "CS305", "Computer Networks",
                "OSI & TCP/IP models, routing protocols, HTTP/DNS, and transport-layer reliability.", teacher3.getId(), false));
        Course cs100Old = courseRepo.save(new Course(null, "CS100", "Legacy Computing Basics (Archived)",
                "Archived introductory course hidden from students (FR-03 demonstration).", teacher1.getId(), true));

        // 3. Enrollments
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < activeStudents.size(); i++) {
            User st = activeStudents.get(i);
            LocalDateTime enrolledAt = now.minusDays(30 - i);
            enrollmentRepo.save(new Enrollment(null, st.getId(), cs201.getId(), enrolledAt));
            enrollmentRepo.save(new Enrollment(null, st.getId(), cs205.getId(), enrolledAt));
            if (i < 6) {
                enrollmentRepo.save(new Enrollment(null, st.getId(), cs210.getId(), enrolledAt));
            }
            if (i < 5) {
                enrollmentRepo.save(new Enrollment(null, st.getId(), cs301.getId(), enrolledAt));
            }
            if (i % 2 == 0) {
                enrollmentRepo.save(new Enrollment(null, st.getId(), cs305.getId(), enrolledAt));
            }
        }
        enrollmentRepo.save(new Enrollment(null, s1.getId(), cs100Old.getId(), now.minusDays(60)));

        // 4. Rich Question Bank (36+ Questions across MCQ, True/False, Short Answer)
        // --- CS201: Object-Oriented Programming (14 questions) ---
        Question oop1 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which Java keyword prevents a method from being overridden in a subclass?",
                "Inheritance", Difficulty.MEDIUM, 2.0,
                List.of("static", "final", "abstract", "protected"), 1));
        Question oop2 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "An abstract class in Java can declare instance fields and constructors.",
                "Abstraction", Difficulty.EASY, 2.0, true));
        Question oop3 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which mechanism enables dynamic method dispatch at runtime?",
                "Polymorphism", Difficulty.MEDIUM, 2.0,
                List.of("Method overloading", "Method overriding", "Private fields", "Static imports"), 1));
        Question oop4 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "A Java class can implement multiple interfaces at the same time.",
                "Polymorphism", Difficulty.EASY, 2.0, true));
        Question oop5 = questionRepo.save(new ShortAnswerQuestion(null, cs201.getId(),
                "Explain runtime polymorphism and provide one short Java example.",
                "Polymorphism", Difficulty.HARD, 5.0,
                new Rubric(List.of(
                        new RubricCriterion("Accurate definition of dynamic dispatch", 3.0),
                        new RubricCriterion("Valid Java code example", 2.0)
                ))));
        Question oop6 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which access modifier restricts a field strictly to its declaring class?",
                "Encapsulation", Difficulty.EASY, 2.0,
                List.of("public", "protected", "private", "package-private"), 2));
        Question oop7 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "In composition, the child object's lifecycle is tied to the parent object.",
                "Inheritance", Difficulty.MEDIUM, 2.0, true));
        Question oop8 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "What happens if a concrete subclass does not implement all abstract methods?",
                "Polymorphism", Difficulty.HARD, 3.0,
                List.of("Compiles with warning", "Compilation error", "Runtime NullPointerException", "Returns null"), 1));
        Question oop9 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which OOP relationship represents a strong 'owns-a' lifecycle dependency?",
                "Design Patterns", Difficulty.MEDIUM, 2.0,
                List.of("Association", "Aggregation", "Composition", "Dependency"), 2));
        Question oop10 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "Method overloading is resolved at compile time rather than runtime.",
                "Polymorphism", Difficulty.MEDIUM, 2.0, true));
        Question oop11 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Which keyword calls the immediate superclass constructor?",
                "Inheritance", Difficulty.EASY, 2.0,
                List.of("this()", "super()", "parent()", "base()"), 1));
        Question oop12 = questionRepo.save(new ShortAnswerQuestion(null, cs201.getId(),
                "Compare aggregation and composition with one real-world software example.",
                "Design Patterns", Difficulty.HARD, 5.0,
                new Rubric(List.of(
                        new RubricCriterion("Clear distinction in object lifecycles", 3.0),
                        new RubricCriterion("Relevant example for both", 2.0)
                ))));
        Question oop13 = questionRepo.save(new MCQQuestion(null, cs201.getId(),
                "Why should fields be kept private with controlled getters/setters?",
                "Encapsulation", Difficulty.EASY, 2.0,
                List.of("Faster compilation", "Enforces invariants and hides internal state", "Allows multiple inheritance", "Removes need for constructors"), 1));
        Question oop14 = questionRepo.save(new TrueFalseQuestion(null, cs201.getId(),
                "An interface in Java can be instantiated directly using the 'new' keyword.",
                "Abstraction", Difficulty.EASY, 2.0, false));

        // --- CS205: Database Systems (10 questions) ---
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
        Question db4 = questionRepo.save(new MCQQuestion(null, cs205.getId(),
                "Which SQL clause filters grouped aggregate results?",
                "SQL Queries", Difficulty.MEDIUM, 2.0,
                List.of("WHERE", "HAVING", "ORDER BY", "DISTINCT"), 1));
        Question db5 = questionRepo.save(new TrueFalseQuestion(null, cs205.getId(),
                "Every table in Third Normal Form (3NF) is automatically in Second Normal Form (2NF).",
                "Normalization", Difficulty.EASY, 2.0, true));
        Question db6 = questionRepo.save(new MCQQuestion(null, cs205.getId(),
                "What does a UNIQUE(student_id, course_id) constraint prevent?",
                "Keys & Integrity", Difficulty.EASY, 2.0,
                List.of("NULL values in course title", "Duplicate enrollments for the same student and course", "Deleting a course", "Sorting results"), 1));
        Question db7 = questionRepo.save(new MCQQuestion(null, cs205.getId(),
                "Which anomaly is removed by decomposing partial dependencies in 2NF?",
                "Normalization", Difficulty.HARD, 3.0,
                List.of("Redundant non-key data tied to part of a composite key", "Syntax errors", "Deadlocks", "Missing indexes"), 0));
        Question db8 = questionRepo.save(new ShortAnswerQuestion(null, cs205.getId(),
                "Why do database indexes speed up SELECT searches but slightly slow down INSERTs?",
                "Indexing", Difficulty.HARD, 5.0,
                new Rubric(List.of(
                        new RubricCriterion("Explains B-Tree lookup speedup", 3.0),
                        new RubricCriterion("Explains index maintenance cost on writes", 2.0)
                ))));
        Question db9 = questionRepo.save(new TrueFalseQuestion(null, cs205.getId(),
                "In SQLite, PRAGMA foreign_keys = ON must be enabled per connection to enforce FKs.",
                "Keys & Integrity", Difficulty.MEDIUM, 2.0, true));
        Question db10 = questionRepo.save(new MCQQuestion(null, cs205.getId(),
                "Which ACID property guarantees that a failed transaction leaves no partial writes?",
                "Transactions", Difficulty.MEDIUM, 2.0,
                List.of("Atomicity", "Consistency", "Isolation", "Durability"), 0));

        // --- CS210: Data Structures & Algorithms (8 questions) ---
        Question dsa1 = questionRepo.save(new MCQQuestion(null, cs210.getId(),
                "What is the average-case lookup time complexity of a HashMap?",
                "Hashing", Difficulty.EASY, 2.0,
                List.of("O(1)", "O(log n)", "O(n)", "O(n log n)"), 0));
        Question dsa2 = questionRepo.save(new MCQQuestion(null, cs210.getId(),
                "Which sorting algorithm guarantees O(n log n) worst-case time complexity?",
                "Sorting", Difficulty.MEDIUM, 2.0,
                List.of("Quick Sort", "Merge Sort", "Insertion Sort", "Bubble Sort"), 1));
        Question dsa3 = questionRepo.save(new TrueFalseQuestion(null, cs210.getId(),
                "In-order traversal of a Binary Search Tree visits nodes in sorted ascending order.",
                "Trees", Difficulty.EASY, 2.0, true));
        Question dsa4 = questionRepo.save(new MCQQuestion(null, cs210.getId(),
                "Which data structure uses LIFO (Last-In, First-Out) ordering?",
                "Linear Structures", Difficulty.EASY, 2.0,
                List.of("Queue", "Stack", "Priority Queue", "Linked List"), 1));
        Question dsa5 = questionRepo.save(new ShortAnswerQuestion(null, cs210.getId(),
                "Explain why binary search requires a sorted array and derive its O(log n) complexity.",
                "Searching", Difficulty.HARD, 5.0,
                new Rubric(List.of(
                        new RubricCriterion("Explains halving search space each step", 3.0),
                        new RubricCriterion("States sorted precondition clearly", 2.0)
                ))));
        Question dsa6 = questionRepo.save(new TrueFalseQuestion(null, cs210.getId(),
                "Inserting at the head of a singly linked list takes O(1) time.",
                "Linear Structures", Difficulty.EASY, 2.0, true));

        // --- CS301: Software Engineering (5 questions) ---
        Question se1 = questionRepo.save(new MCQQuestion(null, cs301.getId(),
                "Which diagram best models message flow between objects over time?",
                "UML Modeling", Difficulty.EASY, 2.0,
                List.of("ERD", "Sequence Diagram", "Deployment Diagram", "Package Diagram"), 1));
        Question se2 = questionRepo.save(new TrueFalseQuestion(null, cs301.getId(),
                "In a strict 3-layer architecture, UI controllers should execute SQL directly.",
                "Architecture", Difficulty.EASY, 2.0, false));
        Question se3 = questionRepo.save(new ShortAnswerQuestion(null, cs301.getId(),
                "Why should role-based authorization checks live in the service layer rather than only hiding UI buttons?",
                "Security & NFRs", Difficulty.MEDIUM, 4.0,
                new Rubric(List.of(
                        new RubricCriterion("Explains defense-in-depth / direct service calls", 2.0),
                        new RubricCriterion("Explains unit testability without UI", 2.0)
                ))));

        // 5. Quizzes (Mix of Published Open, Published Upcoming, Closed, and Drafts!)
        Quiz oopQuiz1 = new Quiz(null, cs201.getId(), "OOP Fundamentals Quiz 1", 20,
                now.minusDays(22), now.plusDays(14), QuizStatus.PUBLISHED);
        oopQuiz1.setQuestions(List.of(oop1, oop2, oop3, oop6, oop11)); // 10 marks
        oopQuiz1 = quizRepo.save(oopQuiz1);

        Quiz oopQuiz2 = new Quiz(null, cs201.getId(), "Polymorphism & Design Quiz", 25,
                now.minusDays(12), now.plusDays(14), QuizStatus.PUBLISHED);
        oopQuiz2.setQuestions(List.of(oop3, oop4, oop5, oop8)); // 12 marks
        oopQuiz2 = quizRepo.save(oopQuiz2);

        Quiz oopMidtermDraft = new Quiz(null, cs201.getId(), "OOP Final Review (Draft)", 45,
                now.plusDays(3), now.plusDays(10), QuizStatus.DRAFT);
        oopMidtermDraft.setQuestions(List.of(oop1, oop7, oop9, oop12, oop13)); // 13 marks
        quizRepo.save(oopMidtermDraft);

        Quiz dbQuiz1 = new Quiz(null, cs205.getId(), "SQL & Normalization Assessment", 20,
                now.minusDays(16), now.plusDays(14), QuizStatus.PUBLISHED);
        dbQuiz1.setQuestions(List.of(db1, db2, db4, db5, db6)); // 10 marks
        dbQuiz1 = quizRepo.save(dbQuiz1);

        Quiz dbQuiz2 = new Quiz(null, cs205.getId(), "Joins & Indexing Mastery", 30,
                now.minusDays(6), now.plusDays(14), QuizStatus.PUBLISHED);
        dbQuiz2.setQuestions(List.of(db1, db3, db7, db8)); // 14 marks
        dbQuiz2 = quizRepo.save(dbQuiz2);

        Quiz dsaQuiz1 = new Quiz(null, cs210.getId(), "Data Structures Quick Check", 15,
                now.minusDays(9), now.plusDays(14), QuizStatus.PUBLISHED);
        dsaQuiz1.setQuestions(List.of(dsa1, dsa2, dsa3, dsa4, dsa6)); // 10 marks
        dsaQuiz1 = quizRepo.save(dsaQuiz1);

        Quiz dsaUpcoming = new Quiz(null, cs210.getId(), "Searching & Complexity Exam (Upcoming)", 40,
                now.plusDays(5), now.plusDays(12), QuizStatus.PUBLISHED);
        dsaUpcoming.setQuestions(List.of(dsa1, dsa2, dsa5)); // 9 marks
        quizRepo.save(dsaUpcoming);

        Quiz seQuiz1 = new Quiz(null, cs301.getId(), "UML & Architecture Checkpoint", 20,
                now.minusDays(14), now.plusDays(14), QuizStatus.PUBLISHED);
        seQuiz1.setQuestions(List.of(se1, se2, se3)); // 8 marks
        seQuiz1 = quizRepo.save(seQuiz1);

        // 6. Rich Attempts spread across the last 28 days (populates Heatmap, BarCharts, Gauges, Top-3 Hardest, Weak Topics!)
        // --- oopQuiz1 (10 marks): All 8 students completed ---
        seedGradedMcqTfAttempt(oopQuiz1, s1, now.minusDays(20),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("1", "true", "0", "2", "1")); // 8/10 (misses Polymorphism oop3!)
        seedGradedMcqTfAttempt(oopQuiz1, s2, now.minusDays(19),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("1", "true", "1", "2", "1")); // 10/10
        seedGradedMcqTfAttempt(oopQuiz1, s3, now.minusDays(18),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("0", "false", "0", "2", "0")); // 2/10 FAIL
        seedGradedMcqTfAttempt(oopQuiz1, s4, now.minusDays(17),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("1", "true", "0", "2", "1")); // 8/10
        seedGradedMcqTfAttempt(oopQuiz1, s5, now.minusDays(15),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("0", "true", "0", "2", "1")); // 6/10
        seedGradedMcqTfAttempt(oopQuiz1, s6, now.minusDays(14),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("1", "true", "1", "2", "1")); // 10/10
        seedGradedMcqTfAttempt(oopQuiz1, s7, now.minusDays(13),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("0", "false", "0", "1", "1")); // 2/10 FAIL
        seedGradedMcqTfAttempt(oopQuiz1, s8, now.minusDays(11),
                List.of(oop1, oop2, oop3, oop6, oop11),
                List.of("1", "true", "0", "2", "1")); // 8/10

        // --- dbQuiz1 (10 marks): 7 students completed ---
        // s1 misses Normalization (db1 & db5) => Normalization becomes a second Weak Topic (<50%) for s1!
        seedGradedMcqTfAttempt(dbQuiz1, s1, now.minusDays(14),
                List.of(db1, db2, db4, db5, db6),
                List.of("0", "true", "1", "false", "1")); // 6/10 (Normalization 0/4 = 0% WEAK!)
        seedGradedMcqTfAttempt(dbQuiz1, s2, now.minusDays(12),
                List.of(db1, db2, db4, db5, db6),
                List.of("2", "true", "1", "true", "1")); // 10/10
        seedGradedMcqTfAttempt(dbQuiz1, s3, now.minusDays(10),
                List.of(db1, db2, db4, db5, db6),
                List.of("1", "true", "0", "false", "1")); // 4/10 FAIL
        seedGradedMcqTfAttempt(dbQuiz1, s4, now.minusDays(9),
                List.of(db1, db2, db4, db5, db6),
                List.of("2", "true", "1", "true", "1")); // 10/10
        seedGradedMcqTfAttempt(dbQuiz1, s5, now.minusDays(7),
                List.of(db1, db2, db4, db5, db6),
                List.of("2", "true", "0", "true", "1")); // 8/10
        seedGradedMcqTfAttempt(dbQuiz1, s6, now.minusDays(5),
                List.of(db1, db2, db4, db5, db6),
                List.of("0", "false", "0", "false", "1")); // 2/10 FAIL
        seedGradedMcqTfAttempt(dbQuiz1, s8, now.minusDays(3),
                List.of(db1, db2, db4, db5, db6),
                List.of("2", "true", "1", "true", "1")); // 10/10

        // --- dsaQuiz1 (10 marks): 5 students completed (s1 scores 8/10 on day -6 & extra activity) ---
        seedGradedMcqTfAttempt(dsaQuiz1, s1, now.minusDays(6),
                List.of(dsa1, dsa2, dsa3, dsa4, dsa6),
                List.of("0", "1", "true", "1", "false")); // 8/10
        seedGradedMcqTfAttempt(dsaQuiz1, s2, now.minusDays(5),
                List.of(dsa1, dsa2, dsa3, dsa4, dsa6),
                List.of("0", "1", "true", "1", "true")); // 10/10
        seedGradedMcqTfAttempt(dsaQuiz1, s3, now.minusDays(4),
                List.of(dsa1, dsa2, dsa3, dsa4, dsa6),
                List.of("1", "0", "true", "0", "true")); // 4/10 FAIL
        seedGradedMcqTfAttempt(dsaQuiz1, s4, now.minusDays(2),
                List.of(dsa1, dsa2, dsa3, dsa4, dsa6),
                List.of("0", "1", "true", "1", "true")); // 10/10
        seedGradedMcqTfAttempt(dsaQuiz1, s5, now.minusDays(1),
                List.of(dsa1, dsa2, dsa3, dsa4, dsa6),
                List.of("0", "0", "true", "1", "true")); // 8/10

        // --- oopQuiz2 (12 marks, includes Short Answer oop5): Pending Rubric Marking Queue! ---
        // Note: s1 has NOT attempted oopQuiz2 yet so student1 can immediately demo "Start Quiz" live!
        seedPendingShortAnswerAttempt(oopQuiz2, s2, now.minusDays(3),
                List.of(oop3, oop4, oop8), List.of("1", "true", "1"), oop5,
                "Runtime polymorphism uses dynamic method dispatch so a superclass reference invokes the subclass overridden method. Example: Question q = new MCQQuestion(); q.grade(ans);");
        seedPendingShortAnswerAttempt(oopQuiz2, s3, now.minusDays(2),
                List.of(oop3, oop4, oop8), List.of("0", "true", "0"), oop5,
                "Polymorphism means many forms. When a child class changes a parent method, Java calls the child version.");
        seedPendingShortAnswerAttempt(oopQuiz2, s4, now.minusDays(1),
                List.of(oop3, oop4, oop8), List.of("1", "true", "1"), oop5,
                "Dynamic dispatch binds overridden methods at runtime based on the actual object type rather than reference type. Example: Shape s = new Circle(); s.draw();");

        // --- dbQuiz2 (14 marks, includes Short Answers db3 & db8): Pending Rubric Marking Queue! ---
        // s1 submitted dbQuiz2 yesterday -> shows "Pending" in Student 1's Dashboard (FR-14 demo!)
        Attempt s1Db2 = attemptRepo.save(new Attempt(null, dbQuiz2.getId(), s1.getId(),
                now.minusDays(1).minusHours(2), now.minusDays(1).minusHours(1),
                AttemptStatus.WAITING_FOR_TEACHER, 2.0, 14.0));
        answerRepo.save(new Answer(null, s1Db2.getId(), db1.getId(), "2", 2.0, 2.0, AnswerStatus.AUTO_GRADED, "Correct"));
        answerRepo.save(new Answer(null, s1Db2.getId(), db7.getId(), "1", 0.0, 3.0, AnswerStatus.AUTO_GRADED, "Incorrect"));
        answerRepo.save(new Answer(null, s1Db2.getId(), db3.getId(),
                "INNER JOIN returns only rows with matching keys in both tables. LEFT JOIN returns all rows from the left table and NULL for unmatched right-table columns.",
                null, 4.0, AnswerStatus.WAITING_FOR_TEACHER, "Waiting for teacher"));
        answerRepo.save(new Answer(null, s1Db2.getId(), db8.getId(),
                "Indexes use a B-Tree structure for fast logarithmic lookups on SELECT, but every INSERT must also update the index tree.",
                null, 5.0, AnswerStatus.WAITING_FOR_TEACHER, "Waiting for teacher"));

        // --- seQuiz1 (8 marks, teacher2): 1 pending for teacher2 ---
        seedPendingShortAnswerAttempt(seQuiz1, s1, now.minusDays(4),
                List.of(se1, se2), List.of("1", "false"), se3,
                "Hiding UI buttons only prevents casual clicks; enforcing roles in the service layer guarantees protection even if services are called programmatically or tested directly.");

        // 7. Rich Activity Logs (FR-20)
        activityLogRepo.save(new ActivityLog(null, admin.getId(), admin.getUsername(), "SEED_DEMO",
                "Initialized comprehensive fictional demo dataset (NFR-07)", now.minusDays(25)));
        activityLogRepo.save(new ActivityLog(null, admin2.getId(), admin2.getUsername(), "ENROLL_STUDENT",
                "Enrolled 8 students across CS201, CS205, CS210, CS301, CS305", now.minusDays(24)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "PUBLISH_QUIZ",
                "Published quiz: OOP Fundamentals Quiz 1 (5 questions, 10.0 marks)", now.minusDays(22)));
        activityLogRepo.save(new ActivityLog(null, s1.getId(), s1.getUsername(), "LOGIN",
                "User signed in (STUDENT)", now.minusDays(20)));
        activityLogRepo.save(new ActivityLog(null, s1.getId(), s1.getUsername(), "SUBMIT_ATTEMPT",
                "Submitted quiz 'OOP Fundamentals Quiz 1' (GRADED)", now.minusDays(20)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "PUBLISH_QUIZ",
                "Published quiz: SQL & Normalization Assessment (5 questions, 10.0 marks)", now.minusDays(16)));
        activityLogRepo.save(new ActivityLog(null, teacher2.getId(), teacher2.getUsername(), "PUBLISH_QUIZ",
                "Published quiz: UML & Architecture Checkpoint (3 questions, 8.0 marks)", now.minusDays(14)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "PUBLISH_QUIZ",
                "Published quiz: Polymorphism & Design Quiz (4 questions, 12.0 marks)", now.minusDays(12)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "PUBLISH_QUIZ",
                "Published quiz: Data Structures Quick Check (5 questions, 10.0 marks)", now.minusDays(9)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "ARCHIVE_COURSE",
                "Archived course CS100 (hidden from students)", now.minusDays(7)));
        activityLogRepo.save(new ActivityLog(null, s2.getId(), s2.getUsername(), "SUBMIT_ATTEMPT",
                "Submitted quiz 'Polymorphism & Design Quiz' (WAITING_FOR_TEACHER)", now.minusDays(3)));
        activityLogRepo.save(new ActivityLog(null, s3.getId(), s3.getUsername(), "SUBMIT_ATTEMPT",
                "Submitted quiz 'Polymorphism & Design Quiz' (WAITING_FOR_TEACHER)", now.minusDays(2)));
        activityLogRepo.save(new ActivityLog(null, s1.getId(), s1.getUsername(), "SUBMIT_ATTEMPT",
                "Submitted quiz 'Joins & Indexing Mastery' (WAITING_FOR_TEACHER)", now.minusDays(1)));
        activityLogRepo.save(new ActivityLog(null, admin.getId(), admin.getUsername(), "DEACTIVATE_USER",
                "Deactivated user: inactive_student", now.minusHours(18)));
        activityLogRepo.save(new ActivityLog(null, teacher1.getId(), teacher1.getUsername(), "LOGIN",
                "User signed in (TEACHER)", now.minusHours(2)));
    }

    private void seedGradedMcqTfAttempt(Quiz quiz, User student, LocalDateTime when,
                                        List<Question> questions, List<String> responses) {
        double total = 0.0;
        double max = 0.0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            max += q.getMarks();
            total += q.grade(responses.get(i));
        }
        Attempt att = attemptRepo.save(new Attempt(null, quiz.getId(), student.getId(),
                when, when.plusMinutes(11), AttemptStatus.GRADED, total, max));
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String resp = responses.get(i);
            double earned = q.grade(resp);
            answerRepo.save(new Answer(null, att.getId(), q.getId(), resp, earned, q.getMarks(),
                    AnswerStatus.AUTO_GRADED, earned > 0 ? "Correct" : "Incorrect (Expected: " + q.getCorrectAnswerSummary() + ")"));
        }
    }

    private void seedPendingShortAnswerAttempt(Quiz quiz, User student, LocalDateTime when,
                                               List<Question> autoQuestions, List<String> autoResponses,
                                               Question shortQuestion, String writtenAnswer) {
        double autoScore = 0.0;
        double maxScore = shortQuestion.getMarks();
        for (int i = 0; i < autoQuestions.size(); i++) {
            Question q = autoQuestions.get(i);
            maxScore += q.getMarks();
            autoScore += q.grade(autoResponses.get(i));
        }
        Attempt att = attemptRepo.save(new Attempt(null, quiz.getId(), student.getId(),
                when, when.plusMinutes(14), AttemptStatus.WAITING_FOR_TEACHER, autoScore, maxScore));
        for (int i = 0; i < autoQuestions.size(); i++) {
            Question q = autoQuestions.get(i);
            String resp = autoResponses.get(i);
            double earned = q.grade(resp);
            answerRepo.save(new Answer(null, att.getId(), q.getId(), resp, earned, q.getMarks(),
                    AnswerStatus.AUTO_GRADED, earned > 0 ? "Correct" : "Incorrect (Expected: " + q.getCorrectAnswerSummary() + ")"));
        }
        answerRepo.save(new Answer(null, att.getId(), shortQuestion.getId(), writtenAnswer,
                null, shortQuestion.getMarks(), AnswerStatus.WAITING_FOR_TEACHER, "Waiting for teacher"));
    }
}
