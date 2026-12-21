# UI/UX Mockups & Design System (Eduva LMS Aesthetic)

> **Presented prior to implementation** for the **Adaptive Learning, Assessment & Academic Analytics System** (Java 21, JavaFX 21, SQLite).
> Inspired by the [Eduva Learning Management System Dashboard UI Figma Template](https://www.figma.com/community/file/1653636936200947929/eduva-learning-management-system-dashboard-ui-figma-template).

---

## 1. Visual Design System (Eduva Palette & Tokens)

| Token | Hex | Usage |
|---|---|---|
| `Primary Blue` | `#2A56BD` | Primary CTAs, active sidebar item, key metric highlights |
| `Accent Sky` | `#73B1E4` | Secondary accents, chart bars, hover highlights |
| `Ice Blue Canvas` | `#F0F7FB` | Application workspace background & table headers |
| `Surface White` | `#FFFFFF` | Cards, dialogs, tables, input containers |
| `Deep Navy` | `#071026` | Fixed left sidebar, primary headings, focused quiz header |
| `Slate Text` | `#424A4D` | Body copy, labels |
| `Muted Neutral` | `#91AECA` | Input borders, inactive sidebar items, dividers |
| `Success` | `#16A34A` / `#DCFCE7` | Graded / Active / Pass badges & success toasts |
| `Warning` | `#B45309` / `#FEF3C7` | Draft / Pending / BR-09 protection notices |
| `Danger` | `#DC2626` / `#FEF2F2` | Inline field errors, weak topics (<50%), countdown timer, destructive actions |

- **Typography:** `Segoe UI` (Windows native) / `System`, clean hierarchy (`20px` page title, `15px` card headers, `13px` body/controls, `11px` uppercase table headers & KPI labels).
- **Consistent Layout:** 230px fixed Deep Navy sidebar (dynamically populated per role), 68px white top header bar with screen title + role badge, scrollable Ice Blue content canvas with 12px rounded cards.
- **UX Guarantees:** Inline field validation errors (FR-06), helpful empty-state messages on every table/list, and mandatory `Are you sure?` confirmation dialogs before Delete, Archive, Publish, or Submit (FR-18).

---

## 2. Role-Based Navigation Flow

```mermaid
flowchart LR
    Login["01 Login Screen (FR-01)"]
    Login -->|Admin| AD["Admin Dashboard"]
    Login -->|Teacher| TD["Teacher Dashboard"]
    Login -->|Student| SD["Student Dashboard (FR-15)"]

    AD --> Users["Users (FR-02)"]
    AD --> CoursesA["Courses & Enrollments (FR-04)"]
    AD --> Logs["Activity Log (FR-20)"]

    TD --> CoursesT["My Courses (FR-03)"]
    TD --> QB["Question Bank (FR-05..07)"]
    TD --> QuizB["Quiz Builder (FR-08..09)"]
    TD --> Mark["Rubric Marking (FR-13)"]
    TD --> Rep["Reports & CSV (FR-16..17)"]

    SD --> CoursesS["Enrolled Courses"]
    SD --> QuizzS["Available Quizzes (FR-10)"]
    QuizzS --> Take["Take Quiz + Timer (FR-11..12)"]
    Take -->|Submit / Timeout| SD
```

---

## 3. Screen Mockups

1. **Login Screen** (`FR-01`, `NFR-05`): [01-login.svg](01-login.svg)
2. **Role Dashboards & Student Adaptive Progress** (`FR-14`, `FR-15`): [02-dashboards.svg](02-dashboards.svg)
3. **Users, Courses & Enrollments + Confirmation Modal** (`FR-02`, `FR-03`, `FR-04`, `BR-10`, `FR-18`): [03-users-courses-enrollments.svg](03-users-courses-enrollments.svg)
4. **Question Bank & Dynamic Type/Rubric Editor** (`FR-05`, `FR-06`, `FR-07`, `BR-01..03`, `BR-09`): [04-question-bank.svg](04-question-bank.svg)
5. **Quiz Builder & Publishing** (`FR-08`, `FR-09`, `BR-04`, `BR-05`, `FR-18`): [05-quiz-builder.svg](05-quiz-builder.svg)
6. **Student Take Quiz & Countdown Timer** (`FR-10`, `FR-11`, `FR-12`, `BR-06`, `BR-07`): [06-take-quiz.svg](06-take-quiz.svg)
7. **Short Answer Rubric Marking** (`FR-13`, `FR-14`, `BR-08`): [07-rubric-marking.svg](07-rubric-marking.svg)
8. **Teacher Class Analytics & CSV Export** (`FR-16`, `FR-17`, `FR-20`): [08-reports-analytics.svg](08-reports-analytics.svg)
