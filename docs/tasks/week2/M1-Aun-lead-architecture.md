# M1 Aun: lead, SRS and architecture

**For:** Aun Abbas (M1, team lead)

Most of your Week 2 files already exist as **drafts that AI (Claude) wrote**. Your job now is to check them, change what you do not agree with, and be able to explain all of it.

**Already drafted**

- [SRS v0.1](../../week2/SRS_Adaptive_Learning_System.docx) and [use-case diagram](../../week2/Use_Case_Diagram.png)
- [Architecture](../../week2/architecture.md) and its [diagram](../../week2/architecture.drawio)
- [Activity diagram: mark with rubric](../../week2/activity-mark-with-rubric.drawio)
- Project skeleton, [README](../../../README.md), [CONTRIBUTING](../../CONTRIBUTING.md), [AI log](../../ai-usage.md), [contribution matrix](../../contribution-matrix.md) and the task files

**Still to do by you**

- [ ] Ask the instructor if AI help is allowed, and write the answer in the AI log.
- [ ] Review the SRS, architecture and activity diagram (use the prompt below).
- [ ] Build and run the skeleton on your own laptop.
- [ ] Settle the open SRS questions with the team (step 2 in the prompt).
- [ ] Choose owners for the services marked "Team to decide" in the architecture file.
- [ ] Add the date to the SRS. Page 1 says "Reviewed by the whole team", so collect that review and the sign-offs before you hand it in.
- [ ] Fill in the last column of your rows in the AI log.
- [ ] Commit your work, add the four members as collaborators on GitHub, and give out the tasks.
- [ ] Review pull requests and hold the team review meeting.

**Order to give out the tasks**

1. **Kareem (M2)** first. Others need the class names.
2. **Talha (M5)** the same day. The NFR review helps you finish the SRS.
3. **Ubaid (M3)** the same day. Wireframes can start from the SRS.
4. **Zain (M4)** can start the table list the same day, but finishes after Kareem's first draft.

**How to use this file**

- **With an AI agent:** copy the whole box below into your AI tool. If it cannot open the repo, also attach the [SRS](../../week2/SRS_Adaptive_Learning_System.pdf) and the files named under "Depends on". Answer its questions with your own ideas.
- **By hand:** follow the steps in the box yourself and skip the part about how to work with you. Ask a teammate to give you the practice viva.

Work on your own branch, `m1/architecture`, and push from your own account. The Git steps are in [CONTRIBUTING](../../CONTRIBUTING.md). If you use AI, log it in [ai-usage.md](../../ai-usage.md).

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
M1, team lead / system analyst. I own the SRS, architecture, integration, app startup,
CourseService and EnrollmentService.

HOW TO WORK WITH ME
- I am Aun. This is my graded work and I must explain it in a viva.
- Use simple everyday English. Go one step at a time and wait for my answer.
- Do not produce the whole deliverable in one go. At each step, ask for my idea first.
  Then explain the options with a good and a bad side for each, and let me choose.
- When you suggest something, say why. Point out my mistakes and let me fix them.
- Use only the requirement IDs written here. If something is missing or unclear, tell me
  to ask the team. Do not invent requirements.
- Do not do another member's task. Do not write feature code this week.
- I make the files and the commits myself, from my own GitHub account.

WHAT I MUST DELIVER
AI already drafted these. I must review, correct and understand them:
1. docs/week2/SRS_Adaptive_Learning_System.docx and .pdf, docs/week2/Use_Case_Diagram.png
2. docs/week2/architecture.md, architecture.drawio and architecture.png
3. docs/week2/activity-mark-with-rubric.drawio and .png (UC-09)
4. Skeleton: pom.xml, .gitignore, src/main/java/com/adaptivelearning/
I still have to write: docs/week2/meeting-log.md

