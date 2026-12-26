# Onboarding a dev student (mentors)

From "a student wants to code" to "they pushed their first task branch": their accounts, the laptop, ShopTalk,
their own copy of the code, and Garrett. You don't need to know how to code to do this.

Plan about an hour for a student's first time on a new laptop, mostly downloads. A laptop that's already set up for
another student takes about 15 minutes. Do it on Wi-Fi, with the student beside you.

**What you'll need**
- The team Gmail inbox (`ftc14169alpha@gmail.com`), for GitHub's emails.
- The **ShopTalk team code** (the one phones use to join), and the **mentor PIN**. Type them yourself; never put
  them in a file, a slide or a chat.
- The team's **Claude account** sign-in, if this laptop doesn't have Claude Code signed in yet.
- An owner of the **BC4HSTEM** GitHub organization, to invite the student.

**Students are minors:** first names only, everywhere (ShopTalk, GitHub username, commits). No surnames, school
emails or phone numbers.

| Step | Who | Once per |
|---|---|---|
| [1. The student's GitHub account](#1-the-students-github-account) | Mentor + student | Student |
| [2. Prepare the laptop](#2-prepare-the-laptop) | Mentor | Laptop |
| [3. ShopTalk](#3-shoptalk) | Mentor + student | Student (team code: once per laptop) |
| [4. The student's own copy of the code](#4-the-students-own-copy-of-the-code) | Mentor + student | Student per laptop |
| [5. Check Garrett and the whole loop](#5-check-garrett-and-the-whole-loop) | Student | Student per laptop |

---

## 1. The student's GitHub account

Every dev student gets **their own** GitHub account, so GitHub records who pushed and who opened each pull request.
ShopTalk compares that with who claimed the task. A commit's name and email are just text typed on the laptop, so
they don't prove anything; the account does.

### Already has one?

Ask for their username and skip to [Join the organization](#join-the-bc4hstem-organization). Check that it doesn't
show their surname or a photo of them; if it does, make a team one below instead.

### Make one with the team Gmail

GitHub needs a different email for each account. Gmail's **plus addresses** give each student one without a new
inbox: mail to `ftc14169alpha+rae@gmail.com` arrives in the normal team inbox. No Google Workspace is needed.

GitHub's minimum age is **13**. For a younger student, see
[A student without a GitHub account](dev-computer-checklist.md#a-student-without-a-github-account).

1. In a private browser window, go to github.com/signup.
2. **Email:** `ftc14169alpha+FIRSTNAME@gmail.com`, their first name after the `+`, in lowercase. Write it exactly
   like that: `firstname-ftc14169alpha@gmail.com` would be a different address that someone else could own.
3. **Password:** make a strong one and keep it in the mentors' password manager.
4. **Username:** first name plus something team-ish, for example `rae-bc4h`. No surname, no birth year.
5. GitHub emails a code to the team inbox. Open the inbox and type the code in.
6. **Two-factor sign-in:** GitHub may ask for it now or within a few weeks. Decide with the other mentors where the
   codes live (for example an authenticator app on a mentor's phone). Keep the **recovery codes** in the mentors'
   password manager, never in the repo.
7. **Keep the email private:** Settings → Emails, tick **Keep my email addresses private** and
   **Block command line pushes that expose my email**. Copy the address GitHub shows, like
   `12345678+rae-bc4h@users.noreply.github.com`. You'll need it in step 4.

### Join the BC4HSTEM organization

The season repo is public, so anyone can read it, but only organization members can push.

1. An owner goes to github.com/BC4HSTEM → **People** → **Invite member**, types the username, and gives them write
   access to `bc4hstem-2026-2027-biobuzz`.
2. The invite email arrives in the team inbox. Open it in the private window **signed in as the student**, and accept.

### Approve the sign-in apps for BC4HSTEM (once for the organization)

When a student pushes, GitHub sign-in goes through an app: **Sourcetree for Windows** in SourceTree, or **Git
Credential Manager** from the terminal and Android Studio. BC4HSTEM limits which apps may use its repositories.
Until an owner approves an app, every push through it is refused with a 403 that names the student, even though
they have write access:

```
remote: Permission to BC4HSTEM/bc4hstem-2026-2027-biobuzz.git denied to rae-bc4h.
```

Check it once, before the first student's first push:

1. An owner opens github.com/organizations/BC4HSTEM/settings/oauth_application_policy
   (**BC4HSTEM → Settings → Third-party access → OAuth application policy**).
2. If it says access restrictions are on, look at the list of apps:
   - **Sourcetree** or **Git Credential Manager** shows **Pending**: click **Review → Grant access**.
   - Not listed at all: someone has to ask first. Signed in as the student (or any member) on github.com, go to
     **Settings → Applications → Authorized OAuth Apps**, open **Sourcetree** (or **Git Credential Manager**),
     and under **Organization access** click **Request** next to BC4HSTEM. Then the owner grants it as above.
     An app only appears there after someone has signed in with it once, so do one push first; it fails, and then
     the app can be requested.
3. Push again. No new sign-in is needed.

An approval covers everyone in the organization, so this is only needed again if the team starts using another
Git tool.

---

## 2. Prepare the laptop

Skip anything already done on this laptop. These steps are for Windows; the Mac versions are in the
[Dev computer checklist](dev-computer-checklist.md#1-each-computer-once).

### Install

| Tool | Get it from | Notes |
|---|---|---|
| **Git for Windows** | git-scm.com | Accept the defaults. It includes Git Credential Manager, which keeps each student's GitHub sign-in separate. |
| **Android Studio** | developer.android.com/studio | Accept the defaults. No separate Java needed. |
| **SourceTree** | sourcetreeapp.com | Skip the Bitbucket account. |
| **Claude Code** | see below | For Garrett's hints and chat. |

### Claude Code: installed, on PATH, signed in

Garrett's chat runs Claude Code in the background. If it isn't installed, can't be found or isn't signed in,
Garrett can't chat. (Until the lab update reaches your branch, he only says "Garrett's connection closed".)

1. Open **PowerShell** (Start → type PowerShell) and install it:
   ```powershell
   irm https://claude.ai/install.ps1 | iex
   ```
2. **Close PowerShell and open a new one**, so it sees the new PATH. Then check that Windows can find it:
   ```powershell
   where.exe claude
   claude --version
   ```
   `where.exe` (with the `.exe`) should print a path such as `C:\Users\<you>\.local\bin\claude.exe`, and
   `--version` a version number. If either says it can't be found, sign out of Windows and back in, then try again.
   If it's still missing, install again.
3. **Sign in with the team Claude account:** run `claude`, type `/login`, follow the browser, then type `/exit`.
   Check it works with:
   ```powershell
   claude -p "say hi"
   ```
   It should answer. Students never see or type this sign-in.
4. **Restart Android Studio** if it was open. It reads the PATH when it starts.

Garrett also looks for Claude Code in `%USERPROFILE%\.local\bin` and `%APPDATA%\npm` by himself, so he usually
finds it even when Android Studio's PATH is short. Step 2 is still the quickest way to know it's installed.

Each Windows login on the laptop needs its own Claude Code sign-in.

### Link the laptop to ShopTalk (`questLink`)

This lets Garrett's quest check see the team's quests. It doesn't set up Claude Code. Do it once per laptop
(per Windows login), after step 4 below has given you a copy of the repo:

1. In Android Studio, open the repo and click **Terminal** at the bottom.
2. Run:
   ```powershell
   .\gradlew questLink
   ```
3. Type the **ShopTalk team code** when it asks, and press Enter.

It's good for 120 days. When it runs out, Garrett says "This computer isn't linked to ShopTalk yet": run it again.

### The SourceTree quest buttons (optional)

**Quest Check** and **Ask Garrett** buttons in SourceTree: [Quest buttons](sourcetree.md#quest-buttons-quest-check-and-ask-garrett).

---

## 3. ShopTalk

ShopTalk is at https://ftc-shoptalk.ftc14169alpha.workers.dev.

### On the laptop, once

Open ShopTalk in the laptop's browser and type the **team code** to join, like a phone does.

### For the team, once

Set the **starting PIN**: in mentor mode (mentor PIN), go to **Home → Team roster**, type 6 digits under
**Starting PIN** and tap **Set**. Tell students the starting PIN in person or on paper. Never text or post it.

### For each student

1. **Add them to the roster** (Home → Team roster): first name only, role Student.
2. **Add their GitHub username**: tap **Add GitHub username** under their name and type the username from step 1.
   Then, if anyone else's account pushes to their task, the quest page says so.
3. **The student signs in**: on a quest page tap **Sign in with your PIN**, tap their name, type the **starting
   PIN**, then choose **their own 6-digit PIN** and type it twice. Do this today: until they choose their own PIN,
   anyone who knows the starting PIN can sign in as them.
4. Check the roster now says **Has their own PIN** under their name.
5. Optional: tick **Website & approvals** or **Canva export** if they help with those mentor jobs.

Forgot their PIN? Tap **Reset to starting PIN** under their name. They sign in with the starting PIN again and
choose a new one.

---

## 4. The student's own copy of the code

Each student gets **their own folder** with their own GitHub sign-in, so their pushes are theirs and their
half-finished work never mixes with someone else's.

**Best:** each student has their own Windows login on the laptop. Then their GitHub sign-in, Claude sign-in and
settings are all separate.

**Shared Windows login:** that works too, because the student's username goes in the clone address.

### Clone

1. In SourceTree: **Clone** (or **New… → Clone from URL**).
2. **Source URL**, with their username before the `@`:
   `https://rae-bc4h@github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz.git`
3. **Destination**: a folder of their own, for example `C:\FTC\rae\bc4hstem-2026-2027-biobuzz`.
4. Under **Advanced options**, tick **Recurse submodules**, so the `lab` folder (the simulator and Garrett) comes too.

The same in PowerShell:
```powershell
git clone --recurse-submodules https://rae-bc4h@github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz.git C:\FTC\rae\bc4hstem-2026-2027-biobuzz
```

### Their name on commits

SourceTree: **Repository → Repository Settings → Advanced**, untick **Use global user settings**, then:
- **Name**: their first name;
- **Email**: their `…@users.noreply.github.com` address from step 1.

The same in PowerShell, inside their folder:
```powershell
git config user.name "Rae"
git config user.email "12345678+rae-bc4h@users.noreply.github.com"
```

### Open it

1. In SourceTree's sidebar, under **Remotes → origin**, double-click their robot's main (for example
   `bots/orange/main`) to switch to it.
2. In Android Studio, **File → Open…**, pick **their** folder, and wait for Gradle sync to finish. The first time
   takes several minutes.
3. **Push from SourceTree, not Android Studio.** Android Studio's own GitHub sign-in may be someone else's.

The first time they push, a browser opens to sign in to GitHub. Make sure the **student** is the one signed in to
github.com there, not you or another student.

**The push says 403?** In SourceTree click **Show Full Output** and find the line `denied to …`:
- **Denied to someone else:** the laptop signed in as another account. Put the student's username in the clone
  address (**Repository → Repository Settings → Remotes → origin → Edit**:
  `https://rae-bc4h@github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz.git`), check **Tools → Options →
  Authentication** lists the student's GitHub account, and push again, signing in as the student.
- **Denied to the student themselves:** the organization hasn't approved the sign-in app yet:
  [Approve the sign-in apps](#approve-the-sign-in-apps-for-bc4hstem-once-for-the-organization). If it's approved,
  check their email is verified (github.com **Settings → Emails**; the link is in the team Gmail).

---

## 5. Check Garrett and the whole loop

1. In Android Studio's run menu, pick **Garrett** and click ▶. His window opens and checks the quest by himself.
2. Type "hi" in the box at the bottom. He should answer.
3. If he can't:

| Garrett says | Do this |
|---|---|
| "Garrett's connection closed", or that Claude Code isn't installed or Windows can't find it | Redo [Claude Code](#claude-code-installed-on-path-signed-in), then close Garrett and open him again. |
| Claude isn't signed in | In PowerShell: `claude`, then `/login`. |
| Claude Code is too old | In PowerShell: `claude update`. |
| "This computer isn't linked to ShopTalk yet" | Run [questLink](#link-the-laptop-to-shoptalk-questlink). |
| (In SourceTree, not Garrett) a push fails with 403 | See [The push says 403?](#open-it) above. |
| Anything else, or the window doesn't open | Look in `lab\simulation\build\lab\garrett.log` in the student's folder, and send it to a mentor who codes. |

**Check my quest** and `.\gradlew quest` still work without Claude Code: they just can't chat or give hints.

### The first quest

1. A mentor posts a quest in ShopTalk (**Quests → New**) for the student's robot, or picks an open one.
2. The student signs in, opens the quest and **claims** a task.
3. The quest page shows their task branch with copy buttons. They follow its **How to start** steps.
4. Garrett names them and the task: `[ok] On your task branch` and `Next: start coding`.
5. After their first push, the quest page's GitHub activity shows **their** GitHub username with no "not …'s
   account" warning.

For the full test of every part, see [Dev computer checklist, step 3](dev-computer-checklist.md#3-test-the-whole-quest-loop-with-a-student).

---

## Checklist

Print it, or copy it into the student's notebook page.

- [ ] GitHub account, username first-name only, made with `ftc14169alpha+FIRSTNAME@gmail.com` if it's a team one
- [ ] Email private on GitHub; noreply address copied
- [ ] Password and recovery codes in the mentors' password manager
- [ ] Invited to BC4HSTEM, invite accepted as the student
- [ ] Sourcetree and Git Credential Manager approved for BC4HSTEM (once for the organization)
- [ ] Laptop: Git, Android Studio, SourceTree installed
- [ ] Claude Code: `where.exe claude` finds it, `claude -p "say hi"` answers (team account)
- [ ] Laptop joined ShopTalk in the browser (team code)
- [ ] ShopTalk: starting PIN set for the team
- [ ] ShopTalk: student on the roster, GitHub username added
- [ ] ShopTalk: student chose their own PIN (roster says "Has their own PIN")
- [ ] Own folder cloned with their username in the URL, submodules included
- [ ] Their first name and noreply email set on the repo
- [ ] `.\gradlew questLink` run on this laptop (team code)
- [ ] Garrett opens and answers "hi"
- [ ] First task claimed, branch made, first push shows their GitHub username
