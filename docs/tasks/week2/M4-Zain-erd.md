# M4 Zain: ERD and data design

**For:** Zain (M4)

You design how the app saves its data in SQLite. You can start now from the data list in the SRS. Finish after Kareem shares the first class diagram, so tables and classes match. You do not write SQL or Java this week.

**How to use this file**

- **With an AI agent:** copy the whole box below into your AI tool. If it cannot open the repo, also attach the [SRS](../../week2/SRS_Adaptive_Learning_System.pdf) and the files named under "Depends on". Answer its questions with your own ideas.
- **By hand:** follow the steps in the box yourself and skip the part about how to work with you. Ask a teammate to give you the practice viva.

Work on your own branch, `m4/erd`, and push from your own account. The Git steps are in [CONTRIBUTING](../../CONTRIBUTING.md). If you use AI, log it in [ai-usage.md](../../ai-usage.md).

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
M4, data / integration developer. I own the repository package and the database schema.

HOW TO WORK WITH ME
- I am Zain. This is my graded work and I must explain it in a viva.
- Use simple everyday English. Go one step at a time and wait for my answer.
- Do not produce the whole deliverable in one go. At each step, ask for my idea first.
  Then explain the options with a good and a bad side for each, and let me choose.
- When you suggest something, say why. Point out my mistakes and let me fix them.
- Use only the requirement IDs written here. If something is missing or unclear, tell me
  to ask the team. Do not invent requirements.
- Do not do another member's task. Do not write feature code this week.
- I make the files and the commits myself, from my own GitHub account.

WHAT I MUST DELIVER
1. ERD: docs/week2/erd.drawio and docs/week2/erd.png
2. Data design: docs/week2/data-design.md
   (each table with columns, type, keys and rules; design choices; which class maps to
   which table; a short plan for made-up demo data)
The schema.sql file and repository code come in Week 3, not now.

REQUIREMENTS FROM THE SRS (v0.1 draft)
- FR-02 The admin shall be able to create, edit and deactivate user accounts (Admin, Teacher, Student). A deactivated user cannot log in.
- FR-03 A teacher shall be able to create, edit and archive their own courses (code, title, description). Archived courses are hidden from students.
- FR-04 The admin shall be able to enroll a student in a course and remove them. Enrolling the same student twice shall be rejected with a message.
- FR-05 A teacher shall be able to add, edit and delete MCQ, True/False and Short Answer questions. Each question has text, topic, difficulty (Easy/Medium/Hard) and marks.
- FR-07 A teacher shall be able to search the question bank by text and filter it by type, topic and difficulty, and sort the list by any column.
- FR-08 A teacher shall be able to create a quiz by picking questions from the bank and setting a title, time limit, open date and close date. Total marks are calculated automatically.
- FR-09 A teacher shall be able to publish a quiz only if it follows BR-04 and BR-05. A published quiz cannot have its questions changed.
- FR-12 When an attempt is submitted, MCQ and True/False answers shall be marked automatically. Short answers shall be marked “Waiting for teacher”.
- FR-13 A teacher shall see a list of short answers waiting for marking, mark each one against the question’s rubric, and add feedback (BR-08).
- FR-14 A student shall see their result only after all answers in the attempt are marked. The result shows score, percentage and feedback.
- FR-15 The student dashboard shall show past attempts, average score per topic, and list weak topics (below 50%) with up to 3 practice questions from each.
- FR-16 The teacher dashboard shall show, per quiz: average score, pass rate (≥ 50%), highest and lowest score, and the 3 questions answered wrong most often.
- FR-17 A teacher shall be able to export a quiz’s results to a CSV file.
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
- NFR-03 Performance: With 500 questions and 100 attempts in the database, searching and opening any screen shall take under 1 second.
- NFR-05 Security: Demo passwords shall be stored hashed (not plain text). Role checks shall happen in the service layer, not only by hiding buttons.
- NFR-06 Portability: The app shall run on Windows with Java 21. The database shall be one SQLite file created automatically on first run.
- NFR-07 Privacy: Only made-up demo data shall be used. No real names, student IDs or passwords.
SRS section 6 (what we store):
- User: id, username, password hash, full name, role, active (yes/no)
- Course: id, code, title, description, teacher, archived (yes/no)
- Enrollment: student, course, date enrolled
- Question: id, course, type, text, topic, difficulty, marks; MCQ options / correct answer /
  rubric depending on type
