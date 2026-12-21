# M2 Kareem: class diagram and sequence diagram

**For:** Muhammad Abdul Kareem (M2)

You design the core classes of the app. Zain, Ubaid and Talha will use your class names, so share an early draft as soon as you have the main classes. Then you draw one sequence diagram: a student takes a quiz and the app checks it.

**How to use this file**

- **With an AI agent:** copy the whole box below into your AI tool. If it cannot open the repo, also attach the [SRS](../../week2/SRS_Adaptive_Learning_System.pdf) and the files named under "Depends on". Answer its questions with your own ideas.
- **By hand:** follow the steps in the box yourself and skip the part about how to work with you. Ask a teammate to give you the practice viva.

Work on your own branch, `m2/class-diagram`, and push from your own account. The Git steps are in [CONTRIBUTING](../../CONTRIBUTING.md). If you use AI, log it in [ai-usage.md](../../ai-usage.md).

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
M2, OOP / domain model developer. I own the packages model and model.question, and grading.

HOW TO WORK WITH ME
- I am Kareem. This is my graded work and I must explain it in a viva.
- Use simple everyday English. Go one step at a time and wait for my answer.
- Do not produce the whole deliverable in one go. At each step, ask for my idea first.
  Then explain the options with a good and a bad side for each, and let me choose.
- When you suggest something, say why. Point out my mistakes and let me fix them.
- Use only the requirement IDs written here. If something is missing or unclear, tell me
  to ask the team. Do not invent requirements.
- Do not do another member's task. Do not write feature code this week.
- I make the files and the commits myself, from my own GitHub account.

WHAT I MUST DELIVER
1. Class diagram: docs/week2/class-diagram.drawio and docs/week2/class-diagram.png
2. Short design notes: docs/week2/class-diagram-notes.md
   (about one page: why each abstract class and interface exists, who owns what, names
   agreed with the team)
3. Sequence diagram "Take quiz and auto-check" (UC-07, UC-08):
   docs/week2/sequence-take-quiz.drawio and docs/week2/sequence-take-quiz.png

REQUIREMENTS FROM THE SRS (v0.1 draft)
For the class diagram (UC-01 to UC-11):
- FR-02 The admin shall be able to create, edit and deactivate user accounts (Admin, Teacher, Student). A deactivated user cannot log in.
- FR-03 A teacher shall be able to create, edit and archive their own courses (code, title, description). Archived courses are hidden from students.
- FR-04 The admin shall be able to enroll a student in a course and remove them. Enrolling the same student twice shall be rejected with a message.
- FR-05 A teacher shall be able to add, edit and delete MCQ, True/False and Short Answer questions. Each question has text, topic, difficulty (Easy/Medium/Hard) and marks.
- FR-08 A teacher shall be able to create a quiz by picking questions from the bank and setting a title, time limit, open date and close date. Total marks are calculated automatically.
- FR-09 A teacher shall be able to publish a quiz only if it follows BR-04 and BR-05. A published quiz cannot have its questions changed.
- FR-13 A teacher shall see a list of short answers waiting for marking, mark each one against the question’s rubric, and add feedback (BR-08).
- FR-14 A student shall see their result only after all answers in the attempt are marked. The result shows score, percentage and feedback.
- FR-15 The student dashboard shall show past attempts, average score per topic, and list weak topics (below 50%) with up to 3 practice questions from each.
- FR-16 The teacher dashboard shall show, per quiz: average score, pass rate (≥ 50%), highest and lowest score, and the 3 questions answered wrong most often.
- FR-17 A teacher shall be able to export a quiz’s results to a CSV file.
- BR-01 An MCQ must have 2 to 6 options and exactly one correct option.
- BR-02 A True/False question must have its correct answer set.
- BR-03 A Short Answer question must have a rubric whose criteria marks add up to the question’s marks.
- BR-04 A quiz must have at least one question and a time limit between 1 and 180 minutes.
- BR-05 A quiz’s close date must be after its open date.
- BR-08 Marks given for a short answer cannot be negative or more than the question’s marks.
- BR-09 A question used in a published quiz cannot be deleted (it can be edited only as a new copy).
- BR-10 A student cannot be enrolled in the same course twice.
For the sequence diagram (UC-07, UC-08):
- FR-10 A student shall see the published quizzes of their courses and be able to start one only while it is open (BR-06, BR-07).
- FR-11 During an attempt the app shall show a countdown timer. When the time reaches zero, the attempt shall be submitted automatically with the answers given so far.
- FR-12 When an attempt is submitted, MCQ and True/False answers shall be marked automatically. Short answers shall be marked “Waiting for teacher”.
- FR-18 The app shall show a confirmation before deleting, archiving, publishing or submitting.
- BR-06 A student can only start a quiz of a course they are enrolled in, between its open and close dates.
- BR-07 A student can attempt each quiz only once.

