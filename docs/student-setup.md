# Student setup: from a new laptop to driving the simulator

About 45 minutes the first time, mostly downloads. Do it on Wi‑Fi. Ask a mentor if a step looks different on your screen.

## 1. Accounts
- A **GitHub** account. Send your username to a mentor so you're added to BC4HSTEM.
- On a shared team computer you get your **own copy of the code** with your own GitHub login. A mentor sets it up: [Onboarding a dev student](onboarding-dev-student.md).
- In **ShopTalk**, sign in by tapping your name. The first time, type the team's starting PIN from a mentor, then choose your own 6-digit PIN. Don't share it.

## 2. Install
| Tool | Get it from | Notes |
|---|---|---|
| **Android Studio** (Narwhal 3 Feature Drop or later) | developer.android.com/studio | Accept the defaults. |
| **SourceTree** | sourcetreeapp.com | Sign in with GitHub when it asks (Bitbucket account not needed). |

You don't need to install Java. The first Gradle sync downloads what the simulator needs.

## 3. Get the code
1. In SourceTree: **New… → Clone from URL**.
2. URL: `https://github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz`
3. Destination: `Documents/ftc/bc4hstem-2026-2027-biobuzz`. SourceTree also downloads the `lab` folder (the simulator).
4. In the sidebar under **Remotes → origin**, double-click your robot's main, for example `bots/green/main`. SourceTree makes a local copy of it.

## 4. Open it in Android Studio
1. **File → Open…** and pick the `bc4hstem-2026-2027-biobuzz` folder.
2. Wait for **Gradle sync** to finish (bottom bar). The first time takes several minutes.

The first sync also sets up git for you:
- `lab` follows your branch switches and pulls, so you never commit it by accident.
- New commits start from the PARTY template (`docs/party-commit.txt`).
- Every commit is checked for the PARTY format before it's saved.

## 5. Run the simulator
1. In the run menu at the top, pick **Simulate Robot**, then click ▶.
2. It opens your robot, set by the branch you're on (`lab.defaultProfile` in `gradle.properties`).
3. Pick an OpMode, press **INIT**, then **START**.
4. Drive with the **on-screen gamepad** in the simulator window. Plugged-in gamepads and FTC Dashboard's gamepad don't drive the simulator yet.
5. While it runs: **FTC Dashboard** at http://localhost:8080/dash and **Panels** at http://localhost:8001 show telemetry and let you tune `@Config` values live.

Other entries in the run menu:
- **Robot Workbench**: edit your robot's profile with a live drawing.
- **Check Robot Profiles**: checks every profile before you commit one.

## 6. Make your first change
Follow [SourceTree: branch, commit, pull request](sourcetree.md).

## 7. On a quest: ask Garrett
When you're working on a [ShopTalk Quest](https://ftc-shoptalk.ftc14169alpha.workers.dev/quests) task, pick **Garrett** in the run menu and click ▶ (or run `./gradlew garrett` in the Terminal).
Garrett the Carrot, the team mascot, opens in his own window and checks your quest by himself: he builds the robot code and the simulator, tells you which task you're on, and checks your branch, commits and builds. If the code doesn't build, he shows the compiler's first error. He gives you **one next step** and ends with the quest's **Done when**. Click **Check my quest** to check again after a change. Details: [the Garrett window](../lab/docs/quest.md#the-garrett-window-gradlew-garrett).

Stuck? Click **I'm stuck: give me a hint**, or type a question in the box at the bottom, like "why does the turret spin the other way?". Garrett reads your code and gives **one hint**. Say what you tried and ask again for a bigger hint (3 at most), then ask a mentor. He never writes your code or changes a file; you type every change. Nothing is saved when you close the window.

Without the window, in the Terminal: `./gradlew quest` checks, and `./gradlew coach -Pask="your question"` gives one hint. To chat in the Terminal instead, run `tools/garrett.sh` (Mac) or `tools\garrett` (Windows) and chat with Garrett. He can read your code and run the quest check, but he can't change a file. Type `/exit` when you're done. Chats are saved on this computer's login, so another student could reopen one: keep them about the robot.

Once per computer, a mentor links it to ShopTalk: in the Terminal, `./gradlew questLink`, then types the team code.
For the coach, the computer also needs Claude Code installed and signed in with the team account.

## When something goes wrong
| You see | Do this |
|---|---|
| SourceTree lists `lab` as a change | Don't commit it. Click **Terminal** in SourceTree and run `git submodule update`. |
| The `lab` folder is empty, or Gradle sync can't find `lab/simulation` | Click **Terminal** in SourceTree, run `git submodule update --init --recursive`, then sync Gradle again. |
| A new simulator feature (for example a new motor) isn't in the Workbench | Your bot branch doesn't have that lab version yet. Gradle sync never updates `lab`. Ask a maintainer to sync it in ([Updating the simulator](branching.md#updating-the-simulator)), then pull and sync Gradle. |
| Gradle sync fails on the first try | **File → Sync Project with Gradle Files** once more. Downloads sometimes time out. |
| The commit box is empty, no PARTY template (Mac) | Nothing stops the commit; type the message. To get the template back: Gradle sync once, then close and reopen SourceTree. Still empty? Click **Terminal** in SourceTree and run `git config commit.template "$(pwd)/docs/party-commit.txt"`. |
| The commit box is always empty (Windows) | SourceTree for Windows never fills in the template, even when git has it. Click **Terminal** in SourceTree and run `clip < docs/party-commit.txt`, then click in the commit box and press Ctrl+V. After one PARTY commit on this computer, the **clock** button by the commit box lists it: pick it and change the words. (Just checking git has it? `GIT_EDITOR='cat "$1"; false #' git commit --allow-empty` prints the template and commits nothing.) |
| "PARTY tips" when you commit | Your commit is saved. The tips say how to make it show in the ShopTalk notebook next time, for example `R(intake): widen roller gap`. |
| Garrett says "This computer isn't linked to ShopTalk yet" | Ask a mentor to run `./gradlew questLink` once on this computer. He still checks your branch and builds without it. |
| The SourceTree buttons say "Not logged in" but `./gradlew coach` in the Terminal works | Quit SourceTree and open it again from the Dock or Start menu, not from a terminal. |
| No **Quest Check** or **Ask Garrett** under Actions → Custom Actions | A mentor adds them once per computer: [Quest buttons](sourcetree.md#quest-buttons-quest-check-and-ask-garrett). |
| Garrett says "The coach isn't set up on this computer yet", or that Claude isn't signed in | Ask a mentor to install Claude Code and sign in with the team account. **Check my quest** and `./gradlew quest` still work. |
| Garrett says his connection closed, or that Claude Code isn't installed or can't be found | Ask a mentor: [Claude Code: installed, on PATH, signed in](onboarding-dev-student.md#claude-code-installed-on-path-signed-in). **Check my quest** still works. |
| The Garrett window doesn't open | Ask a mentor: what went wrong is in `lab/simulation/build/lab/garrett.log`. `./gradlew quest` still works in the Terminal. |
| The simulator says an OpMode isn't supported | **Simulator Compatibility Report** in the run menu lists what runs and why. |
