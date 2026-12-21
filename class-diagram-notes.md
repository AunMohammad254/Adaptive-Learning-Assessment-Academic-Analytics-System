# Class Diagram Notes (Week 2) – M2

> **Status:** working draft, Step 1 only. The final one-page design notes will go at the top of this file.
> Candidate list drafted with AI help (see `docs/ai-usage.md`). Decisions below are mine and still to be confirmed.

## Step 1: Candidate classes

Source: SRS v0.1 (sections 3, 5, 6) and the team proposal.

### Likely domain classes

- **Users:** User, Admin, Teacher, Student
- **Courses:** Course, Enrollment
- **Questions:** Question, MCQQuestion, TrueFalseQuestion, ShortAnswerQuestion, QuestionBank
- **Quizzes:** Quiz, Attempt, Answer
- **Marking:** Rubric, RubricCriterion
- **Results and analytics:** GradeReport (score, percentage, feedback), ProgressAnalyzer (weak topics, average per topic)

### Only attributes or enums (not classes)

- Attributes: topic, marks, text, title, time limit, open/close date, total marks, feedback
- `Difficulty` enum: Easy / Medium / Hard
- `Role` enum: Admin / Teacher / Student
- Status enums: "Waiting for teacher", Draft / Published

### Screens or UI things (not domain classes)

- Dashboard, confirmation dialog, countdown timer display, marking list
- CSV file: it is the output of `Exportable`, not a class

### Borderline: my decision needed

| # | Question | Options | My decision | Why (one line) |
|---|----------|---------|-------------|----------------|
| 1 | MCQ options (BR-01: 2–6 options, exactly one correct) | small `McqOption` class (text, isCorrect) **or** `List<String>` + `correctIndex` | _TBD_ | _TBD_ |
| 2 | Topic | plain `String` **or** separate `Topic` class (FR-15 groups by topic) | _TBD_ | _TBD_ |
| 3 | GradeReport | separate class (as in the proposal) **or** computed values inside `Attempt` | _TBD_ | _TBD_ |
| 4 | Services (QuizService, GradingService, ...) | go in the `service` package; not counted in the 8 domain classes | _TBD_ | _TBD_ |

### Note for Step 5 (relationships)

The proposal says a Quiz **owns** its questions (composition). But questions also live in the QuestionBank (aggregation), and BR-09 says a question used in a published quiz cannot be deleted. These three together make a plain composition hard to defend. To be resolved in Step 5.
