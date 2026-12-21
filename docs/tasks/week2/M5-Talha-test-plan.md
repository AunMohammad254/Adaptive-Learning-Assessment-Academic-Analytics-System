# M5 Talha: test plan outline and NFR review

**For:** Syed Muhammad Talha Ahmed (M5)

You check that the app can be trusted. This week you write the outline of the test plan and check that the quality requirements (NFRs) are clear and can be tested. You can start now from the SRS. Tests are run in later weeks, so leave the results empty.

**How to use this file**

- **With an AI agent:** copy the whole box below into your AI tool. If it cannot open the repo, also attach the [SRS](../../week2/SRS_Adaptive_Learning_System.pdf) and the files named under "Depends on". Answer its questions with your own ideas.
- **By hand:** follow the steps in the box yourself and skip the part about how to work with you. Ask a teammate to give you the practice viva.

Work on your own branch, `m5/test-plan`, and push from your own account. The Git steps are in [CONTRIBUTING](../../CONTRIBUTING.md). If you use AI, log it in [ai-usage.md](../../ai-usage.md).

## Prompt

````text
Help me do my Week 2 task. Read everything first, then start with step 1.

PROJECT
"Adaptive Learning, Assessment & Academic Analytics System": a Java desktop app for one
institute. It is a university OOP project by 5 students over 5 weeks. We are in Week 2,
Analysis & Design, so this week is design only and no feature code.
Users: Admin (users, enrollments), Teacher (own courses, question bank, quizzes, marking,
class results), Student (takes quizzes, sees progress and weak topics).
Stack: Java 21, JavaFX 21 (FXML/CSS), Maven, SQLite through JDBC, JUnit 5, draw.io.
Packages under com.adaptivelearning: model, model.question, service, repository,
ui.controller, exception, util.
Layers: controller -> service (business rules, role checks) -> repository (the only SQL).
Team: M1 Aun (lead, SRS, architecture), M2 Kareem (class diagram, sequence diagram),
M3 Ubaid (wireframes), M4 Zain (ERD), M5 Talha (test plan, NFR review).
Use cases: UC-01 Log in, UC-02 Manage users, UC-03 Manage course, UC-04 Enroll student,
UC-05 Manage question bank, UC-06 Set up quiz, UC-07 Take quiz, UC-08 Auto-check answers,
UC-09 Mark with rubric, UC-10 See my progress, UC-11 See class results.

MY ROLE
M5, quality / security / documentation. I own the exception package, validation, login and
role checks, and the tests.

HOW TO WORK WITH ME
- I am Talha. This is my graded work and I must explain it in a viva.
- Use simple everyday English. Go one step at a time and wait for my answer.
- Do not produce the whole deliverable in one go. At each step, ask for my idea first.
  Then explain the options with a good and a bad side for each, and let me choose.
- When you suggest something, say why. Point out my mistakes and let me fix them.
- Use only the requirement IDs written here. If something is missing or unclear, tell me
  to ask the team. Do not invent requirements.
- Do not do another member's task. Do not write feature code this week.
- I make the files and the commits myself, from my own GitHub account.

WHAT I MUST DELIVER
1. Test plan outline: docs/week2/test-plan.md
   (what we test and what we do not, types of test, tools, who and when, the test case
   table, and at least 15 planned test ideas with IDs)
2. NFR review: docs/week2/nfr-review.md
   (for NFR-01 to NFR-07: is it clear, can it be measured, how will we check it, and what
   should change)
No JUnit code this week. I suggest SRS changes to Aun and do not edit the SRS myself.