REQUIREMENTS FROM THE SRS (v0.1 draft)
For the activity diagram (UC-09):
- FR-13 A teacher shall see a list of short answers waiting for marking, mark each one against the question’s rubric, and add feedback (BR-08).
- FR-14 A student shall see their result only after all answers in the attempt are marked. The result shows score, percentage and feedback.
- FR-19 All data (users, courses, questions, quizzes, attempts, marks) shall be saved in the database and still be there after the app is closed and opened again.
- FR-20 The app shall keep a simple activity log of important actions (login, publish quiz, submit attempt, mark answer) with user and time.
- BR-08 Marks given for a short answer cannot be negative or more than the question’s marks.
For the architecture and my services (UC-03, UC-04):
- FR-03 A teacher shall be able to create, edit and archive their own courses (code, title, description). Archived courses are hidden from students.
- FR-04 The admin shall be able to enroll a student in a course and remove them. Enrolling the same student twice shall be rejected with a message.
- FR-18 The app shall show a confirmation before deleting, archiving, publishing or submitting.
- BR-10 A student cannot be enrolled in the same course twice.
- NFR-02 Reliability: Wrong input, a missing record or a database error shall never close the app. A clear message shall be shown instead.
- NFR-04 Maintainability: Screens, business logic and database code shall be in separate packages. Controllers shall not contain SQL.
- NFR-05 Security: Demo passwords shall be stored hashed (not plain text). Role checks shall happen in the service layer, not only by hiding buttons.
- NFR-06 Portability: The app shall run on Windows with Java 21. The database shall be one SQLite file created automatically on first run.
For the SRS review I need the full SRS: FR-01 to FR-20, NFR-01 to NFR-07, BR-01 to BR-10.

MINIMUM FROM THE ASSIGNMENT
- SRS: at least 10 functional and 5 non-functional requirements, numbered and testable.
- Use-case model: at least 2 actor roles and 8 use cases.
- Architecture: explain the UI, service and data layers and how they work together.
- At least 2 sequence/activity diagrams in the team. This is one. Kareem has the other.
- Evidence expected from my role also includes a meeting/task log.

DEPENDS ON, AND WHO NEEDS IT NEXT
Depends on: Talha's NFR review (docs/week2/nfr-review.md) to finish the SRS.
Needed next by: everyone. The SRS and package names are the base for all other tasks.
Review: ask Zain to review the architecture and Kareem to review the activity diagram.

STEPS
1. I read the SRS and explain each section in my own words. Question me on weak parts.
2. Help me prepare these open questions for the team. I do not decide alone:
   a. Is one attempt per quiz right (BR-07)? Is 50% right for pass and for weak topic?
   b. Only Admin enrolls students. Do we agree?
   c. Section 2.2 says Admin can view all courses, but no FR covers it. Add one or drop it?
   d. Section 6 has a "Closed" quiz status. Who or what closes a quiz?
   e. Do we save marks for each rubric criterion, or only the total?
   f. What happens to old attempts when a student is removed from a course (FR-04)?
3. I read architecture.md and follow the enrollment example. Ask me what each layer must not
   do, and why.
4. I walk through the activity diagram with an example: a 5-mark question, first given 6,
   then 4. I check each step against FR-13, FR-14 and BR-08, and fix what I disagree with.
5. Ask me if BR-08 is enough: should one criterion also have its own limit?
6. I build and run the skeleton with "mvn clean verify" and "mvn javafx:run". I explain what
   pom.xml, App, Launcher and package-info.java are for.
7. I hold the review meeting: class diagram, ERD and wireframes side by side. Every screen
   field needs a class, and every saved class needs a table. I write short notes in
   docs/week2/meeting-log.md: date, who came, decisions, tasks.
8. I update the SRS with what the team agreed, add a row to its version table, export the PDF
   again and collect the sign-offs.
9. I make small commits on my branch, push, open a pull request and ask for the review
   named above.

DONE CHECKLIST
- [ ] I reviewed every drafted file and changed what I did not agree with.
- [ ] The open SRS questions have answers, and the SRS has a date and sign-offs.
- [ ] Every service in architecture.md has an owner.
- [ ] The skeleton builds and opens a window on my laptop.
- [ ] Names match in the class diagram, ERD, wireframes and architecture.
- [ ] The last column of my rows in docs/ai-usage.md is filled in by me.
- [ ] I can explain every choice without looking at notes.
- [ ] All commits are from my own account, and docs/ai-usage.md and my row in
      docs/contribution-matrix.md are up to date.

FINISH WITH A PRACTICE VIVA
Ask me these one at a time. Wait for my answer, then tell me what was weak. Do not answer
for me first. Add two more questions about choices I made.
1. Follow one click from the screen to the database and back.
2. Why are role checks in the service layer and not only in the menu?
3. In the activity diagram, what happens if the teacher gives 6 out of 5?
4. When can a student see the result, and why not earlier?
5. Name one design choice, one alternative and one limit of our architecture.
6. Which parts did AI draft, and what did you change?

Last, remind me to add a truthful row to docs/ai-usage.md (date, member, tool, purpose,
extent, what I checked or changed). I write the last column myself.
````
