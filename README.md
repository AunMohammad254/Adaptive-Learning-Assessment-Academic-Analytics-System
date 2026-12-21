<p align="center">
  <img src="src/main/resources/images/logo-adaptive-pulse.svg" alt="AdaptiveLearn Logo" width="96" height="96" />
</p>

<h1 align="center">AdaptiveLearn — Adaptive Learning, Assessment &amp; Academic Analytics System</h1>

<p align="center">
  A modern desktop Learning Management, Assessment &amp; Academic Analytics application built with <strong>Java 21</strong>, <strong>JavaFX 21</strong>, <strong>AtlantaFX</strong>, <strong>Ikonli Feather Icons</strong>, and <strong>SQLite (JDBC)</strong>.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21%20LTS-0E8EE9?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/JavaFX-21-23477D?style=for-the-badge" alt="JavaFX 21" />
  <img src="https://img.shields.io/badge/SQLite-WAL%20Mode-38BDF8?style=for-the-badge&logo=sqlite&logoColor=0B1220" alt="SQLite" />
  <img src="https://img.shields.io/badge/JUnit%205-23%2F23%20Passing-16A34A?style=for-the-badge" alt="JUnit 5" />
  <img src="https://img.shields.io/badge/License-MIT-6366F1?style=for-the-badge" alt="MIT License" />
</p>

---

## Highlights & Visual Experience

- **Dual Theme System (`Ctrl + D`):** Live switcher between **Eduva Light** and **Midnight Glass & Neon Dark** themes powered by AtlantaFX Primer + custom CSS.
- **Fluid Animations & Micro-Interactions:** Smooth view transitions, staggered KPI entrances, animated count-up metrics, sweeping **Radial Mastery Gauges**, hover-lift cards, horizontal quiz slide transitions, and floating AtlantaFX toast notifications.
- **Collapsible Animated Sidebar:** Smoothly switches between a full navigation menu (`248px`) and a centered icon-only rail (`78px`) with crisp **Ikonli Feather** vector icons.
- **28-Day Learning Activity Heatmap & Interactive Charts:** Track study streaks, pass rates (`BarChart`), user role distribution (`PieChart`), and student score distributions in real time.

---

## Complete Feature Set

### Role-Based Workspaces (`FR-01` – `FR-20`)

| Role | Key Capabilities |
|---|---|
| **Admin** | Create, edit, activate, and deactivate user accounts (`FR-02`); view all courses and manage student enrollments with duplicate protection (`FR-04`, `BR-10`); inspect and export the System Activity Log (`FR-20`); one-click **Reset Demo Data** for live presentations. |
| **Teacher** | Create, edit, and archive own courses (`FR-03`); manage a searchable, filterable, sortable **Question Bank** supporting MCQ, True/False, and Rubric-backed Short Answers (`FR-05`–`FR-07`, `BR-01`–`BR-03`, `BR-09`); **Bulk CSV Question Import**; build, **Preview as Student**, **Clone as Draft**, and publish timed quizzes (`FR-08`, `FR-09`, `BR-04`, `BR-05`); grade pending short answers against rubric criteria (`FR-13`, `BR-08`); view class analytics (average, pass rate `≥ 50%`, high/low, Top 3 most-missed questions) and export results to CSV (`FR-16`, `FR-17`). |
| **Student** | View active enrolled courses; search/filter available quizzes and take timed assessments with a live countdown timer, auto-submit at `00:00`, crash-safe draft answer auto-save, and polymorphic auto-grading (`FR-10`–`FR-12`, `BR-06`, `BR-07`); inspect graded results in a rich **Result Review Modal** (`FR-14`); monitor topic mastery bars, 28-day activity heatmap, and **Interactive Adaptive Practice** for weak topics `< 50%` (`FR-15`). |
| **All Roles** | Salted **PBKDF2-HMAC-SHA256** authentication (`NFR-05`), self-service **Change My Password**, confirmation dialogs before destructive/final actions (`FR-18`), and Quick Guide & Shortcuts (`F1`). |

---

## Architecture (`NFR-04`)

Strict 3-layer desktop architecture enforced by automated unit tests (`ArchitectureAndNfrAuditTest` verifies zero SQL/JDBC in `ui`, `service`, and `model`):