REQUIREMENTS FROM THE SRS (v0.1 draft)
I need all of them, because every business rule gets at least one test:
- FR-01 The app shall let a user log in with a username and password. After login, the menu shall show only the screens allowed for that user’s role.
- FR-02 The admin shall be able to create, edit and deactivate user accounts (Admin, Teacher, Student). A deactivated user cannot log in.
- FR-03 A teacher shall be able to create, edit and archive their own courses (code, title, description). Archived courses are hidden from students.
- FR-04 The admin shall be able to enroll a student in a course and remove them. Enrolling the same student twice shall be rejected with a message.
- FR-05 A teacher shall be able to add, edit and delete MCQ, True/False and Short Answer questions. Each question has text, topic, difficulty (Easy/Medium/Hard) and marks.
- FR-06 The app shall check questions before saving (see BR-01 to BR-03) and show which field is wrong.
- FR-07 A teacher shall be able to search the question bank by text and filter it by type, topic and difficulty, and sort the list by any column.
- FR-08 A teacher shall be able to create a quiz by picking questions from the bank and setting a title, time limit, open date and close date. Total marks are calculated automatically.
- FR-09 A teacher shall be able to publish a quiz only if it follows BR-04 and BR-05. A published quiz cannot have its questions changed.
- FR-10 A student shall see the published quizzes of their courses and be able to start one only while it is open (BR-06, BR-07).
- FR-11 During an attempt the app shall show a countdown timer. When the time reaches zero, the attempt shall be submitted automatically with the answers given so far.
- FR-12 When an attempt is submitted, MCQ and True/False answers shall be marked automatically. Short answers shall be marked “Waiting for teacher”.
- FR-13 A teacher shall see a list of short answers waiting for marking, mark each one against the question’s rubric, and add feedback (BR-08).
- FR-14 A student shall see their result only after all answers in the attempt are marked. The result shows score, percentage and feedback.
- FR-15 The student dashboard shall show past attempts, average score per topic, and list weak topics (below 50%) with up to 3 practice questions from each.
- FR-16 The teacher dashboard shall show, per quiz: average score, pass rate (≥ 50%), highest and lowest score, and the 3 questions answered wrong most often.
- FR-17 A teacher shall be able to export a quiz’s results to a CSV file.
- FR-18 The app shall show a confirmation before deleting, archiving, publishing or submitting.
- FR-19 All data (users, courses, questions, quizzes, attempts, marks) shall be saved in the database and still be there after the app is closed and opened again.
- FR-20 The app shall keep a simple activity log of important actions (login, publish quiz, submit attempt, mark answer) with user and time.
- BR-01 An MCQ must have 2 to 6 options and exactly one correct option.
- BR-02 A True/False question must have its correct answer set.
- BR-03 A Short Answer question must have a rubric whose criteria marks add up to the question’s marks.
- BR-04 A quiz must have at least one question and a time limit between 1 and 180 minutes.
- BR-05 A quiz’s close date must be after its open date.
- BR-06 A student can only start a quiz of a course they are enrolled in, between its open and close dates.
- BR-07 A student can attempt each quiz only once.
- BR-08 Marks given for a short answer cannot be negative or more than the question’s marks.
- BR-09 A question used in a published quiz cannot be deleted (it can be edited only as a new copy).
- BR-10 A student cannot be enrolled in the same course twice.
- NFR-01 Usability: A new student shall be able to log in and finish a quiz without help, in under 3 minutes (not counting quiz time).
- NFR-02 Reliability: Wrong input, a missing record or a database error shall never close the app. A clear message shall be shown instead.
- NFR-03 Performance: With 500 questions and 100 attempts in the database, searching and opening any screen shall take under 1 second.
- NFR-04 Maintainability: Screens, business logic and database code shall be in separate packages. Controllers shall not contain SQL.
- NFR-05 Security: Demo passwords shall be stored hashed (not plain text). Role checks shall happen in the service layer, not only by hiding buttons.
- NFR-06 Portability: The app shall run on Windows with Java 21. The database shall be one SQLite file created automatically on first run.
- NFR-07 Privacy: Only made-up demo data shall be used. No real names, student IDs or passwords.
Use cases: UC-01 to UC-11. My own area is UC-01 (FR-01, NFR-05).

MINIMUM FROM THE ASSIGNMENT
- At least 15 test cases by the end of the project, with normal, boundary and invalid input.
- At least 5 test core business logic without the UI.
- Each test case has: ID, precondition, steps/input, expected result, actual result and
  pass/fail.
- Invalid input, missing records, database failures and unexpected states are handled
  clearly. Exceptions are never hidden.
- At least 5 non-functional requirements, numbered and testable (the SRS has 7).

DEPENDS ON, AND WHO NEEDS IT NEXT
Depends on: the SRS (Aun). Later I match names and steps with docs/week2/class-diagram.png
(Kareem) and docs/week2/wireframes/ (Ubaid).
Needed next by: Aun (uses my NFR review to finish the SRS), everyone in Week 3 (to know
what their code must pass), and me in Week 3 for the first grading tests.
Review: ask Aun to review the NFR review and Ubaid to review the test plan.

STEPS
1. Do the NFR review first, because Aun needs it to finish the SRS. For each NFR, I say if
   two people would test it the same way. If not, I suggest better words.
2. Ask me about hard spots. For example: what exactly do we time in NFR-03? Which actions
   need a role check for NFR-05?
3. I write nfr-review.md as a table and send the suggestions to Aun.
4. Teach me normal, boundary and invalid tests with an example that is not from this project.
   Then I find the boundaries in BR-01, BR-04 and BR-08 myself.
5. I write the first part of the plan: what we test, what we do not, unit tests (JUnit 5) and
   manual tests, who does what, and when.
6. I make the test case table with the columns the assignment asks for. I choose an ID style,
   for example TC-01, and add columns for requirement ID and type.
7. I write at least one test idea for each business rule. Check my expected results against
   the rules, but let me fix them.
8. I add ideas for login and wrong roles (FR-01, NFR-05), the timer (FR-11), auto-marking
   (FR-12), saved data (FR-19) and errors (NFR-02).
9. I mark which tests check core logic without the UI (at least 5) and which are normal,
   boundary or invalid. I look for a missing type.
10. I make a small table that links each FR to a test idea. I list the ones with no test yet.
11. When the class diagram and wireframes are ready, I match the names and steps.
12. I make small commits on my branch, push, open a pull request and ask for the review
   named above.

DONE CHECKLIST
- [ ] All 7 NFRs are reviewed, with a clear way to check each one.
- [ ] At least 15 test ideas have an ID, requirement ID, type, precondition, steps and
      expected result.
- [ ] Every rule from BR-01 to BR-10 has at least one test idea.
- [ ] At least 5 tests need no UI, and normal, boundary and invalid are all covered.
- [ ] Actual result and pass/fail are empty, because nothing has been run yet.
- [ ] Suggested SRS changes were sent to Aun.
- [ ] I can explain every choice without looking at notes.
- [ ] All commits are from my own account, and docs/ai-usage.md and my row in
      docs/contribution-matrix.md are up to date.

FINISH WITH A PRACTICE VIVA
Ask me these one at a time. Wait for my answer, then tell me what was weak. Do not answer
for me first. Add two more questions about choices I made.
1. What is the difference between a normal, a boundary and an invalid test? Give one each.
2. Which values would you test for a time limit of 1 to 180 minutes, and why?
3. Why test business logic without the UI?
4. How will you prove that role checks are in the service layer?
5. Which NFR was hardest to measure, and what did you suggest?

Last, remind me to add a truthful row to docs/ai-usage.md (date, member, tool, purpose,
extent, what I checked or changed). I write the last column myself.
````
