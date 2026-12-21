package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.model.Attempt;
import com.adaptivelearning.model.AttemptStatus;
import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.UiAnimations;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Timed Student Quiz Attempt screen with persistent countdown timer (FR-11),
 * question progress indicator (SRS Sec 7), auto-submit on timeout, and confirmation (FR-18).
 */
public class TakeQuizView extends BorderPane {
    private final AppContext ctx;
    private final MainShellView shell;
    private final Quiz quiz;
    private final List<Question> questions;
    private final Map<Long, String> answers = new LinkedHashMap<>();

    private Attempt activeAttempt;
    private int currentIndex = 0;
    private int remainingSeconds;
    private Timeline timer;
    private boolean submitted = false;

    private final Label progressLabel = new Label();
    private final Label timerLabel = new Label();
    private final ProgressBar completionBar = new ProgressBar(0);
    private final VBox questionHost = new VBox(14);
    private final FlowPane navPills = new FlowPane(8, 8);
    private final Button prevBtn = new Button("← Previous");
    private final Button nextBtn = new Button("Next →");

    public TakeQuizView(AppContext ctx, MainShellView shell, Quiz quiz) {
        this.ctx = ctx;
        this.shell = shell;
        this.quiz = quiz;
        this.questions = quiz.getQuestions();
        this.remainingSeconds = Math.max(1, quiz.getTimeLimitMinutes() * 60);

        if (this.questions == null || this.questions.isEmpty()) {
            DialogUtil.showError("Cannot Start Quiz", "This quiz has no questions configured.");
            shell.navigate("student-quizzes");
            return;
        }

        try {
            this.activeAttempt = ctx.getQuizAttemptService().startAttempt(
                    ctx.getCurrentUser(), quiz.getId(), LocalDateTime.now());
        } catch (AppException ex) {
            DialogUtil.showError("Cannot Start Quiz", ex.getMessage());
            shell.navigate("student-quizzes");
            return;
        }

        setTop(buildTopBar());
        setCenter(buildMainQuestionCard());
        setRight(buildNavigatorCard());

        renderQuestion(0);
        startCountdown();

        // Keyboard navigation: Left / Right arrows switch questions when not typing in a TextArea
        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (getScene() != null && getScene().getFocusOwner() instanceof TextArea) {
                return;
            }
            if (e.getCode() == KeyCode.RIGHT && currentIndex < questions.size() - 1) {
                renderQuestion(currentIndex + 1);
                e.consume();
            } else if (e.getCode() == KeyCode.LEFT && currentIndex > 0) {
                renderQuestion(currentIndex - 1);
                e.consume();
            }
        });
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.getStyleClass().add("hero-banner");
        bar.setAlignment(Pos.CENTER_LEFT);
        BorderPane.setMargin(bar, new Insets(0, 0, 16, 0));

        VBox info = new VBox(2);
        Label title = new Label(quiz.getCourseCode() + " · " + quiz.getTitle());
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label note = new Label("Your answers are saved as you navigate. The quiz submits automatically at 00:00.");
        note.setStyle("-fx-text-fill: #DCEEFF; -fx-font-size: 12px;");
        info.getChildren().addAll(title, note);
        HBox.setHgrow(info, Priority.ALWAYS);

        progressLabel.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-padding: 8 14 8 14; -fx-background-radius: 10;");
        timerLabel.getStyleClass().add("timer-pill-safe");
        updateTimerDisplay();

        bar.getChildren().addAll(info, progressLabel, timerLabel);
        return bar;
    }

    private VBox buildMainQuestionCard() {
        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        BorderPane.setMargin(card, new Insets(0, 16, 0, 0));

        VBox.setVgrow(questionHost, Priority.ALWAYS);

        prevBtn.getStyleClass().add("btn-secondary");
        prevBtn.setOnAction(e -> {
            if (currentIndex > 0) renderQuestion(currentIndex - 1);
        });

        nextBtn.getStyleClass().add("btn-primary");
        nextBtn.setOnAction(e -> {
            if (currentIndex < questions.size() - 1) renderQuestion(currentIndex + 1);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button submitBtn = new Button("Submit Quiz");
        submitBtn.getStyleClass().add("btn-success");
        submitBtn.setOnAction(e -> {
            if (DialogUtil.confirm("Confirm Submission (FR-18)",
                    "Submit your quiz attempt now?",
                    "You have answered " + countAnswered() + " of " + questions.size() + " questions. You cannot retake this quiz (BR-07).")) {
                finishAndSubmit(false);
            }
        });

        HBox bottomBar = new HBox(10, prevBtn, nextBtn, spacer, submitBtn);
        bottomBar.setAlignment(Pos.CENTER_LEFT);
        UiAnimations.addPressScale(prevBtn);
        UiAnimations.addPressScale(nextBtn);
        UiAnimations.addPressScale(submitBtn);

        completionBar.setMaxWidth(Double.MAX_VALUE);
        completionBar.setStyle("-fx-accent: #0E8EE9;");

        card.getChildren().addAll(completionBar, questionHost, bottomBar);
        return card;
    }

    private VBox buildNavigatorCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPrefWidth(240);

        Label title = new Label("Question Navigator");
        title.getStyleClass().add("section-title");
        Label hint = new Label("Jump to any question:");
        hint.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        card.getChildren().addAll(title, hint, navPills);
        return card;
    }

    private void renderQuestion(int index) {
        int direction = index >= currentIndex ? 1 : -1;
        currentIndex = index;
        Question q = questions.get(index);
        progressLabel.setText("Question " + (index + 1) + " of " + questions.size());
        prevBtn.setDisable(index == 0);
        nextBtn.setDisable(index == questions.size() - 1);

        questionHost.getChildren().clear();

        HBox meta = new HBox(8);
        Label typeBadge = new Label(q.getType().getDisplayName() + " · " + q.getMarks() + " pts");
        typeBadge.getStyleClass().add("badge-info");
        Label topicBadge = new Label(q.getTopic() + " · " + q.getDifficulty());
        topicBadge.getStyleClass().add("badge-warning");
        meta.getChildren().addAll(typeBadge, topicBadge);

        Label prompt = new Label((index + 1) + ". " + q.getText());
        prompt.setWrapText(true);
        prompt.getStyleClass().add("quiz-prompt");

        questionHost.getChildren().addAll(meta, prompt);

        String savedAnswer = answers.getOrDefault(q.getId(), "");

        if (q instanceof MCQQuestion mcq) {
            ToggleGroup group = new ToggleGroup();
            VBox optionsBox = new VBox(10);
            List<String> opts = mcq.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                final int optIdx = i;
                RadioButton rb = new RadioButton(opts.get(i));
                rb.setToggleGroup(group);
                rb.setWrapText(true);
                rb.getStyleClass().add("quiz-option");
                rb.setMaxWidth(Double.MAX_VALUE);
                if (String.valueOf(optIdx).equals(savedAnswer)) {
                    rb.setSelected(true);
                }
                rb.setOnAction(e -> {
                    String val = String.valueOf(optIdx);
                    answers.put(q.getId(), val);
                    persistDraftAnswer(q, val);
                    refreshNavigatorPills();
                });
                optionsBox.getChildren().add(rb);
            }
            questionHost.getChildren().add(optionsBox);

        } else if (q instanceof TrueFalseQuestion) {
            ToggleGroup group = new ToggleGroup();
            RadioButton trueBtn = new RadioButton("True");
            RadioButton falseBtn = new RadioButton("False");
            trueBtn.setToggleGroup(group);
            falseBtn.setToggleGroup(group);
            trueBtn.setStyle("-fx-font-size: 14px; -fx-padding: 10 14 10 14;");
            falseBtn.setStyle("-fx-font-size: 14px; -fx-padding: 10 14 10 14;");
            if ("true".equalsIgnoreCase(savedAnswer)) trueBtn.setSelected(true);
            if ("false".equalsIgnoreCase(savedAnswer)) falseBtn.setSelected(true);
            trueBtn.setOnAction(e -> {
                answers.put(q.getId(), "true");
                persistDraftAnswer(q, "true");
                refreshNavigatorPills();
            });
            falseBtn.setOnAction(e -> {
                answers.put(q.getId(), "false");
                persistDraftAnswer(q, "false");
                refreshNavigatorPills();
            });
            questionHost.getChildren().add(new VBox(10, trueBtn, falseBtn));

        } else {
            Label saHint = new Label("Write your answer below (will be marked by your teacher using the rubric):");
            saHint.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
            TextArea area = new TextArea(savedAnswer);
            area.setPromptText("Type your written response here...");
            area.setWrapText(true);
            area.setPrefRowCount(8);
            area.textProperty().addListener((o, ov, nv) -> {
                answers.put(q.getId(), nv);
                refreshNavigatorPills();
            });
            area.focusedProperty().addListener((o, wasFocused, isFocused) -> {
                if (wasFocused && !isFocused) {
                    persistDraftAnswer(q, area.getText());
                }
            });
            questionHost.getChildren().addAll(saHint, area);
        }

        refreshNavigatorPills();
        UiAnimations.slideHorizontal(questionHost, direction * 18, 200);
    }

    private void refreshNavigatorPills() {
        double pct = questions.isEmpty() ? 0.0 : (double) countAnswered() / questions.size();
        completionBar.setProgress(pct);
        navPills.getChildren().clear();
        for (int i = 0; i < questions.size(); i++) {
            final int idx = i;
            Button pill = new Button(String.valueOf(i + 1));
            pill.setMinSize(40, 40);
            pill.setPrefSize(40, 40);
            pill.setAlignment(Pos.CENTER);
            String val = answers.get(questions.get(i).getId());
            boolean answered = val != null && !val.isBlank();
            if (i == currentIndex) {
                pill.getStyleClass().setAll("nav-pill-current");
            } else if (answered) {
                pill.getStyleClass().setAll("nav-pill-answered");
            } else {
                pill.getStyleClass().setAll("nav-pill-idle");
            }
            pill.setOnAction(e -> renderQuestion(idx));
            navPills.getChildren().add(pill);
        }
    }

    private void startCountdown() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remainingSeconds--;
            updateTimerDisplay();
            if (remainingSeconds <= 0) {
                finishAndSubmit(true);
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void updateTimerDisplay() {
        int mins = Math.max(0, remainingSeconds) / 60;
        int secs = Math.max(0, remainingSeconds) % 60;
        timerLabel.setText(String.format("Time Left: %02d:%02d", mins, secs));
        if (remainingSeconds <= 60) {
            timerLabel.getStyleClass().setAll("timer-pill");
            if (remainingSeconds % 5 == 0) {
                UiAnimations.pulseOnce(timerLabel);
            }
        } else {
            timerLabel.getStyleClass().setAll("timer-pill-safe");
        }
    }

    private long countAnswered() {
        return answers.values().stream().filter(v -> v != null && !v.isBlank()).count();
    }

    private void persistDraftAnswer(Question q, String response) {
        if (submitted || activeAttempt == null) return;
        try {
            ctx.getQuizAttemptService().saveDraftAnswer(
                    ctx.getCurrentUser(), activeAttempt.getId(), q.getId(), q.getMarks(), response);
        } catch (Exception ignored) {
            // Non-blocking crash-recovery save; final submit still saves everything
        }
    }

    public void stopTimer() {
        if (timer != null) {
            timer.stop();
        }
    }

    public boolean isSubmitted() {
        return submitted;
    }

    private void finishAndSubmit(boolean timedOut) {
        if (submitted) return;
        submitted = true;
        if (timer != null) {
            timer.stop();
        }
        try {
            Attempt result = ctx.getQuizAttemptService().submitAttempt(
                    ctx.getCurrentUser(), activeAttempt.getId(), answers, LocalDateTime.now());
            String prefix = timedOut ? "Time expired! Your answers were submitted automatically.\n\n" : "Quiz submitted!\n\n";
            if (result.getStatus() == AttemptStatus.GRADED) {
                DialogUtil.showInfo("Quiz Result",
                        prefix + String.format("Final Score: %.2f / %.2f (%.1f%%)\nResult: %s",
                                result.getTotalScore(), result.getMaxScore(), result.getPercentage(),
                                result.isPassed() ? "PASS" : "FAIL"));
            } else {
                DialogUtil.showInfo("Submitted — Waiting for Teacher",
                        prefix + "Objective questions were auto-graded, and your written short answers are now waiting for teacher rubric marking (FR-12, FR-14).");
            }
            shell.navigate("dashboard");
        } catch (Exception ex) {
            DialogUtil.showError("Submission Error", ex.getMessage());
            shell.navigate("dashboard");
        }
    }
}