```mermaid
flowchart LR
    UI["UI Layer<br/>JavaFX 21 · AtlantaFX · Ikonli<br/>com.adaptivelearning.ui"]
    SVC["Service Layer<br/>Business Rules (BR-01..10) &amp; RoleGuard<br/>com.adaptivelearning.service"]
    REPO["Repository Layer<br/>Batched JDBC · WAL Mode<br/>com.adaptivelearning.repository"]
    DB[("SQLite<br/>adaptive-learning.db")]

    UI --> SVC --> REPO --> DB
```

- **OOP Design:** Abstract `Question` hierarchy (`MCQQuestion`, `TrueFalseQuestion`, `ShortAnswerQuestion`), interfaces (`Gradable`, `Exportable`, `Timed`), generic `Repository<T, ID>`, composition (`ShortAnswerQuestion → Rubric → RubricCriterion`, `Attempt → Answer`), and custom exception hierarchy (`AppException`, `ValidationException`, `BusinessRuleException`, `DuplicateEnrollmentException`, `AuthorizationException`).
- **Performance (`NFR-03`):** SQLite `WAL` mode, indexed tables, batched `IN (...)` hydration for questions/options/rubrics/answers, and single-query aggregate pass rates — verified under 1 second with 500 questions and 100 attempts.

---

## Getting Started

### Prerequisites
- **JDK 21** (e.g., Eclipse Temurin 21)
- **Apache Maven 3.9+**

### Build, Test & Run Locally

```powershell
# Compile, run all 23 unit/integration/NFR/JavaFX UI tests, and package JAR
mvn clean verify

# Launch the desktop application
mvn javafx:run
```

> **Note:** On first launch, `adaptive-learning.db` is created automatically and populated with a rich fictional demo dataset (`NFR-06`, `NFR-07`).

---

## Demo Accounts (Auto-Seeded)

| Role | Username | Password | Highlights |
|---|---|---|---|
| **Admin** | `admin` | `admin123` | 14 users, 6 courses (1 archived), enrollments, activity logs, demo reset |
| **Teacher** | `teacher1` | `teacher123` | 33+ questions, draft & published quizzes, 5 pending rubric markings, analytics & CSV |
| **Student** | `student1` | `student123` | Past graded & pending attempts, 2 weak topics (`<50%`) with interactive practice, 1 open quiz ready to start |
| **Deactivated** | `inactive_student` | `student123` | Demonstrates blocked login for deactivated accounts (`FR-02`) |

---

## Keyboard Shortcuts

| Shortcut | Action |
|---|---|
| `Ctrl + D` | Toggle Light / Dark theme anywhere |
| `F1` | Open Quick Guide & Keyboard Shortcuts modal |
| `←` / `→` | Navigate Previous / Next question during a quiz |
| `Enter` | Sign in from the Password field |

---

## Project Layout

```text
pom.xml                                  Maven configuration (Java 21, JavaFX 21, AtlantaFX, Ikonli, SQLite, JUnit 5)
src/main/java/com/adaptivelearning/
  App.java, Launcher.java                Application entry points
  model/, model/question/                Domain entities, Question hierarchy, Gradable/Exportable/Timed
  exception/                             Custom domain & field-level validation exceptions
  util/                                  PBKDF2 PasswordHasher, RFC 4180 CsvExporter, SessionContext
  repository/                            DatabaseManager (WAL), batched JDBC repositories, DemoDataSeeder
  service/                               Business rules (BR-01..10), RoleGuard, analytics, CSV import/export
  ui/, ui/controller/                    AppLogo, RadialGauge, ActivityHeatmap, UiAnimations, all JavaFX screens
src/main/resources/
  css/eduva-theme.css, eduva-dark.css    Light & Dark Glass themes
  db/schema.sql                          SQLite schema with FK/UNIQUE/CHECK constraints & indexes
  images/logo-adaptive-pulse.svg         Official AdaptiveLearn vector logo
src/test/java/com/adaptivelearning/      23 JUnit 5 tests (Domain, Repository/NFR-03, Services, NFR-04 Audit, JavaFX E2E)
docs/                                    SRS, architecture diagrams, and Eduva UI/UX mockups
```

---

## Documentation

- [UI/UX Mockups & Design System](docs/mockups/UI_MOCKUPS.md)
- [Software Requirements Specification (PDF)](docs/week2/SRS_Adaptive_Learning_System.pdf)
- [System Architecture](docs/week2/architecture.md)
- [Class Diagram Notes](class-diagram-notes.md)

## License

Released under the [MIT License](LICENSE).
