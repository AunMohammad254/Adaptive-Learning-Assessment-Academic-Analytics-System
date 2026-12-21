package com.adaptivelearning.model;

import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.util.CsvExporter;
import com.adaptivelearning.util.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DomainAndUtilTest {

    @Test
    void polymorphicGradingWorksAcrossAllQuestionSubclasses() {
        Question mcq = new MCQQuestion(1L, 1L, "Keyword to prevent override?", "Inheritance",
                Difficulty.MEDIUM, 2.0, List.of("static", "final", "abstract"), 1);
        Question tf = new TrueFalseQuestion(2L, 1L, "Interfaces can have constructors.", "Interfaces",
                Difficulty.EASY, 1.0, false);
        Question sa = new ShortAnswerQuestion(3L, 1L, "Explain polymorphism.", "Polymorphism",
                Difficulty.HARD, 5.0, new Rubric(List.of(
                new RubricCriterion("Definition", 3.0),
                new RubricCriterion("Example", 2.0)
        )));

        assertTrue(mcq.isAutoGradable());
        assertEquals(2.0, mcq.grade("1"));
        assertEquals(2.0, mcq.grade("FINAL"));
        assertEquals(0.0, mcq.grade("0"));
        assertEquals(0.0, mcq.grade(""));

        assertTrue(tf.isAutoGradable());
        assertEquals(1.0, tf.grade("false"));
        assertEquals(0.0, tf.grade("true"));

        assertFalse(sa.isAutoGradable());
        assertEquals(0.0, sa.grade("Any written answer waits for teacher"));
        assertEquals(5.0, ((ShortAnswerQuestion) sa).getRubric().getTotalMaxMarks());
    }

    @Test
    void quizCalculatesTotalMarksAndChecksOpenWindow() {
        LocalDateTime now = LocalDateTime.now();
        Quiz quiz = new Quiz(1L, 1L, "Quiz 1", 30, now.minusHours(1), now.plusHours(1), QuizStatus.PUBLISHED);
        quiz.setQuestions(List.of(
                new MCQQuestion(1L, 1L, "Q1", "T1", Difficulty.EASY, 2.0, List.of("A", "B"), 0),
                new TrueFalseQuestion(2L, 1L, "Q2", "T1", Difficulty.EASY, 2.0, true),
                new ShortAnswerQuestion(3L, 1L, "Q3", "T2", Difficulty.HARD, 5.0, new Rubric())
        ));

        assertEquals(9.0, quiz.getTotalMarks());
        assertTrue(quiz.isOpenAt(now));
        assertFalse(quiz.isOpenAt(now.minusHours(2)));
        assertFalse(quiz.isOpenAt(now.plusHours(2)));
    }

    @Test
    void passwordHasherProducesSaltedHashesAndVerifiesCorrectly() {
        String h1 = PasswordHasher.hash("secret123");
        String h2 = PasswordHasher.hash("secret123");

        assertNotEquals("secret123", h1);
        assertFalse(h1.contains("secret123"));
        assertNotEquals(h1, h2, "Unique random salt per hash");
        assertTrue(PasswordHasher.verify("secret123", h1));
        assertTrue(PasswordHasher.verify("secret123", h2));
        assertFalse(PasswordHasher.verify("wrong", h1));
        assertFalse(PasswordHasher.verify("", h1));
    }

    @Test
    void csvExporterEscapesFieldsAndWritesFile(@TempDir Path tempDir) throws Exception {
        Attempt a = new Attempt(1L, 10L, 2L, LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now(), AttemptStatus.GRADED, 16.0, 20.0);
        a.setStudentName("Shah, Amina \"Top\"");

        QuizAnalyticsReport report = new QuizAnalyticsReport(
                10L, "OOP Quiz, Part 1", "CS201", 20.0, 1, 16.0, 100.0, 16.0, 16.0, List.of(), List.of(a));

        Path csvFile = tempDir.resolve("quiz-results.csv");
        CsvExporter.exportToFile(report, csvFile);

        String content = Files.readString(csvFile);
        assertTrue(content.contains("Course,Quiz,Student,Score,Max Score,Percentage,Result,Submitted At"));
        assertTrue(content.contains("\"OOP Quiz, Part 1\""));
        assertTrue(content.contains("\"Shah, Amina \"\"Top\"\"\""));
        assertTrue(content.contains("PASS"));
    }

    @Test
    void validationExceptionStoresFieldErrors() {
        ValidationException ex = new ValidationException(Map.of("options", "MCQ must have 2 to 6 options."));
        assertEquals("MCQ must have 2 to 6 options.", ex.getFieldErrors().get("options"));
    }
}
