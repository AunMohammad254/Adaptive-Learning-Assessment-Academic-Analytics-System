package com.adaptivelearning.service;

import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.repository.*;
import com.adaptivelearning.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AssessmentAndAnalyticsServicesTest {

    @TempDir
    Path tempDir;

    private QuestionBankService questionBankService;
    private QuizService quizService;
    private QuizAttemptService attemptService;
    private RubricMarkingService markingService;
    private AnalyticsService analyticsService;
    private EnrollmentService enrollmentService;

    private User admin;
    private User teacher;
    private User student1;
    private User student2;
    private User unenrolledStudent;
    private Course course;

    @BeforeEach
    void setUp() {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("assessment.db"));
        db.initializeSchema();

        UserRepository userRepo = new UserRepository(db);
        CourseRepository courseRepo = new CourseRepository(db);
        EnrollmentRepository enrollmentRepo = new EnrollmentRepository(db);
        QuestionRepository questionRepo = new QuestionRepository(db);
        QuizRepository quizRepo = new QuizRepository(db, questionRepo);
        AttemptRepository attemptRepo = new AttemptRepository(db);
        AnswerRepository answerRepo = new AnswerRepository(db, questionRepo);
        ActivityLogRepository logRepo = new ActivityLogRepository(db);

        ActivityLogService logService = new ActivityLogService(logRepo);
        CourseService courseService = new CourseService(courseRepo, logService);
        enrollmentService = new EnrollmentService(enrollmentRepo, userRepo, courseRepo, logService);
        questionBankService = new QuestionBankService(questionRepo, courseService, logService);
        quizService = new QuizService(quizRepo, courseService, logService);
        attemptService = new QuizAttemptService(quizRepo, courseRepo, enrollmentRepo, attemptRepo, answerRepo, logService);
        markingService = new RubricMarkingService(answerRepo, attemptRepo, quizRepo, courseService, logService);
        analyticsService = new AnalyticsService(attemptRepo, questionRepo, quizRepo, courseRepo, courseService);

        admin = userRepo.save(new User(null, "admin", PasswordHasher.hash("pw"), "Admin", Role.ADMIN, true));
        teacher = userRepo.save(new User(null, "t1", PasswordHasher.hash("pw"), "Dr. Teacher", Role.TEACHER, true));
        student1 = userRepo.save(new User(null, "s1", PasswordHasher.hash("pw"), "Student One", Role.STUDENT, true));
        student2 = userRepo.save(new User(null, "s2", PasswordHasher.hash("pw"), "Student Two", Role.STUDENT, true));
        unenrolledStudent = userRepo.save(new User(null, "s3", PasswordHasher.hash("pw"), "Unenrolled", Role.STUDENT, true));

        course = courseService.createCourse(teacher, "CS201", "OOP", "Java OOP");
        enrollmentService.enrollStudent(admin, student1.getId(), course.getId());
        enrollmentService.enrollStudent(admin, student2.getId(), course.getId());
    }

    @Test
    void enforcesBr01Br02Br03QuestionValidationRules() {
        // BR-01: 1 option (invalid), 7 options (invalid), no correct option (invalid)
        MCQQuestion oneOpt = new MCQQuestion(null, course.getId(), "Q", "Topic", Difficulty.EASY, 2.0, List.of("Only one"), 0);
        assertThrows(ValidationException.class, () -> questionBankService.saveQuestion(teacher, oneOpt));

        MCQQuestion sevenOpts = new MCQQuestion(null, course.getId(), "Q", "Topic", Difficulty.EASY, 2.0,
                List.of("1", "2", "3", "4", "5", "6", "7"), 0);
        assertThrows(ValidationException.class, () -> questionBankService.saveQuestion(teacher, sevenOpts));

        MCQQuestion noCorrect = new MCQQuestion(null, course.getId(), "Q", "Topic", Difficulty.EASY, 2.0, List.of("A", "B"), -1);
        ValidationException mcqEx = assertThrows(ValidationException.class, () -> questionBankService.saveQuestion(teacher, noCorrect));
        assertTrue(mcqEx.getFieldErrors().containsKey("correctOption"));

        // BR-02: True/False without correctAnswer
        TrueFalseQuestion noTf = new TrueFalseQuestion(null, course.getId(), "Q", "Topic", Difficulty.EASY, 1.0, null);
        ValidationException tfEx = assertThrows(ValidationException.class, () -> questionBankService.saveQuestion(teacher, noTf));
        assertTrue(tfEx.getFieldErrors().containsKey("correctAnswer"));

        // BR-03: Short Answer rubric sum mismatch (4 != 5)
        ShortAnswerQuestion badRubric = new ShortAnswerQuestion(null, course.getId(), "Explain", "Topic", Difficulty.HARD, 5.0,
                new Rubric(List.of(new RubricCriterion("Idea", 4.0))));
        ValidationException saEx = assertThrows(ValidationException.class, () -> questionBankService.saveQuestion(teacher, badRubric));
        assertTrue(saEx.getFieldErrors().containsKey("rubric"));
    }

    @Test
    void enforcesBr04Br05Br09QuizPublishingAndQuestionLocking() {
        Question q1 = questionBankService.saveQuestion(teacher,
                new MCQQuestion(null, course.getId(), "Q1", "Inheritance", Difficulty.EASY, 2.0, List.of("A", "B"), 0));

        LocalDateTime now = LocalDateTime.now();

        // BR-04: time limit boundaries 0 and 181 rejected; 1 and 180 accepted
        Quiz zeroMin = new Quiz(null, course.getId(), "Bad Time", 0, now, now.plusHours(1), QuizStatus.DRAFT);
        assertThrows(ValidationException.class, () -> quizService.saveDraftQuiz(teacher, zeroMin));

        Quiz tooLong = new Quiz(null, course.getId(), "Too Long", 181, now, now.plusHours(1), QuizStatus.DRAFT);
        assertThrows(ValidationException.class, () -> quizService.saveDraftQuiz(teacher, tooLong));

        // BR-05: close <= open rejected
        Quiz badDates = new Quiz(null, course.getId(), "Bad Dates", 10, now.plusHours(2), now.plusHours(1), QuizStatus.DRAFT);
        assertThrows(ValidationException.class, () -> quizService.saveDraftQuiz(teacher, badDates));

        // BR-04: publishing empty quiz blocked
        Quiz emptyDraft = quizService.saveDraftQuiz(teacher,
                new Quiz(null, course.getId(), "Empty Quiz", 1, now, now.plusDays(1), QuizStatus.DRAFT));
        assertThrows(ValidationException.class, () -> quizService.publishQuiz(teacher, emptyDraft.getId()));

        // Add question and publish
        emptyDraft.setQuestions(List.of(q1));
        quizService.saveDraftQuiz(teacher, emptyDraft);
        Quiz published = quizService.publishQuiz(teacher, emptyDraft.getId());
        assertEquals(QuizStatus.PUBLISHED, published.getStatus());

        // FR-09: Published quiz cannot be edited, but CAN be cloned as a new Draft
        assertThrows(BusinessRuleException.class, () -> quizService.saveDraftQuiz(teacher, published));
        Quiz cloned = quizService.cloneQuizAsDraft(teacher, published.getId());
        assertEquals(QuizStatus.DRAFT, cloned.getStatus());
        assertNotEquals(published.getId(), cloned.getId());
        assertEquals(published.getQuestions().size(), cloned.getQuestions().size());

        // BR-09: Question in published quiz cannot be deleted; editing saves as a new copy
        assertThrows(BusinessRuleException.class, () -> questionBankService.deleteQuestion(teacher, q1.getId()));

        q1.setText("Updated Q1 text");
        Question copied = questionBankService.saveQuestion(teacher, q1);
        assertNotEquals(q1.getId(), copied.getId(), "Editing a question used in a published quiz must create a new copy (BR-09)");
    }

    @Test
    void fullAttemptAutoMarkingRubricMarkingAndAnalyticsFlow() throws Exception {
        Question qMcq = questionBankService.saveQuestion(teacher,
                new MCQQuestion(null, course.getId(), "Final keyword?", "Inheritance", Difficulty.MEDIUM, 2.0, List.of("static", "final"), 1));
        Question qTf = questionBankService.saveQuestion(teacher,
                new TrueFalseQuestion(null, course.getId(), "Interfaces have state?", "Polymorphism", Difficulty.EASY, 2.0, false));
        Question qSa = questionBankService.saveQuestion(teacher,
                new ShortAnswerQuestion(null, course.getId(), "Define polymorphism", "Polymorphism", Difficulty.HARD, 5.0,
                        new Rubric(List.of(new RubricCriterion("Definition", 3.0), new RubricCriterion("Example", 2.0)))));
        // Extra practice question in Polymorphism so FR-15 has multiple practice questions
        questionBankService.saveQuestion(teacher,
                new TrueFalseQuestion(null, course.getId(), "Practice Q", "Polymorphism", Difficulty.EASY, 1.0, true));

        LocalDateTime now = LocalDateTime.now();
        Quiz quiz = new Quiz(null, course.getId(), "Unit Quiz", 15, now.minusHours(1), now.plusHours(1), QuizStatus.DRAFT);
        quiz.setQuestions(List.of(qMcq, qTf, qSa));
        quiz = quizService.saveDraftQuiz(teacher, quiz);
        quiz = quizService.publishQuiz(teacher, quiz.getId());
        assertEquals(9.0, quiz.getTotalMarks());

        // BR-06: Unenrolled student blocked, closed/future time blocked
        Long quizId = quiz.getId();
        assertThrows(BusinessRuleException.class, () -> attemptService.startAttempt(unenrolledStudent, quizId, now));
        assertThrows(BusinessRuleException.class, () -> attemptService.startAttempt(student1, quizId, now.plusHours(5)));
        assertThrows(BusinessRuleException.class, () -> attemptService.startAttempt(student1, quizId, now.minusHours(5)));

        // Student 1 starts and submits (gets MCQ right=2, TF wrong=0, SA waiting)
        Attempt a1 = attemptService.startAttempt(student1, quizId, now);
        // BR-07: Second attempt blocked
        assertThrows(BusinessRuleException.class, () -> attemptService.startAttempt(student1, quizId, now));

        Attempt sub1 = attemptService.submitAttempt(student1, a1.getId(), Map.of(
                qMcq.getId(), "1",
                qTf.getId(), "true",
                qSa.getId(), "Polymorphism lets subclasses override methods."
        ), now.plusMinutes(5));

        // FR-12 & FR-14: Waiting for teacher until short answer is marked
        assertEquals(AttemptStatus.WAITING_FOR_TEACHER, sub1.getStatus());
        assertEquals(2.0, sub1.getTotalScore());

        // Teacher marks short answer: BR-08 rejects negative and > max (6/5)
        List<PendingMarkingItem> pending = markingService.listPendingShortAnswers(teacher);
        assertEquals(1, pending.size());
        Long ansId = pending.get(0).getAnswer().getId();

        assertThrows(BusinessRuleException.class, () -> markingService.markShortAnswer(teacher, ansId, -1.0, "Bad"));
        assertThrows(BusinessRuleException.class, () -> markingService.markShortAnswer(teacher, ansId, 6.0, "Too high"));

        // Give 1.0/5.0 so Student 1's Polymorphism score is (0+1)/(2+5) = 1/7 = 14.29% (< 50% -> WEAK!)
        markingService.markShortAnswer(teacher, ansId, 1.0, "Needs clearer example");

        Attempt finalized1 = attemptService.getAttemptDetails(student1, a1.getId());
        assertEquals(AttemptStatus.GRADED, finalized1.getStatus());
        assertEquals(3.0, finalized1.getTotalScore()); // 2 + 0 + 1

        // Student 2 completes and gets 9/9 (100% PASS)
        Attempt a2 = attemptService.startAttempt(student2, quizId, now);
        attemptService.submitAttempt(student2, a2.getId(), Map.of(
                qMcq.getId(), "1",
                qTf.getId(), "false",
                qSa.getId(), "Full answer with example"
        ), now.plusMinutes(4));
        Long ans2Id = markingService.listPendingShortAnswers(teacher).get(0).getAnswer().getId();
        markingService.markShortAnswer(teacher, ans2Id, 5.0, "Excellent!");

        // FR-15: Student 1 dashboard shows Polymorphism as weak topic (< 50%) with up to 3 practice questions
        StudentProgressReport progress = analyticsService.getStudentProgress(student1);
        assertEquals(1, progress.getPastAttempts().size());
        assertTrue(progress.getWeakTopics().stream().anyMatch(w -> w.getTopic().equals("Polymorphism")));
        WeakTopicRecommendation polyRec = progress.getWeakTopics().stream()
                .filter(w -> w.getTopic().equals("Polymorphism")).findFirst().orElseThrow();
        assertFalse(polyRec.getPracticeQuestions().isEmpty());
        assertTrue(polyRec.getPracticeQuestions().size() <= 3);

        // FR-16: Teacher analytics: scores 3.0 (33.33% FAIL) and 9.0 (100% PASS) => avg 6.0, pass rate 50%, high 9.0, low 3.0
        QuizAnalyticsReport report = analyticsService.getQuizAnalytics(teacher, quizId);
        assertEquals(2, report.getGradedAttemptCount());
        assertEquals(6.0, report.getAverageScore());
        assertEquals(50.0, report.getPassRatePercentage());
        assertEquals(9.0, report.getHighestScore());
        assertEquals(3.0, report.getLowestScore());
        assertFalse(report.getHardestQuestions().isEmpty());
        assertTrue(report.getHardestQuestions().size() <= 3);

        // FR-17: CSV Export + Teacher aggregated pass-rate query
        Path csvPath = tempDir.resolve("export.csv");
        analyticsService.exportQuizResultsToCsv(teacher, quizId, csvPath);
        String csv = Files.readString(csvPath);
        assertTrue(csv.contains("Student One"));
        assertTrue(csv.contains("Student Two"));
        assertTrue(csv.contains("PASS"));
        assertTrue(csv.contains("FAIL"));

        Map<Long, Double> teacherRates = analyticsService.getTeacherQuizPassRates(teacher);
        assertEquals(50.0, teacherRates.get(quizId));
    }

    @Test
    void bulkCsvImportAndDraftAnswerAutoSaveWorkCleanly() throws Exception {
        Path importCsv = tempDir.resolve("questions.csv");
        Files.writeString(importCsv, """
                Type,Topic,Difficulty,Marks,Text,OptionsOrCorrect,CorrectIndex
                MCQ,Encapsulation,EASY,2,"Which modifier hides fields?",public|private|protected,1
                TRUE_FALSE,Inheritance,MEDIUM,1,"Java supports single class inheritance.",true,
                """);

        int imported = questionBankService.importQuestionsFromCsv(teacher, course.getId(), importCsv);
        assertEquals(2, imported);

        List<Question> bank = questionBankService.searchQuestions(teacher, course.getId(), null, null, null, null);
        assertEquals(2, bank.size());

        LocalDateTime now = LocalDateTime.now();
        Quiz quiz = new Quiz(null, course.getId(), "AutoSave Quiz", 10, now.minusMinutes(5), now.plusHours(1), QuizStatus.DRAFT);
        quiz.setQuestions(bank);
        quiz = quizService.saveDraftQuiz(teacher, quiz);
        quiz = quizService.publishQuiz(teacher, quiz.getId());

        Attempt att = attemptService.startAttempt(student1, quiz.getId(), now);
        Question firstQ = bank.get(0);
        attemptService.saveDraftAnswer(student1, att.getId(), firstQ.getId(), firstQ.getMarks(), "1");

        Attempt reloaded = attemptService.getAttemptDetails(student1, att.getId());
        assertEquals(1, reloaded.getAnswers().size());
        assertEquals("1", reloaded.getAnswers().get(0).getStudentAnswer());
    }
}
