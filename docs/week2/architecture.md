# Architecture

Owner: M1 Aun Abbas. Status: **draft, waiting for Aun's review and the team's agreement.**

The app is one desktop program with three layers. Each layer talks only to the layer right below it. This follows section 2.1 and NFR-04 of the [SRS](SRS_Adaptive_Learning_System.pdf).

![Three layers: UI, service and data, with shared packages on the side](architecture.png)

Editable file: [architecture.drawio](architecture.drawio)

## What each layer does

| Layer | Package | Its job | It must not |
|---|---|---|---|
| UI | `ui.controller`, plus FXML and CSS files | Show data, read input, show messages, ask "Are you sure?" (FR-18) | Contain SQL or business rules |
| Service | `service` | Check business rules (BR-01 to BR-10) and roles (NFR-05), then run the action | Contain SQL or open windows |
| Data | `repository` | Save and load objects in SQLite through JDBC (FR-19) | Decide business rules or show messages |

Shared packages:

- `model` and `model.question`: the domain objects, such as a course or a question. They do not depend on any layer.
- `exception`: our own errors. Each one has a message a user can understand (NFR-02).
- `util`: small helpers, such as input checks.

All packages sit under `com.adaptivelearning`. FXML, CSS and SQL files go in `src/main/resources`, in the folders `fxml`, `css` and `db`.

## How the layers work together

Example: the admin enrolls a student (UC-04).

1. The admin picks a student and a course and presses **Enroll**.
2. The controller passes both to `EnrollmentService`.
3. The service checks that the user is an admin (NFR-05).
4. The service asks the repository if this student is already in the course (BR-10).
5. If yes, the service throws a `DuplicateEnrollmentException`. The controller catches it and shows "already enrolled". Nothing is saved.
6. If no, the repository saves the enrollment. The controller shows a success message.

For a longer example, see the [activity diagram for marking a short answer](activity-mark-with-rubric.png) (UC-09, [editable file](activity-mark-with-rubric.drawio)).

## Errors

- The repository turns a database error into one of our own exceptions. It never hides the error.
- The service throws an exception when a rule is broken.
- The controller catches it and shows a clear message. The app stays open (NFR-02).

## Who owns which service

Service names are proposals. The team can change them when the class diagram is agreed.

| Service area | Use cases | Owner |
|---|---|---|
| `CourseService` | UC-03 | M1 Aun |
| `EnrollmentService` | UC-04 | M1 Aun |
| Login and role checks | UC-01 | M5 Talha |
| Quiz attempts, auto-check, rubric marking | UC-07, UC-08, UC-09 | M2 Kareem |
| Student progress | UC-10 | M2 Kareem |
| CSV export | part of UC-11 (FR-17) | M4 Zain |
| User accounts | UC-02 | **Team to decide** |
| Question bank | UC-05 | **Team to decide** |
| Quiz setup and publishing | UC-06 | **Team to decide** |
| Class results | UC-11 (FR-16) | **Team to decide** |

## Why we chose this

| Decision | Why | What we could have done instead |
|---|---|---|
| Three layers | Five people can work at the same time, and rules can be tested without opening a screen | All code in the controllers: faster to start, but hard to test and share |
| SQLite | One file and no server to install (NFR-06) | MySQL: handles many users, but every laptop needs a server |
| Role checks in the service layer | Hiding a button is not real protection (NFR-05) | Checks only in the menu |

**Limit:** only one person can use the app at a time on one computer (SRS section 2.5).
