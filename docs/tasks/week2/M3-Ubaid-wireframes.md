# M3 Ubaid: wireframes and navigation flow

**For:** Ubaid Ur Rehman (M3)

You design how the app looks and how people move through it. Simple sketches are enough this week. You do not need JavaFX code yet. You can start now from the SRS, then match field names with Kareem's class diagram.

**How to use this file**

- **With an AI agent:** copy the whole box below into your AI tool. If it cannot open the repo, also attach the [SRS](../../week2/SRS_Adaptive_Learning_System.pdf) and the files named under "Depends on". Answer its questions with your own ideas.
- **By hand:** follow the steps in the box yourself and skip the part about how to work with you. Ask a teammate to give you the practice viva.

Work on your own branch, `m3/wireframes`, and push from your own account. The Git steps are in [CONTRIBUTING](../../CONTRIBUTING.md). If you use AI, log it in [ai-usage.md](../../ai-usage.md).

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
M3, GUI / UX developer. I own ui.controller, the FXML files and the CSS.

HOW TO WORK WITH ME
- I am Ubaid. This is my graded work and I must explain it in a viva.
- Use simple everyday English. Go one step at a time and wait for my answer.
- Do not produce the whole deliverable in one go. At each step, ask for my idea first.
  Then explain the options with a good and a bad side for each, and let me choose.
- When you suggest something, say why. Point out my mistakes and let me fix them.
- Use only the requirement IDs written here. If something is missing or unclear, tell me
  to ask the team. Do not invent requirements.
- Do not do another member's task. Do not write feature code this week.
- I make the files and the commits myself, from my own GitHub account.

WHAT I MUST DELIVER
1. Wireframes, one PNG per screen, in docs/week2/wireframes/ (for example login.png,
   question-bank.png). Keep the editable file: docs/week2/wireframes/wireframes.drawio
   (or clear photos of paper sketches)
2. Navigation flow: docs/week2/ui-navigation-flow.drawio and docs/week2/ui-navigation-flow.png
3. Short notes: docs/week2/ui-design.md
   (screen list with roles and requirement IDs, common layout, colours and fonts, messages)

REQUIREMENTS FROM THE SRS (v0.1 draft)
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
- FR-13 A teacher shall see a list of short answers waiting for marking, mark each one against the question’s rubric, and add feedback (BR-08).
- FR-14 A student shall see their result only after all answers in the attempt are marked. The result shows score, percentage and feedback.
- FR-15 The student dashboard shall show past attempts, average score per topic, and list weak topics (below 50%) with up to 3 practice questions from each.
- FR-16 The teacher dashboard shall show, per quiz: average score, pass rate (≥ 50%), highest and lowest score, and the 3 questions answered wrong most often.
- FR-17 A teacher shall be able to export a quiz’s results to a CSV file.
- FR-18 The app shall show a confirmation before deleting, archiving, publishing or submitting.
- NFR-01 Usability: A new student shall be able to log in and finish a quiz without help, in under 3 minutes (not counting quiz time).
- NFR-02 Reliability: Wrong input, a missing record or a database error shall never close the app. A clear message shall be shown instead.
- NFR-04 Maintainability: Screens, business logic and database code shall be in separate packages. Controllers shall not contain SQL.
SRS section 7 (user interface):
- At least 6 screens: Login, Dashboard (per role), Courses, Question Bank, Quiz Builder,
  Take Quiz, Marking, Reports.
- A side menu that changes with the role. Same layout, fonts and colours on every screen.
- Every form shows an error next to the wrong field, and a success message after saving.
- Empty lists show a helpful message (e.g. "No quizzes yet - create one").
- Take Quiz always shows the time left and the question number (e.g. 3 of 10).
Use cases: UC-01 to UC-11. UC-08 happens by itself after submit, so it has no own screen.

MINIMUM FROM THE ASSIGNMENT
- Deliver screen sketches and a navigation flow diagram.
- A login or role-selection screen, and menus based on role.
- A dashboard with useful cards, tables, charts or status signs.
- At least 5 different screens (the SRS asks for at least 6).
- Same layout everywhere, readable text, good spacing, clear labels.
- Search, filter and sort on at least one big list.
- Form errors that are easy to see, and a confirmation before destructive actions.
- Useful empty, success and error messages.

DEPENDS ON, AND WHO NEEDS IT NEXT
Depends on: the SRS (Aun) and field names from docs/week2/class-diagram.png (Kareem).
I can start before the class diagram is ready and fix the names later.
Needed next by: Talha (test steps follow my screens), Zain (checks that every field on a
screen can be stored), and me in Week 3 for the Login and Dashboard screens.
Review: ask Talha to review.

STEPS
1. Read SRS sections 2.2, 3 and 7. I make a table: screen, who can open it, what they do
   there, requirement IDs.
2. Find the gaps with me. Where does the Admin manage users (UC-02) and enroll students
   (UC-04)? Where does a student see the list of open quizzes and a result? I decide: new
   screen, tab or dialog.
3. I design the common layout: side menu, title area, content, place for messages. I choose
   colours and fonts. Help me check that the text is easy to read.
4. I write the side menu items for each role.
5. I sketch Login and the three dashboards.
6. I sketch Question Bank with search, filter, sort, and the form for each question type.
   Ask me how the form changes when the type changes.
7. I sketch Courses, Quiz Builder, Take Quiz, Marking and Reports, plus anything from step 2.
   Compare Marking with docs/week2/activity-mark-with-rubric.png (Aun).
8. For each form, I add one example of a field error and a success message, and I show an
   empty list. I mark where a confirmation box appears (FR-18).
9. I draw the navigation flow from Login for each role, including log out and what happens
   when the quiz time runs out.
10. Walk through "new student logs in and finishes a quiz" (NFR-01) with me, counting clicks.
   I remove steps that are not needed.
11. I match field names with Kareem's class diagram and write ui-design.md in my own words.
12. I make small commits on my branch, push, open a pull request and ask for the review
   named above.

DONE CHECKLIST
- [ ] Every screen in SRS section 7 has a wireframe, and every use case except UC-08 has a place.
- [ ] Each screen lists the roles that can open it and its requirement IDs.
- [ ] The flow diagram starts at Login and covers Admin, Teacher and Student.
- [ ] Field errors, success, empty list and confirmation examples are shown.
- [ ] Take Quiz shows the time left and the question number.
- [ ] Field names match the class diagram.
- [ ] I can explain every choice without looking at notes.
- [ ] All commits are from my own account, and docs/ai-usage.md and my row in
      docs/contribution-matrix.md are up to date.

FINISH WITH A PRACTICE VIVA
Ask me these one at a time. Wait for my answer, then tell me what was weak. Do not answer
for me first. Add two more questions about choices I made.
1. Walk me through a student taking a quiz, screen by screen.
2. How does the menu change by role? Why is hiding a button not enough for security?
3. Where did you use search, filter and sort, and why there?
4. What does the user see when a list is empty or a field is wrong?
5. What did you change after thinking about NFR-01, and why?

Last, remind me to add a truthful row to docs/ai-usage.md (date, member, tool, purpose,
extent, what I checked or changed). I write the last column myself.
````
