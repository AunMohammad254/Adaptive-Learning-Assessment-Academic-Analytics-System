package com.adaptivelearning.repository;

import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.util.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryIntegrationTest {

    @Test
    void schemaCreatesSqliteFileAndPersistsDataAcrossReopen(@TempDir Path tempDir) {
        Path dbFile = tempDir.resolve("test-persist.db");
        DatabaseManager db1 = new DatabaseManager(dbFile);
        db1.initializeSchema();
        assertTrue(Files.exists(dbFile), "SQLite file must be auto-created (NFR-06)");

        UserRepository userRepo1 = new UserRepository(db1);
        CourseRepository courseRepo1 = new CourseRepository(db1);
        QuestionRepository questionRepo1 = new QuestionRepository(db1);

        User teacher = userRepo1.save(new User(null, "t_persist", PasswordHasher.hash("pass123"), "Dr. Test", Role.TEACHER, true));
        Course course = courseRepo1.save(new Course(null, "CS101", "Intro CS", "Basics", teacher.getId(), false));

        questionRepo1.save(new MCQQuestion(null, course.getId(), "MCQ text", "Loops", Difficulty.EASY, 2.0, List.of("A", "B"), 1));
        questionRepo1.save(new TrueFalseQuestion(null, course.getId(), "TF text", "Loops", Difficulty.MEDIUM, 1.0, true));
        questionRepo1.save(new ShortAnswerQuestion(null, course.getId(), "SA text", "Recursion", Difficulty.HARD, 5.0,
                new Rubric(List.of(new RubricCriterion("Base case", 2.0), new RubricCriterion("Recursive step", 3.0)))));

        // Reopen with brand-new DatabaseManager & repository instances (FR-19)
        DatabaseManager db2 = new DatabaseManager(dbFile);
        QuestionRepository questionRepo2 = new QuestionRepository(db2);
        List<Question> reloaded = questionRepo2.findByCourseId(course.getId());

        assertEquals(3, reloaded.size());
        assertTrue(reloaded.stream().anyMatch(q -> q instanceof MCQQuestion mcq && mcq.getOptions().size() == 2 && mcq.getCorrectOptionIndex() == 1));
        assertTrue(reloaded.stream().anyMatch(q -> q instanceof TrueFalseQuestion tf && Boolean.TRUE.equals(tf.getCorrectAnswer())));
        assertTrue(reloaded.stream().anyMatch(q -> q instanceof ShortAnswerQuestion sa && sa.getRubric().getTotalMaxMarks() == 5.0));
    }

    @Test
    void demoSeederPopulatesHashedAccountsAndIsIdempotent(@TempDir Path tempDir) {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("demo.db"));
        db.initializeSchema();

        UserRepository userRepo = new UserRepository(db);
        CourseRepository courseRepo = new CourseRepository(db);
        EnrollmentRepository enrollmentRepo = new EnrollmentRepository(db);
        QuestionRepository questionRepo = new QuestionRepository(db);
        QuizRepository quizRepo = new QuizRepository(db, questionRepo);
        AttemptRepository attemptRepo = new AttemptRepository(db);
        AnswerRepository answerRepo = new AnswerRepository(db, questionRepo);
        ActivityLogRepository logRepo = new ActivityLogRepository(db);

        DemoDataSeeder seeder = new DemoDataSeeder(userRepo, courseRepo, enrollmentRepo,
                questionRepo, quizRepo, attemptRepo, answerRepo, logRepo);

        seeder.seedIfEmpty();
        long countAfterFirst = userRepo.count();
        seeder.seedIfEmpty();
        assertEquals(countAfterFirst, userRepo.count(), "Seeder must be idempotent");

        User admin = userRepo.findByUsername("admin").orElseThrow();
        assertNotEquals("admin123", admin.getPasswordHash(), "Passwords must not be stored in plain text (NFR-05)");
        assertTrue(PasswordHasher.verify("admin123", admin.getPasswordHash()));

        User teacher = userRepo.findByUsername("teacher1").orElseThrow();
        assertFalse(answerRepo.findPendingShortAnswersForTeacher(teacher.getId()).isEmpty(),
                "Demo seed should include at least one short answer waiting for teacher");
    }

    @Test
    void searchAndLoadWith500QuestionsAnd100AttemptsRunsUnderOneSecond(@TempDir Path tempDir) {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("perf.db"));
        db.initializeSchema();

        UserRepository userRepo = new UserRepository(db);
        CourseRepository courseRepo = new CourseRepository(db);
        QuestionRepository questionRepo = new QuestionRepository(db);
        QuizRepository quizRepo = new QuizRepository(db, questionRepo);
        AttemptRepository attemptRepo = new AttemptRepository(db);

        User teacher = userRepo.save(new User(null, "perf_teacher", PasswordHasher.hash("pw"), "Perf Teacher", Role.TEACHER, true));
        Course course = courseRepo.save(new Course(null, "PERF101", "Performance Course", "Benchmark", teacher.getId(), false));

        Question sampleQ = null;
        for (int i = 0; i < 500; i++) {
            String topic = (i % 5 == 0) ? "Inheritance" : "Topic-" + (i % 10);
            Difficulty diff = (i % 3 == 0) ? Difficulty.HARD : Difficulty.EASY;
            Question q = questionRepo.save(new TrueFalseQuestion(null, course.getId(),
                    "Benchmark question number " + i, topic, diff, 1.0, i % 2 == 0));
            if (sampleQ == null) sampleQ = q;
        }

        Quiz quiz = new Quiz(null, course.getId(), "Perf Quiz", 30,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), QuizStatus.PUBLISHED);
        quiz.setQuestions(List.of(sampleQ));
        quiz = quizRepo.save(quiz);

        for (int i = 0; i < 100; i++) {
            User student = userRepo.save(new User(null, "perf_stu_" + i, "hash", "Student " + i, Role.STUDENT, true));
            attemptRepo.save(new Attempt(null, quiz.getId(), student.getId(),
                    LocalDateTime.now().minusMinutes(10), LocalDateTime.now(), AttemptStatus.GRADED, 1.0, 1.0));
        }

        long startNs = System.nanoTime();
        List<Question> filtered = questionRepo.search(course.getId(), "Benchmark", QuestionType.TRUE_FALSE, "Inheritance", Difficulty.HARD);
        List<Attempt> attempts = attemptRepo.findByQuizId(quiz.getId());
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertFalse(filtered.isEmpty());
        assertEquals(100, attempts.size());
        assertTrue(elapsedMs < 1000, "NFR-03: Search + load with 500 questions & 100 attempts must take < 1000 ms, took " + elapsedMs + " ms");
    }
}
