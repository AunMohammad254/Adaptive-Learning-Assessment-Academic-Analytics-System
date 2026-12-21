package com.adaptivelearning.service;

import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.repository.*;
import com.adaptivelearning.util.CsvExporter;

import java.nio.file.Path;
import java.util.*;

/**
 * Generates Student adaptive progress reports (FR-15) and Teacher class analytics + CSV export (FR-16, FR-17).
 */
public class AnalyticsService {
    private final AttemptRepository attemptRepository;
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;
    private final CourseRepository courseRepository;
    private final CourseService courseService;

    public AnalyticsService(AttemptRepository attemptRepository, QuestionRepository questionRepository,
                            QuizRepository quizRepository, CourseRepository courseRepository,
                            CourseService courseService) {
        this.attemptRepository = attemptRepository;
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
        this.courseRepository = courseRepository;
        this.courseService = courseService;
    }

    public StudentProgressReport getStudentProgress(User student) {
        RoleGuard.requireRole(student, Role.STUDENT);

        List<Attempt> pastAttempts = attemptRepository.findByStudentId(student.getId());

        // Batch-load all referenced questions in 1 query (eliminates N+1)
        Set<Long> questionIds = new HashSet<>();
        for (Attempt attempt : pastAttempts) {
            if (attempt.getStatus() == AttemptStatus.GRADED) {
                for (Answer ans : attempt.getAnswers()) {
                    if (ans.getMarksAwarded() != null) {
                        questionIds.add(ans.getQuestionId());
                    }
                }
            }
        }
        Map<Long, Question> questionsById = questionRepository.findByIds(questionIds);

        Map<String, double[]> topicTotals = new LinkedHashMap<>(); // [earned, max]
        double totalEarnedAll = 0.0;
        double totalMaxAll = 0.0;

        for (Attempt attempt : pastAttempts) {
            if (attempt.getStatus() != AttemptStatus.GRADED) {
                continue;
            }
            totalEarnedAll += attempt.getTotalScore();
            totalMaxAll += attempt.getMaxScore();

            for (Answer ans : attempt.getAnswers()) {
                if (ans.getMarksAwarded() == null) continue;
                Question q = questionsById.get(ans.getQuestionId());
                if (q == null) continue;
                String topic = q.getTopic();
                double[] acc = topicTotals.computeIfAbsent(topic, k -> new double[]{0.0, 0.0});
                acc[0] += ans.getMarksAwarded();
                acc[1] += ans.getMaxMarks();
            }
        }

        List<TopicPerformance> topicPerformances = new ArrayList<>();
        for (Map.Entry<String, double[]> entry : topicTotals.entrySet()) {
            topicPerformances.add(new TopicPerformance(entry.getKey(), entry.getValue()[0], entry.getValue()[1]));
        }
        topicPerformances.sort(Comparator.comparingDouble(TopicPerformance::getAveragePercentage));

        List<Long> enrolledCourseIds = courseRepository.findActiveEnrolledByStudentId(student.getId())
                .stream().map(Course::getId).toList();

        List<WeakTopicRecommendation> weakTopics = new ArrayList<>();
        for (TopicPerformance tp : topicPerformances) {
            if (tp.isWeak()) {
                List<Question> practice = questionRepository.findPracticeQuestionsForTopic(enrolledCourseIds, tp.getTopic(), 3);
                weakTopics.add(new WeakTopicRecommendation(tp.getTopic(), tp.getAveragePercentage(), practice));
            }
        }

        double overallAvg = totalMaxAll > 0 ? (totalEarnedAll / totalMaxAll) * 100.0 : 0.0;
        return new StudentProgressReport(student.getId(), pastAttempts, topicPerformances, weakTopics, overallAvg);
    }

    public QuizAnalyticsReport getQuizAnalytics(User actor, Long quizId) {
        RoleGuard.requireRole(actor, Role.TEACHER, Role.ADMIN);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quizId + " was not found."));
        if (actor.getRole() == Role.TEACHER) {
            Course course = courseService.getCourseOrThrow(quiz.getCourseId());
            courseService.verifyTeacherOwnsCourse(actor, course);
        }

        List<Attempt> gradedAttempts = attemptRepository.findByQuizId(quizId).stream()
                .filter(a -> a.getStatus() == AttemptStatus.GRADED)
                .toList();

        if (gradedAttempts.isEmpty()) {
            return new QuizAnalyticsReport(quiz.getId(), quiz.getTitle(), quiz.getCourseCode(),
                    quiz.getTotalMarks(), 0, 0.0, 0.0, 0.0, 0.0, List.of(), List.of());
        }

        double sum = 0.0;
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        int passed = 0;

        Map<Long, int[]> questionMissCounts = new HashMap<>(); // [wrongCount, totalCount]
        for (Attempt a : gradedAttempts) {
            double score = a.getTotalScore();
            sum += score;
            highest = Math.max(highest, score);
            lowest = Math.min(lowest, score);
            if (a.isPassed()) {
                passed++;
            }
            for (Answer ans : a.getAnswers()) {
                if (ans.getMarksAwarded() == null) continue;
                int[] counts = questionMissCounts.computeIfAbsent(ans.getQuestionId(), k -> new int[]{0, 0});
                counts[1]++;
                // Consider a question missed if earned < 50% of its max marks
                if (ans.getMaxMarks() > 0 && (ans.getMarksAwarded() / ans.getMaxMarks()) < 0.5) {
                    counts[0]++;
                }
            }
        }

        double avg = sum / gradedAttempts.size();
        double passRate = ((double) passed / gradedAttempts.size()) * 100.0;

        Map<Long, Question> missedQuestions = questionRepository.findByIds(questionMissCounts.keySet());
        List<HardestQuestionStat> hardest = new ArrayList<>();
        for (Map.Entry<Long, int[]> entry : questionMissCounts.entrySet()) {
            if (entry.getValue()[0] <= 0) continue;
            Question q = missedQuestions.get(entry.getKey());
            if (q != null) {
                hardest.add(new HardestQuestionStat(q.getId(), q.getText(), q.getTopic(), q.getType(),
                        entry.getValue()[0], entry.getValue()[1]));
            }
        }
        hardest.sort(Comparator.comparingInt(HardestQuestionStat::getWrongCount).reversed()
                .thenComparingDouble(HardestQuestionStat::getWrongRatePercentage).reversed());
        List<HardestQuestionStat> top3 = hardest.size() > 3 ? hardest.subList(0, 3) : hardest;

        return new QuizAnalyticsReport(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getCourseCode(),
                quiz.getTotalMarks(),
                gradedAttempts.size(),
                avg,
                passRate,
                highest,
                lowest,
                top3,
                gradedAttempts
        );
    }

    public void exportQuizResultsToCsv(User actor, Long quizId, Path targetFile) {
        QuizAnalyticsReport report = getQuizAnalytics(actor, quizId);
        CsvExporter.exportToFile(report, targetFile);
    }

    public Map<Long, Double> getTeacherQuizPassRates(User teacher) {
        RoleGuard.requireRole(teacher, Role.TEACHER);
        return attemptRepository.findPassRatesByTeacherId(teacher.getId());
    }

    public Map<Long, Question> getQuestionsByIds(Collection<Long> ids) {
        return questionRepository.findByIds(ids);
    }
}
