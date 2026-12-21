# Branching and pull requests

```
main                                   shared code, simulator wiring, CI     ← maintainers merge
 ├─ bots/mentors/green/main            the mentors' copy of the green bot   ← bot leads + maintainers merge
 │    └─ bots/mentors/green/feature/<feature>
 ├─ bots/mentors/orange/main           the mentors' copy of the orange bot (tank drive)
 │    └─ bots/mentors/orange/feature/<feature>
 ├─ bots/green/main
 │    └─ bots/green/feature/<feature>
 └─ bots/orange/main
      └─ bots/orange/feature/<feature>
```

Each real robot has a **mentor bot**: the mentors' version of the same robot, built on the shared
mechanisms architecture (Robot, RobotOpMode, `mechanisms/`, Pedro Pathing). Students can compare it with
their own branch, and mentors can walk a team through a change on it first. Its robot profile is
`robot-profiles/mentors-<bot>.json`, so it drives like the real robot in the simulator.

## Rules
1. **Nobody pushes directly** to `main` or any `bots/<bot>/main`. Every change arrives through a **pull request (PR)**.
2. **Robot work:** branch from your robot's main, for example `bots/green/feature/intake-rollers`, then open a PR back into `bots/green/main`.
3. **Shared work** (helpers every robot uses, simulator setup, CI): branch from `main` and open a PR into `main`. After it merges, each robot pulls it in with a PR from `main` into `bots/<bot>/main`.
4. **Changes flow down:** `main → bots/<bot>/main → features`. Robot-only code never goes up into `main`. If something proves useful to every robot, rebuild it as a shared change.
5. **PARTY commits:** start each commit message with the step letter and the area, e.g. `R(intake): widen roller gap to 4 cm`. Add `Problem:`, `Did:`, `Result:` and `Next:` lines. The letter is the PARTY step: **P** Pinpoint the Problem, **A** Analyze & Brainstorm, **R** Rapid Prototype & Build, **T** Test & Measure, **Y** Ask why! Reflect & Iterate. `Y` commits explain the 5 Whys and need a `Root cause:` line. See [PARTY](../lab/docs/PARTY.md).
6. **CI must pass** before merging. It checks that the robot APK builds and that the simulator compiles.

## Who can merge
| Branch | Needs | Who can merge |
|---|---|---|
| `main` | PR + 1 approval + robot checks passing | @hbostic, @soulreverie |
| `bots/<bot>/main`, `bots/mentors/<bot>/main` | PR + 1 approval + robot checks passing | @ftc14169beta (lead, all bots), @hbostic, @soulreverie |
| `bots/<bot>/feature/*`, `bots/mentors/<bot>/feature/*` and other branches | nothing | anyone |

The rules apply to admins too: nobody pushes straight to `main` or `bots/<bot>/main`.
Only the people above can create a new `bots/<bot>/main`, for example when a yellow bot joins.
`.github/CODEOWNERS` asks the right reviewers automatically.

## Branch names
| Kind | Pattern | Example |
|---|---|---|
| Shared | `<type>/<topic>` off `main` | `ci/season-checks`, `docs/season-setup` |
| Robot main | `bots/<bot>/main` | `bots/orange/main` |
| Robot feature | `bots/<bot>/feature/<feature>` | `bots/green/feature/intake-rollers` |
| Mentor bot main | `bots/mentors/<bot>/main` | `bots/mentors/orange/main` |
| Mentor bot feature | `bots/mentors/<bot>/feature/<feature>` | `bots/mentors/green/feature/shooter` |

Use lowercase and dashes, with no spaces. Git treats `Shooter` and `shooter` as different names, so stick to lowercase.

> Step by step in SourceTree: [SourceTree: branch, commit, pull request](sourcetree.md). New laptop? [Student setup](student-setup.md).

## The `lab` folder (simulator)
`lab/` is a submodule: a pointer to one version of the simulator. Gradle sync turns on `submodule.recurse`, so switching branches and pulling update it automatically.
- **Don't commit `lab`** unless you're deliberately updating the simulator. If SourceTree lists `lab` as a change right after a branch switch, run `git submodule update` (Terminal button in SourceTree) instead of committing.
- CI blocks any PR that moves `lab` to an older version.
- **A new simulator feature isn't in the Workbench after Gradle sync?** That's expected: sync builds the `lab`
  version your branch records and never moves it forward. The feature arrives once `main` takes the new lab
  and your bot branch syncs `main` in (below). Then pull, and sync Gradle again.

## Updating the simulator
Maintainers do this when the lab gains something the robots need, for example a new motor type. A lab change
reaches a bot branch in three hops: **lab → `main` → each `bots/.../main`**. Each hop is a pull request.

### 1. The lab change is pushed
The lab's own README, "Shipping a lab change", has the order: `third_party/virtual_robot` first, then the lab.
Note the lab commit you want (its short id, e.g. `ed65849`).

### 2. Move `lab` on `main`
Terminal in the season repo folder (`<lab-commit>` and `<topic>` are yours to fill in):

```sh
git fetch origin
git checkout -b feature/lab-<topic> origin/main
git -C lab fetch origin
git -C lab checkout <lab-commit>
git submodule update --init --recursive
git add lab
git commit            # e.g. R(lab): goBILDA 117 RPM motor in profiles and the Workbench
git push -u origin feature/lab-<topic>
```

In the commit, the `Did:` line names the move: `Moved lab to <lab-commit> (lab #<PR>)`. Open a PR into
`main` titled like the commit. Once CI passes, a maintainer merges it.

### 3. Sync `main` into every bot branch
After step 2 merges, every robot pulls it in with its own PR. Run this once per bot main:
`bots/green`, `bots/orange`, `bots/mentors/green`, `bots/mentors/orange`.

```sh
git fetch origin
git checkout -b bots/green/feature/sync-lab-<topic> origin/bots/green/main
git merge origin/main         # keep the default merge message
git push -u origin bots/green/feature/sync-lab-<topic>
```

Open a PR into `bots/green/main` titled `Sync main into bots/green/main: <what changed>`, with a body like
"Brings main into bots/green/main. Main now has lab `<lab-commit>` (#<PR>): <what changed>." Repeat with
`bots/orange`, `bots/mentors/green` and `bots/mentors/orange` in place of `bots/green`.

If `git merge` stops on a conflict, the bot branch changed the same lines as `main`. Fix it with the bot's
lead, or ask a maintainer. Don't resolve a `lab` conflict by picking the older commit: CI refuses that.

### 4. Everyone pulls
Once a bot's sync PR merges, its students pull their bot branch. `lab` follows automatically. Sync Gradle
and restart the Workbench.

**Trying a lab version before it merges:** `git -C lab checkout <lab-commit>` then
`git submodule update --init --recursive`. SourceTree lists `lab` as a change: don't commit it on a bot
branch. `git submodule update` puts it back.
