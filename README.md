<p align="center">
  <img src="docs/assets/readme-banner.svg" alt="AdaptiveLearn Hero Banner" width="100%" />
</p>

<p align="center">
  <a href="https://codespaces.new/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System?quickstart=1">
    <img src="https://img.shields.io/badge/🚀_Run_Real_JavaFX_App_in_Browser-Open_in_GitHub_Codespaces-0E8EE9?style=for-the-badge&logo=github&logoColor=white" alt="Run Real JavaFX App in GitHub Codespaces" />
  </a>
  &nbsp;
  <a href="https://github.com/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System/releases/latest">
    <img src="https://img.shields.io/badge/⬇️_Download_Desktop_App-Windows_EXE_%2F_JAR-16A34A?style=for-the-badge&logo=windows&logoColor=white" alt="Download Desktop App v1.0.0" />
  </a>
</p>

<p align="center">
  <a href="#-why-adaptivelearn"><strong>Why AdaptiveLearn</strong></a> &nbsp;•&nbsp;
  <a href="#-interface-showcase"><strong>Interface Showcase</strong></a> &nbsp;•&nbsp;
  <a href="#-features-by-role"><strong>Features</strong></a> &nbsp;•&nbsp;
  <a href="#-architecture"><strong>Architecture</strong></a> &nbsp;•&nbsp;
  <a href="#-quick-start"><strong>Quick Start</strong></a> &nbsp;•&nbsp;
  <a href="#-demo-accounts"><strong>Demo Accounts</strong></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21%20LTS-0E8EE9?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/JavaFX-21-23477D?style=flat-square" alt="JavaFX 21" />
  <img src="https://img.shields.io/badge/UI-AtlantaFX%20%2B%20Ikonli-38BDF8?style=flat-square" alt="AtlantaFX + Ikonli" />
  <img src="https://img.shields.io/badge/Database-SQLite%20(WAL)-0F766E?style=flat-square&logo=sqlite&logoColor=white" alt="SQLite" />
  <img src="https://img.shields.io/badge/Tests-23%2F23%20Passing-16A34A?style=flat-square&logo=junit5&logoColor=white" alt="JUnit 5" />
  <img src="https://img.shields.io/badge/Warnings-0-16A34A?style=flat-square" alt="Zero Warnings" />
  <img src="https://img.shields.io/badge/License-MIT-6366F1?style=flat-square" alt="MIT License" />
</p>

---

## ✨ Why AdaptiveLearn?

**AdaptiveLearn** is a full-featured desktop Learning Management, Assessment, and Academic Analytics System built for academic institutes. It combines **clean Object-Oriented Java architecture**, **local SQLite persistence**, and a **modern Eduva + Midnight Glass JavaFX interface** so teachers can run timed assessments and rubric marking effortlessly while students receive personalized weak-topic practice.

<table>
  <tr>
    <td width="33%" valign="top">
      <h3>🎨 Dual-Theme Modern UI</h3>
      Instant <strong>Light &amp; Midnight Dark Glass</strong> toggle (<code>Ctrl+D</code>), AtlantaFX Primer controls, crisp <strong>Ikonli Feather</strong> vector icons, animated collapsible sidebar, and floating toast notifications.
    </td>
    <td width="33%" valign="top">
      <h3>🧠 Adaptive Learning Loop</h3>
      Auto-grades MCQ &amp; True/False polymorphically, flags <strong>Weak Topics (&lt;50%)</strong>, and launches an <strong>Interactive Practice Modal</strong> with instant self-check feedback.
    </td>
    <td width="33%" valign="top">
      <h3>📊 Real-Time Analytics</h3>
      Sweeping <strong>Radial Mastery Gauges</strong>, 28-day <strong>Activity Heatmap</strong>, Pass Rate &amp; Score Distribution charts, Top 3 Most-Missed Questions, and one-click <strong>CSV Export</strong>.
    </td>
  </tr>
</table>

---

## 🖼️ Interface Showcase

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/01-login-dark.png" alt="AdaptiveLearn Login Screen (Dark Glass)" width="100%" /><br/>
      <sub><strong>Split-Screen Login (Midnight Glass)</strong> · AdaptiveLearn logo, PBKDF2 auth &amp; one-click demo fill</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/02-student-dashboard-dark.png" alt="Student Progress Dashboard (Dark Glass)" width="100%" /><br/>
      <sub><strong>Student Dashboard</strong> · Radial Mastery Gauge, 28-Day Heatmap, Past Attempts &amp; Weak Topics</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/04-take-quiz-dark.png" alt="Timed Take Quiz Screen" width="100%" /><br/>
      <sub><strong>Timed Quiz Mode</strong> · Live countdown, auto-save, keyboard arrows &amp; centered navigator pills</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/03-teacher-analytics-light.png" alt="Teacher Analytics and CSV Export (Eduva Light)" width="100%" /><br/>
      <sub><strong>Class Analytics &amp; CSV (Eduva Light)</strong> · Score BarChart, Class Pass Ring, Top 3 Hardest &amp; CSV</sub>
    </td>
  </tr>
