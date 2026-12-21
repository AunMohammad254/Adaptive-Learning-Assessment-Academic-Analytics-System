# How we work with Git

Simple rule: **you push your own work, from your own account.** Never commit another person's work as your own, and never let someone commit yours. In the viva you must explain what you pushed.

## 1. One-time setup

1. Send your GitHub username to Aun, and accept the invite to the repo.
2. Install Git, JDK 21 and Maven (see the [README](../README.md)).
3. Clone the repo:

   ```powershell
   git clone https://github.com/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System.git
   ```

4. Go into the folder:

   ```powershell
   cd Adaptive-Learning-Assessment-Academic-Analytics-System
   ```

5. Set **your own** name and email. Use the email linked to your GitHub account. This repo is public, so you may prefer the private "noreply" email from GitHub, under Settings > Emails.

   ```powershell
   git config user.name "Your Name"
   ```

   ```powershell
   git config user.email "your-email@example.com"
   ```

## 2. Every task

1. Get the latest version:

   ```powershell
   git switch main
   ```

   ```powershell
   git pull
   ```

2. Make a branch. Name it `m<number>/<task>`, for example `m2/class-diagram`:

   ```powershell
   git switch -c m2/class-diagram
   ```

3. Do a small piece of work, then check what changed:

   ```powershell
   git status
   ```

4. Add only your files, then commit with a message that says what you did:

   ```powershell
   git add docs/week2/class-diagram.drawio docs/week2/class-diagram.png
   ```

   ```powershell
   git commit -m "Add question classes to class diagram"
   ```

5. Repeat steps 3 and 4. Several small commits are better than one big one.
6. Push your branch:

   ```powershell
   git push -u origin m2/class-diagram
   ```

7. On GitHub, open a pull request into `main`. Say what you did, which requirement IDs it covers, and what you want checked.

## 3. Review before merge

- At least one other member reviews each pull request. Aun's work is reviewed too.
- The reviewer opens the files, checks them against the done checklist in the task file, and leaves comments.
- The author makes the fixes. The reviewer does not fix the work for them.
- Merge only after approval. Use **Create a merge commit**, so your small commits stay in the history.
- Do not push straight to `main`.

## 4. If two people worked together

Say so. Add this as the last line of the commit message, after an empty line:

```text
Co-authored-by: Their Name <their-email@example.com>
```

## 5. If you used AI

This is fine if our instructor allows it, but you must understand and check the result. Add a row to [ai-usage.md](ai-usage.md) in the same pull request.

## 6. Never commit

- Roll numbers, real student data, passwords or keys. **This repo is public.**
- The Week 1 proposal, because it has our roll numbers.
- The `target` folder or local database files.

## Before you open a pull request

- [ ] All commits show my own name and email (check with `git log`).
- [ ] I can explain everything in it.
- [ ] If I changed code, `mvn clean verify` passes.
- [ ] I updated [ai-usage.md](ai-usage.md) and my row in [contribution-matrix.md](contribution-matrix.md).
