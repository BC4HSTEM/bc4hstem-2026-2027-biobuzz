# SourceTree: branch, commit, pull request

One loop for every change. New here? Do [Student setup](student-setup.md) first. The rules behind it are in [Branching and pull requests](branching.md).

```
pull your robot's main → make a feature branch → change + test in the simulator
   → commit (PARTY) → push → pull request → checks pass + review → merge
```

## 1. Start from your robot's latest code
1. In the sidebar under **Branches**, double-click your robot's main, for example `bots/green/main`.
2. Click **Pull**. Now you have everyone's merged work.

## 2. Make a feature branch
1. Click **Branch**.
2. New branch: `bots/<bot>/feature/<what>`, lowercase with dashes, for example `bots/green/feature/intake-rollers`.
3. Leave **Checkout new branch** ticked. Click **Create Branch**.

## 3. Change and test
Edit in Android Studio, then run **Simulate Robot** and check it does what you meant. No robot needed.

## 4. Commit with PARTY
1. In SourceTree, click **Commit**.
2. Tick the files you changed. Leave `lab` unticked unless a mentor asked you to update the simulator.
3. The message box starts with the PARTY template. Fill it in:
   ```
   R(intake): widen roller gap to 4 cm

   Problem: balls jammed between the rollers
   Did: moved the rear roller back 1 cm
   Result: 10 of 10 balls went through in the simulator
   Next: test on the robot
   ```
   The first letter is the PARTY step: **P** Pinpoint the Problem, **A** Analyze & Brainstorm, **R** Rapid Prototype & Build, **T** Test & Measure, **Y** Ask why! Reflect & Iterate. A **Y** commit also needs a `Root cause:` line.
4. Tick **Push changes immediately to origin**, then click **Commit**.

The template is a helper, not a gate: nothing stops a commit. No template in the box? Type the first line yourself. Commits that start like `R(intake): …` show up in the ShopTalk notebook, so write them for a judge to read; others are kept but left out of it, and you may see "PARTY tips" saying so.

## 5. Open a pull request
1. Click **Create Pull Request** in SourceTree, or open the repo on GitHub and click **Compare & pull request** on the yellow banner.
2. **Base** must be your robot's main (`bots/green/main`), not `main`. On a quest task, the base is the quest branch
   instead (`bots/green/quest/<quest>`): the quest page in ShopTalk shows it.
3. Title: your PARTY first line. Description: what you tested and how.
4. Click **Create pull request**.

## 6. Checks and review
- **APK + simulator**: the robot app builds and the simulator compiles.
- **PARTY commit messages**: never fails. A commit that won't show in the ShopTalk notebook gets a note under **Details**.
- **Side quest check**: only on a pull request from a side quest branch (`…/self/…`) into a team branch. It passes once a mentor approves the side quest for the team in ShopTalk. Until then it's red and says how to propose it; your side quest branch is still yours to explore on.
- On a quest, ShopTalk follows along: opening the pull request puts your task **In review**, and merging it marks it **Done**.
- On a quest, new work comes from the quest branch: teammates' finished tasks, plus your robot's main, which GitHub merges into the quest branch every 15 minutes. Garrett's quest check tells you when to merge the quest branch into your task.
- One reviewer approves (your bot lead or a mentor), then they merge.

A red check? Click **Details** to see why, fix it on the same branch, commit and push again. The pull request updates itself.

## 7. After the merge
Double-click your robot's main, **Pull**, and start the next feature from step 2. Delete the old feature branch: right-click it → **Delete**.

## Quest buttons: Quest Check and Ask Garrett
On a [ShopTalk Quest](student-setup.md#7-on-a-quest-ask-garrett) task branch, two buttons under **Actions → Custom Actions**:

- **Quest Check (Garrett)** builds the robot code and the simulator. Garrett then says where you are on your quest and the one thing to do next.
- **Ask Garrett (coach)** asks what you're stuck on (leave it empty to be coached on your next step), then Garrett gives one hint. Ask the same thing again for a bigger hint.

The answer appears in SourceTree's output window. The first run takes a minute or two while it builds.

**Set up once per computer** (a mentor, about 2 minutes). SourceTree keeps custom actions in its own settings, not in the repo, so each computer needs them once:

| | Mac | Windows |
|---|---|---|
| Open | **SourceTree → Settings → Custom Actions → Add** | **Tools → Options → Custom Actions → Add** |
| Menu caption | `Quest Check (Garrett)` | `Quest Check (Garrett)` |
| Script to run | `…/bc4hstem-2026-2027-biobuzz/tools/sourcetree/quest.sh` | `…\bc4hstem-2026-2027-biobuzz\tools\sourcetree\quest.cmd` |
| Parameters | `$REPO` | `$REPO` |
| Tick | **Show Full Output** | **Show Full Output** |

Then **Add** a second one: caption `Ask Garrett (coach)`, script `coach.sh` (Mac) or `coach.cmd` (Windows), parameters `$REPO`, **Show Full Output** ticked. Leave **Run command silently** unticked for both.

`$REPO` is the repository you have open, so one pair of actions works for every student's clone on the computer. Point the script at any clone's copy; they are all the same.