- Quiz: id, course, title, time limit, open date, close date, status (Draft / Published /
  Closed), list of questions
- Attempt: id, quiz, student, start time, submit time, status, total score
- Answer: attempt, question, student's answer, marks given, feedback
- Activity log: user, action, time
Use cases: all of UC-01 to UC-11 read or save data.

MINIMUM FROM THE ASSIGNMENT
- Important data must be saved and loaded again through JDBC with a relational database.
  Keeping data only in memory is not accepted.
- Evidence expected from my role: data model, persistence layer and sample data. This week
  is the data model.
- The final package needs a schema/SQL script and safe demo data (later weeks).
- No real personal data, and no real passwords.

DEPENDS ON, AND WHO NEEDS IT NEXT
Depends on: SRS section 6 (Aun) and docs/week2/class-diagram.png (Kareem). I can draft
before the class diagram is ready, then match the names.
Needed next by: Kareem (checks that objects can be saved), Aun (architecture), Talha (data
for tests), and me in Week 3 for schema.sql and the repository code.
Review: ask Kareem to review.

STEPS
1. Read SRS sections 5 and 6. I list the tables I think we need. Ask me about things hidden
   inside other items, like MCQ options, rubric criteria and the questions in a quiz.
2. For each pair of tables, I say one-to-one, one-to-many or many-to-many. Teach me how a
   many-to-many link is stored, then let me use it.
3. Question types: explain the ways to store a class hierarchy (one table for all types, or
   a table per type) with good and bad sides. I choose and write down why.
4. I choose the primary key, foreign keys and columns for each table, and which columns can
   be empty.
5. Go through BR-01 to BR-10. For each, I decide: can the database help (for example UNIQUE
   or CHECK), or is it only for the service layer?
6. Discuss with me, and let me decide with the team: do we save marks for each rubric
   criterion or only the total? Is "Closed" saved, or worked out from the close date? How
   do we keep old results correct when a question is edited as a new copy (BR-09)? What
   happens to old attempts when a student is removed from a course (FR-04)?
7. I choose how to store dates, yes/no values and statuses. Explain what types SQLite has.
8. I draw the ERD in draw.io with keys and multiplicities, and export a PNG.
9. Test the design: I explain which tables give the weak topics (FR-15) and the 3 questions
   answered wrong most often (FR-16). If I cannot, I fix the design.
10. I compare names with Kareem's class diagram, and we settle any differences together.
11. I write data-design.md in my own words, with a small plan for demo data (NFR-07).
12. I make small commits on my branch, push, open a pull request and ask for the review
   named above.

DONE CHECKLIST
- [ ] Every item in SRS section 6 has a place in the ERD.
- [ ] Every table has a primary key, and every link has a foreign key and multiplicity.
- [ ] Each business rule is marked "database helps" or "service only".
- [ ] My choice for storing question types is explained, with one alternative.
- [ ] Passwords are stored only as hashes, and the demo data plan uses made-up people.
- [ ] Names match the class diagram, or the difference is explained.
- [ ] I can explain every choice without looking at notes.
- [ ] All commits are from my own account, and docs/ai-usage.md and my row in
      docs/contribution-matrix.md are up to date.

FINISH WITH A PRACTICE VIVA
Ask me these one at a time. Wait for my answer, then tell me what was weak. Do not answer
for me first. Add two more questions about choices I made.
1. How do you store three question types, and what else could you have done?
2. How does your design stop a student from being enrolled twice or attempting a quiz twice?
3. What is a foreign key? Show one and say what it protects.
4. Follow one student's answer from the Take Quiz screen to the table.
5. Why SQLite and not MySQL, and what is the limit of that choice?

Last, remind me to add a truthful row to docs/ai-usage.md (date, member, tool, purpose,
extent, what I checked or changed). I write the last column myself.
````
