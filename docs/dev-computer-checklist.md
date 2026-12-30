# Dev computer checklist (mentors)

Setting up a shared team computer for ShopTalk Quest: the Garrett window, the SourceTree quest buttons, and each
student's own GitHub login. Do **1** once per computer, **2** once per student per computer, then walk through **3** with a student.

New student? Start with [Onboarding a dev student](onboarding-dev-student.md): it goes through their GitHub account,
the laptop, ShopTalk and their first quest in order, and comes back here for the details.

## 1. Each computer, once

- [ ] **Android Studio** and **SourceTree** installed ([Student setup](student-setup.md), steps 2 to 4).
- [ ] **Claude Code** installed (for Garrett's hints and chat). Use the installer from claude.com/claude-code, or in a terminal:
  - Mac: `curl -fsSL https://claude.ai/install.sh | bash`
  - Windows (PowerShell): `irm https://claude.ai/install.ps1 | iex`
- [ ] **On PATH**: in a *new* terminal, `where.exe claude` (Windows PowerShell; plain `where` means something else
  there) or `which claude` (Mac) prints where it is, and `claude --version` prints a version.
- [ ] **Signed in with the team Claude account**: in a terminal run `claude`, then `/login`, then `/exit`. Check it
  with `claude -p "say hi"`. Students never see or type this login. Restart Android Studio afterwards.
- [ ] **Linked to ShopTalk**: in the repo's Terminal, `./gradlew questLink`, then type the ShopTalk team code (the
  one phones use to join). This is good for 120 days. The code never goes in a file or a slide.
- [ ] **SourceTree buttons** added: [Quest buttons](sourcetree.md#quest-buttons-quest-check-and-ask-garrett).
- [ ] In Android Studio, after a Gradle sync, the run menu shows **Garrett**. Run it: his window opens and checks
  the quest by himself.

## 2. Each student on a shared computer

Give each student **their own clone** (their own copy of the repo folder), cloned with their own GitHub username.
Then nothing has to be switched: a student opens their own folder, and their commits and pushes are theirs.
Branches and half-finished work don't get mixed up either.

- [ ] The student has a **GitHub account** and is in the **BC4HSTEM** organization with write access to the season repo.
- [ ] On github.com (Settings → Emails) they tick **Keep my email addresses private** and copy their
  `…@users.noreply.github.com` address. The repo is public, so their real email never goes in a commit.
- [ ] **Clone** in SourceTree (**New… → Clone from URL**) with their username in the URL:
  `https://THEIR-USERNAME@github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz`
  into a folder of their own, for example `Documents/ftc/biobuzz-rae`. The username in the URL is what makes
  git keep a separate login for each student on the same computer.
- [ ] **Their name on commits**: in SourceTree, **Repository → Repository Settings → Advanced**, untick
  **Use global user settings**, then set the name to their first name and the email to the noreply address. (Terminal,
  inside their folder: `git config user.name "Rae"` and `git config user.email "…@users.noreply.github.com"`.)
- [ ] **The sign-in apps are approved for BC4HSTEM** (once for the organization): **Sourcetree** and **Git
  Credential Manager** under BC4HSTEM → Settings → Third-party access. Without it, pushes fail with a 403
  "denied to" the student's own username. Steps: [Approve the sign-in apps](onboarding-dev-student.md#approve-the-sign-in-apps-for-bc4hstem-once-for-the-organization).
- [ ] **First push**: git asks them to sign in. On Windows a browser window opens; check that the **student** is
  signed in to github.com there, not someone else. On a Mac, SourceTree asks for a password: use a **personal access
  token** from their GitHub account (Settings → Developer settings), not their password. git remembers it per username.
- [ ] Open their folder in Android Studio and let Gradle sync finish (several minutes the first time).
- [ ] In ShopTalk the student is on the roster with their **GitHub username** (Team roster → Add GitHub username), and
  has signed in once with the team's **starting PIN** and chosen **their own PIN** (the roster says "Has their own PIN").

### A student without a GitHub account

For a student under 13 (GitHub's minimum age), or one who doesn't have an account yet, commits can still carry
their name. Use a **plus address** on the team's Gmail: `ftc14169alpha+rae@gmail.com` (their first name after
the `+`). Gmail delivers it to the team inbox. Don't write it as `rae-ftc14169alpha@gmail.com`: that's a different
address someone else could sign up for.

- [ ] **Clone** into their own folder as above, but with the URL of the account that pushes for them: a mentor's,
  or the team account the mentors look after.
- [ ] **Their name on commits**: their first name, and the plus address as the email. Commits show "Rae" in
  SourceTree, the history and the notebook, but on GitHub her name isn't a link to a profile.
- [ ] The repo is public, so the plus address appears in every commit. It shows the team Gmail address and their
  first name, nothing else.
- [ ] Later, when they have their own GitHub account (13 or older): they add the plus address under Settings →
  Emails, a mentor clicks the link that arrives in the team inbox, and their old commits link to their profile.
  Then switch their clone to their own username and noreply email (the steps above).

A student 13 or older can also **sign up for GitHub with the plus address**. They get their own login, and every
email from GitHub reaches the mentors.

## 3. Test the whole quest loop (with a student)

Note anything that looks wrong or confusing; that's what this run is for.

1. [ ] **Mentor posts a quest** in ShopTalk (Quests → New) for the student's robot: a problem, **Done when**, and
   one task with its file list.
2. [ ] **Student signs in** with their PIN on the computer's ShopTalk page, opens the quest and **claims** the task.
3. [ ] **Student makes the task branch** using the quest page's SourceTree steps. They untick **Local branch should
   track remote branch**.
4. [ ] **Garrett** from the run menu: his window opens and names the student and the task, `[ok] On your task branch`, and `Next: start coding`.
5. [ ] Change the task's file without committing, then **Check my quest**: `Next: commit your 1 changed file`.
6. [ ] Remove a `;` on purpose and click **Check my quest**: the compiler's first error comes first, then `Next: fix the first
   compiler error`.
7. [ ] Click **I'm stuck: give me a hint**, then type "what does this error mean?", then "just write it for me".
   He explains, won't write the fixed code, asks what they tried before a bigger hint, and every answer ends with one
   `Next:` line. Ask him to edit a file: he can't.
7b. [ ] The SourceTree buttons: **Quest Check** gives the same story, and **Ask Garrett** with an empty box three
   times climbs from a nudge to a pointer to a pattern.
8. [ ] Fix it, commit with a PARTY message (`R(turret): …`) and push: `Next: push`, then `Next: test it against
   Done when`.
9. [ ] A mentor merges something into the robot's main: Garrett's check says to merge it in.
10. [ ] Two students claim tasks that list the same file: Garrett's check shows the overlap and says to talk first.
11. [ ] **Swap**: the second student opens **their own** folder on the same computer. Their commit shows their name
    on GitHub.
12. [ ] **Wi-Fi off**: Garrett's check still checks the branch and builds, and says ShopTalk didn't answer.
13. [ ] Also try a student's **side quest** (a quest a mentor hasn't approved yet) and a task branch on the other robot.