MINIMUM FROM THE ASSIGNMENT
- At least 8 meaningful domain or application classes with clear jobs.
- At least one useful superclass/subclass hierarchy, one abstract class and two interfaces.
- Runtime polymorphism: different types respond differently to the same operation.
- Aggregation and composition where they fit. I must explain who owns which object.
- Private or protected fields, suitable collections and at least one generic type.
- The diagram shows classes, attributes, key methods, inheritance, interfaces,
  associations, multiplicities, aggregation and composition.
- The brief expects for this project: Question as an abstract class with MCQ, TrueFalse and
  ShortAnswer variants, Gradable and Exportable interfaces, polymorphic grading, and
  composition for quiz questions/attempts.
- The team needs at least 2 sequence/activity diagrams. This is one. Aun has the other.

DEPENDS ON, AND WHO NEEDS IT NEXT
Depends on: the SRS (Aun) and docs/week2/architecture.md (Aun).
Needed next by: Zain (ERD, needs my class and attribute names), Ubaid (field names on
screens), Talha (names in test ideas), and me in Week 3 for the code.
Review: ask Zain to review the class diagram and Aun to review the sequence diagram.

STEPS
1. Read SRS sections 3, 5 and 6. I list the nouns that could be classes. Help me remove
   the ones that are only attributes or screens.
2. Compare my list with the names in our proposal: Question, MCQQuestion,
   TrueFalseQuestion, ShortAnswerQuestion, User, Admin, Teacher, Student, Course,
   Enrollment, QuestionBank, Quiz, Attempt, Answer, Rubric, RubricCriterion, GradeReport,
   ProgressAnalyzer. Interfaces: Gradable, Exportable, Timed. I decide what to keep,
   change or drop, and write down why.
3. For each class, I write its job in one sentence, then its attributes and key methods.
4. I choose the inheritance and the interfaces. Test me: does each "is a" make sense? Which
   classes really implement each interface?
5. I choose each relationship (association, aggregation or composition) and its
   multiplicity. For each one, ask me: if the owner is deleted, does the part go too?
   Check the Quiz and Question link against BR-09 and question reuse. Our proposal says a
   quiz owns its questions list, but the questions also live in a question bank.
6. I draw the diagram in draw.io, export a PNG, and share this draft with Zain, Ubaid and
   Talha right away.
7. Check that each BR above has a class or a service that can enforce it. I fix the gaps.
8. Sequence diagram: I list who takes part (student, controller, service, domain objects,
   repository), following the layers.
9. I write the messages in order: start the quiz with its checks (BR-06, BR-07), answer,
   submit by button or when time runs out (FR-11), grade each question, save, show the
   status. Ask me where polymorphism happens.
10. I add the other paths: quiz closed, already attempted, short answer waiting for the
   teacher. Then I draw it, export a PNG and check that names match the class diagram.
11. I write class-diagram-notes.md in my own words.
12. I make small commits on my branch, push, open a pull request and ask for the review
   named above.

DONE CHECKLIST
- [ ] At least 8 real classes, 1 abstract class and 2 interfaces, each with a reason.
- [ ] Attributes, key methods, multiplicities, aggregation and composition are shown.
- [ ] The sequence diagram covers start, submit, time-out, auto-check and waiting for teacher.
- [ ] The sequence diagram uses the same names as the class diagram and follows the layers.
- [ ] Both diagrams have a .drawio file and a PNG that is easy to read.
- [ ] Zain, Ubaid and Talha have the agreed names.
- [ ] I can explain every choice without looking at notes.
- [ ] All commits are from my own account, and docs/ai-usage.md and my row in
      docs/contribution-matrix.md are up to date.

FINISH WITH A PRACTICE VIVA
Ask me these one at a time. Wait for my answer, then tell me what was weak. Do not answer
for me first. Add two more questions about choices I made.
1. Why is Question abstract? What would go wrong if it were a normal class?
2. Show where runtime polymorphism happens when an attempt is graded.
3. Pick one composition and one aggregation. How are the object lifetimes different?
4. Pick one interface. Why is it an interface and not an abstract class?
5. What must change to add a fourth question type?

Last, remind me to add a truthful row to docs/ai-usage.md (date, member, tool, purpose,
extent, what I checked or changed). I write the last column myself.
````