</table>

> [!TIP]
> **Want to test the real JavaFX 21 app without installing Java locally?** Click [**Open in GitHub Codespaces**](https://codespaces.new/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System?quickstart=1) above — it launches the actual Java 21 + JavaFX 21 + SQLite application inside a live browser desktop (`noVNC` on port `6080`). You can also view all 8 screen mockups in [docs/mockups/UI_MOCKUPS.md](docs/mockups/UI_MOCKUPS.md).

---

## 🎯 Features by Role

### 🛡️ Administrator
- **User Account Lifecycle (`FR-02`):** Create, edit, activate, and deactivate Admin, Teacher, and Student accounts (deactivated users are blocked from signing in).
- **Course & Enrollment Management (`FR-04`, `BR-10`):** View all institute courses and enroll or remove students with duplicate-enrollment protection.
- **Audit Trail & Demo Reset (`FR-20`):** Inspect system activity logs, export logs to CSV, or restore the clean demo dataset in one confirmation-gated click.

### 👩‍🏫 Teacher
- **Course Management (`FR-03`):** Create, edit, and archive courses (archived courses are automatically hidden from students).
- **Smart Question Bank (`FR-05`–`FR-07`, `BR-01`–`BR-03`, `BR-09`):** Manage **MCQ**, **True/False**, and **Rubric-backed Short Answer** questions with real-time search, multi-filter, sortable columns, **Bulk CSV Import**, and copy-on-edit protection for questions used in published quizzes.
- **Quiz Builder (`FR-08`, `FR-09`, `BR-04`, `BR-05`):** Auto-calculated total marks, schedule windows, **Preview as Student**, **Clone as Draft**, and confirmation-gated publishing.
- **Rubric Marking Queue (`FR-13`, `BR-08`):** Grade written short answers criterion-by-criterion with live bounds validation, feedback, and an auto-updating sidebar badge.
- **Class Analytics & CSV (`FR-16`, `FR-17`):** Per-quiz average score, pass rate (`≥ 50%`), highest/lowest scores, score distribution chart, Top 3 most-missed questions, and CSV export.

### 🎓 Student
- **Timed Assessments (`FR-10`–`FR-12`, `BR-06`, `BR-07`):** Filter quizzes by course or status, launch open quizzes with a live countdown timer, crash-safe draft answer auto-save, `←`/`→` keyboard navigation, and automatic submission at `00:00`.
- **Rich Result Review (`FR-14`):** Results remain `Pending` until all written answers are graded; graded attempts open a visual **Result Review Modal** with a radial gauge and per-question feedback.
- **Adaptive Progress & Practice (`FR-15`):** Track overall mastery on a sweeping **Radial Gauge**, view your **28-Day Activity Heatmap**, and launch **Interactive Practice** on any weak topic (`< 50%`).

---

## 🏗️ Architecture

AdaptiveLearn enforces a strict **3-Layer Architecture (`NFR-04`)** verified automatically by `ArchitectureAndNfrAuditTest` (zero SQL or JDBC imports allowed in UI, Service, or Model packages):

```mermaid
flowchart LR
    UI["🖥️ UI Layer<br/>JavaFX 21 · AtlantaFX · Ikonli<br/>com.adaptivelearning.ui"]
    SVC["⚙️ Service Layer<br/>BR-01..BR-10 · RoleGuard<br/>com.adaptivelearning.service"]
    REPO["💾 Repository Layer<br/>Batched JDBC · SQLite WAL<br/>com.adaptivelearning.repository"]
    DB[("🗄️ SQLite<br/>adaptive-learning.db")]

    UI --> SVC --> REPO --> DB
```

- **OOP Foundations:** Abstract `Question` superclass (`MCQQuestion`, `TrueFalseQuestion`, `ShortAnswerQuestion`), interfaces (`Gradable`, `Exportable`, `Timed`), generic `Repository<T, ID>`, composition (`ShortAnswerQuestion → Rubric → RubricCriterion`, `Attempt → Answer`), and a typed `AppException` hierarchy.
- **High Performance (`NFR-03`):** SQLite `WAL` mode, indexed tables, batched `IN (...)` loading eliminating N+1 queries, and single-query aggregate pass rates — benchmarked `< 1s` on 500 questions and 100 attempts.

---

## 🚀 Quick Start

### Option 1: Run the Real JavaFX App in Your Browser (Zero Local Install)
Click [**Open in GitHub Codespaces**](https://codespaces.new/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System?quickstart=1). The included [.devcontainer/devcontainer.json](.devcontainer/devcontainer.json) provisions **JDK 21 + Maven + a live noVNC desktop**, compiles the project, and launches the **real JavaFX 21 application** on forwarded port `6080` directly in your browser.

### Option 2: Download Pre-Built Windows Desktop App (GitHub Releases)
Download from the [**Latest GitHub Release (`v1.0.0`)**](https://github.com/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System/releases/latest):
- **Native Windows `.exe` (No Java Required):** Unzip **`AdaptiveLearn-v1.0.0-win-portable.zip`** and double-click **`AdaptiveLearn.exe`** (includes a bundled Java 21 runtime).
- **Runnable JAR (Requires JDK 21 — recommended if Windows Smart App Control blocks unsigned `.exe` files):** Double-click **`AdaptiveLearn-v1.0.0-win.jar`** or run:

```powershell
java -jar AdaptiveLearn-v1.0.0-win.jar
```

> [!NOTE]
> To rebuild the native Windows `.exe` bundle locally, run `.\scripts\build-win-exe.ps1` (uses JDK 21's built-in `jpackage`).

### Option 3: Build & Run Locally from Source
**Prerequisites:** **JDK 21** (e.g., Eclipse Temurin 21) and **Apache Maven 3.9+**

```powershell
# 1. Compile (0 warnings), run all 23 JUnit 5 & JavaFX E2E tests, and build the runnable JAR
mvn clean verify

# 2. Launch the AdaptiveLearn desktop application via Maven
mvn javafx:run

# Or launch the self-contained runnable JAR directly
java -jar target/adaptivelearn-runnable.jar
```

> [!NOTE]
> On first launch, `adaptive-learning.db` is created automatically in the project root and seeded with a rich fictional dataset (14 users, 6 courses, 33 questions, 8 quizzes, 25 attempts across 28 days, and 6 pending short answers).

---

## 🔑 Demo Accounts

| Role | Username | Password | What to Try First |
|---|---|---|---|
| **Admin** | `admin` | `admin123` | Manage 14 users, enroll students, inspect & export Activity Log, try *Reset Demo Data* |
| **Teacher** | `teacher1` | `teacher123` | Filter 33 questions, *Preview* & *Clone* quizzes, grade 5 pending short answers, export CSV |
| **Student** | `student1` | `student123` | Explore the 28-day heatmap & mastery gauge, try *Interactive Practice*, or start an open quiz |
| **Deactivated** | `inactive_student` | `student123` | Verify deactivated-account login protection (`FR-02`) |

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
|---|---|
| `Ctrl + D` | Toggle **Eduva Light** / **Midnight Dark Glass** theme |
| `F1` | Open Quick Guide & Keyboard Shortcuts modal |
| `←` / `→` | Navigate Previous / Next question during a quiz |
| `Enter` | Sign in from the Password field |

---

<details>
<summary><strong>📂 Project Structure &amp; Test Suite Overview (Click to expand)</strong></summary>

```text
pom.xml                                  Maven build (Java 21, JavaFX 21, AtlantaFX, Ikonli, SQLite, JUnit 5)
src/main/java/com/adaptivelearning/
  App.java, Launcher.java                JavaFX entry points
  model/, model/question/                Domain entities, Question hierarchy, Gradable / Exportable / Timed
  exception/                             Custom domain & field-level validation exceptions
  util/                                  PBKDF2 PasswordHasher, RFC 4180 CsvExporter, SessionContext
  repository/                            DatabaseManager (WAL), batched JDBC repositories, DemoDataSeeder
  service/                               Business rules (BR-01..10), RoleGuard, analytics, CSV import/export
  ui/, ui/controller/                    AppLogo, RadialGauge, ActivityHeatmap, UiAnimations, all JavaFX views
src/main/resources/
  css/eduva-theme.css, eduva-dark.css    Light & Midnight Glass themes
  db/schema.sql                          SQLite schema with FK, UNIQUE, CHECK constraints & indexes
  images/logo-adaptive-pulse.svg         Official AdaptiveLearn vector logo
src/test/java/com/adaptivelearning/
  ArchitectureAndNfrAuditTest.java       NFR-04 strict 3-layer separation audit (3 tests)
  model/DomainAndUtilTest.java           Polymorphic grading, PBKDF2 hashing, CSV export (5 tests)
  repository/RepositoryIntegrationTest   SQLite persistence, seeder, NFR-03 500q/100a <1s benchmark (3 tests)
  service/CoreServicesTest.java          FR-01..04, FR-20, BR-10, NFR-05 role checks, password change (6 tests)
  service/AssessmentAndAnalyticsServicesTest  BR-01..09, FR-05..17, CSV import/export, auto-save (4 tests)
  ui/JavaFxUiEndToEndTest.java           Real JavaFX toolkit E2E across all roles, Light/Dark & empty states (2 tests)
```

</details>

<details>
<summary><strong>📚 Project Documentation Links</strong></summary>

- [UI/UX Mockups & Design System](docs/mockups/UI_MOCKUPS.md)
- [Software Requirements Specification (PDF)](docs/week2/SRS_Adaptive_Learning_System.pdf)
- [System Architecture](docs/week2/architecture.md)
- [Class Diagram Notes](class-diagram-notes.md)

</details>

---

<p align="center">
  Released under the <a href="LICENSE"><strong>MIT License</strong></a> · Built with Java 21 &amp; JavaFX 21
</p>
