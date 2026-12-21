# Adaptive Learning, Assessment & Academic Analytics System

A desktop learning app for one institute, written in Java. Teachers keep a question bank, run timed quizzes and mark written answers with a rubric. The app marks MCQ and True/False answers by itself. Students see their progress and the topics they need to practise.

This is a five-week university OOP team project.

**Status: Week 2, Analysis and Design.** The app only opens a placeholder window for now.

## Team

| | Member | Area | Week 2 task |
|---|---|---|---|
| M1 | Aun Abbas (team lead) | SRS, architecture, integration, app startup, courses, enrollments | [Lead and architecture](docs/tasks/week2/M1-Aun-lead-architecture.md) |
| M2 | Muhammad Abdul Kareem | Domain classes, question types, grading | [Class and sequence diagrams](docs/tasks/week2/M2-Kareem-class-diagram.md) |
| M3 | Ubaid Ur Rehman | Screens: JavaFX, FXML, CSS | [Wireframes and navigation flow](docs/tasks/week2/M3-Ubaid-wireframes.md) |
| M4 | Zain | Database and repository code | [ERD and data design](docs/tasks/week2/M4-Zain-erd.md) |
| M5 | Syed Muhammad Talha Ahmed | Exceptions, validation, login and role checks, tests | [Test plan and NFR review](docs/tasks/week2/M5-Talha-test-plan.md) |

## Tools

Java 21, JavaFX 21, Maven, SQLite (through JDBC), JUnit 5, and draw.io for diagrams.

## Set up and run

You need Git, **JDK 21** and **Maven 3.9 or newer**. Maven downloads JavaFX and the other libraries the first time, so you need internet once.

1. Check your tools. Both commands should show Java 21:

   ```powershell
   java -version
   ```

   ```powershell
   mvn -version
   ```

2. Clone the repo and go into its folder (see [CONTRIBUTING](docs/CONTRIBUTING.md)).
3. Build:

   ```powershell
   mvn clean verify
   ```

4. Run:

   ```powershell
   mvn javafx:run
   ```

A window called "Adaptive Learning System" should open. To run it from an IDE, open the folder as a Maven project and run `Launcher`, not `App`.

There is no database to set up yet.

**If something goes wrong**

- `java` or `mvn` is not found: close the terminal (or the IDE) and open it again after installing.
- "An Application Control policy has blocked this file" (`glass.dll`): Windows Smart App Control blocked a JavaFX file. On Aun's laptop this happened on the first run only, and running the same command again worked. If it keeps happening, tell the team. Do not turn off Windows security for this.
- "Unsupported JavaFX configuration" when you run `Launcher`: this is only a warning. The app still works.

## Project layout

```text
pom.xml                      libraries and build settings
src/main/java/com/adaptivelearning/
  App, Launcher              start the app
  model, model.question      domain classes
  service                    business rules and role checks
  repository                 database code
  ui.controller              screen controllers
  exception, util            our errors and shared helpers
docs/                        project documents
```

## Documents

- [SRS (PDF)](docs/week2/SRS_Adaptive_Learning_System.pdf) and [Word version](docs/week2/SRS_Adaptive_Learning_System.docx), draft v0.1
- [Use-case diagram](docs/week2/Use_Case_Diagram.png)
- [Architecture](docs/week2/architecture.md)
- [Activity diagram: mark with rubric](docs/week2/activity-mark-with-rubric.png)
- [How we work with Git](docs/CONTRIBUTING.md)
- [AI usage log](docs/ai-usage.md)
- [Contribution matrix](docs/contribution-matrix.md)

## Known limits

- The features in the SRS are not built yet.
- One person uses the app at a time on one computer.

## License

[MIT](LICENSE)
