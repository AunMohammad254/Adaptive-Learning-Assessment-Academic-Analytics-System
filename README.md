# Adaptive Learning, Assessment & Academic Analytics System

A complete desktop learning, assessment, and analytics application written in **Java 21**, **JavaFX 21**, and **SQLite (JDBC)**, styled with an Eduva-inspired modern LMS interface.

## Implemented Features (SRS FR-01 to FR-20 & BR-01 to BR-10)

- **Authentication & Role-Based Menus (`FR-01`, `NFR-05`):** Salted PBKDF2-HMAC-SHA256 password hashing, service-layer role enforcement (`RoleGuard`), and role-specific sidebar menus for **Admin**, **Teacher**, and **Student**.
- **User Accounts (`FR-02`):** Admin can create, edit, activate, and deactivate accounts. Deactivated accounts cannot log in.
- **Courses & Enrollments (`FR-03`, `FR-04`, `BR-10`):** Teachers create, edit, and archive their own courses (archived courses are hidden from students). Admins enroll and remove students with duplicate-enrollment protection.
- **Question Bank (`FR-05`, `FR-06`, `FR-07`, `BR-01..03`, `BR-09`):** Supports **MCQ** (2–6 options, 1 correct), **True/False**, and **Short Answer** (with weighted **Rubric** criteria). Search by text, filter by course/type/topic/difficulty, sort by any column, inline validation, and copy-on-edit / delete protection for questions used in published quizzes.
- **Quiz Builder (`FR-08`, `FR-09`, `BR-04`, `BR-05`):** Auto-calculated total marks, 1–180 minute time limits, open/close date validation, confirmation-gated publishing, and post-publish locking.
- **Timed Quiz Attempts & Auto-Grading (`FR-10`, `FR-11`, `FR-12`, `BR-06`, `BR-07`):** Live countdown timer with automatic submission at `00:00`, question progress indicator, single-attempt & enrollment/window enforcement, polymorphic auto-grading (`Gradable`) for MCQ & True/False, and `Waiting for teacher` status for Short Answers.
- **Rubric Marking (`FR-13`, `FR-14`, `BR-08`):** Teacher marking queue with per-criterion rubric scoring, strict `0 ≤ marks ≤ max` bounds validation, feedback, and automatic result release once all answers in an attempt are graded.
- **Adaptive Student Progress (`FR-15`):** Past attempts (hiding score until fully graded), average score per topic, and automatic **Weak Topics (< 50%)** list with up to 3 interactive practice questions each.
- **Teacher Analytics & CSV Export (`FR-16`, `FR-17`, `FR-20`):** Per-quiz Average Score, Pass Rate (`≥ 50%`), Highest/Lowest scores, Top 3 Most-Missed Questions, RFC 4180 CSV export (`Exportable`), and system Activity Log.
- **Safety & Reliability (`FR-18`, `FR-19`, `NFR-02`, `NFR-03`, `NFR-04`, `NFR-06`, `NFR-07`):** Confirmation dialogs before destructive/final actions, auto-created SQLite database (`adaptive-learning.db`), strict 3-layer separation, and fictional demo data seeded automatically on first run.

## Demo Accounts (Auto-Seeded on First Run)

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Teacher | `teacher1` | `teacher123` |
| Student | `student1` | `student123` |

## Build, Test & Run Locally

```powershell
# Run full compilation, unit/integration tests, NFR audits, and JAR packaging
mvn clean verify

# Launch the JavaFX desktop app
mvn javafx:run
```

## UI/UX Mockups & Design Docs

- [UI/UX Mockups & Eduva Design System](docs/mockups/UI_MOCKUPS.md)
- [SRS (PDF)](docs/week2/SRS_Adaptive_Learning_System.pdf)
- [Architecture](docs/week2/architecture.md)

## License

[MIT](LICENSE)
