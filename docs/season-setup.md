# New-season runbook

How `bc4hstem-2026-2027-biobuzz` was created (December 2026). Follow the same steps every season.
**When:** FIRST announces the game name around May, and kickoff plus the new SDK arrive in early September. You can create the repo before the name is known and rename it afterwards (see step 1).

## 1. Name the repo
`bc4hstem-<YYYY>-<YYYY>-<gamename>`, lowercase, e.g. `bc4hstem-2026-2027-biobuzz`.
If the game name isn't out yet, use `bc4hstem-<YYYY>-<YYYY>` and rename it later in GitHub → Settings. GitHub redirects the old URL. In SourceTree, update the remote URL anyway (Repository → Repository Settings → Remotes → Edit).

## 2. Start from FIRST's SDK (a standalone copy, not a fork)
BC4HSTEM already owns forks of FtcRobotController, and GitHub allows only one fork per account. A standalone copy also means nobody can accidentally open a PR against FIRST's repo.
```bash
git clone --branch v12.0 https://github.com/FIRST-Tech-Challenge/FtcRobotController.git bc4hstem-2026-2027-biobuzz
cd bc4hstem-2026-2027-biobuzz
git checkout -b main
git remote rename origin upstream          # FIRST's repo, used later to pull SDK updates
```
Use the newest release tag (`gh api repos/FIRST-Tech-Challenge/FtcRobotController/releases/latest`).

## 3. Season libraries (one commit)
- `build.dependencies.gradle`: Pedro, Ivy, FTC Dashboard and Panels repositories and versions. Use the versions the simulator lab expects (see `lab/` release notes).
- `build.common.gradle`: `compileSdkVersion 34`.
- Check: `./gradlew :TeamCode:assembleDebug`.

## 4. Robot code
- Bring in shared code onto `main`, from last season or a template. Keep track of where it came from in the commit message.
- **Import with git objects, not file copies.** On macOS and Windows, a copy can silently change `shooter.java` to `Shooter.java`:
  ```bash
  git fetch ../old-repo "+refs/remotes/origin/*:refs/old/*"
  git rm -r -q --cached TeamCode/src
  git read-tree --prefix=TeamCode/src/ refs/old/master:TeamCode/src
  git commit -m "R(teamcode): import shared code from old-repo master @ <sha>"
  git reset --hard && git clean -fd TeamCode/src
  ```

## 5. Simulator lab
```bash
git submodule add https://github.com/BC4HSTEM/virtual-robot-partytime-lab.git lab
git submodule update --init --recursive
```
- `settings.gradle`: add the foojay `plugins {}` block, then include `:Simulation` only when `lab/` exists (copy it from this repo).
- `gradle.properties`: `lab.teamCodeDir=TeamCode/src/main/java` and `lab.defaultProfile=<first robot>`
- `robot-profiles/<bot>.json`: one per robot, with the hardware names from the Driver Hub configuration (see [robot profiles](../lab/docs/robot-profiles.md)). Last season's files are a good start.
- `lab-config.gradle`: files the simulator can't compile, each with a reason. Start with the Pedro tuning files.
- `.gitignore`: replace `.idea/` with `.idea/*` and `!.idea/runConfigurations/`, then copy `.idea/runConfigurations/*.xml`.
- **Check:**
  - `./gradlew :Simulation:compileJava`
  - `./gradlew :Simulation:validateProfiles`
  - `./gradlew :Simulation:compatibilityReport`, saved to `docs/simulation-compatibility.md`
  - The APK must contain no simulator classes (CI checks this).

## 6. Publish and protect
```bash
gh repo create BC4HSTEM/<name> --public --source . --remote origin --push
```
Public repos on the Free plan support rulesets. Copy `.github/` (README, PR template, workflows), then add the rulesets (see [branching](branching.md)).

## 7. Robot branches
For each robot: `git checkout -b bots/<bot>/main main`, import that robot's code (step 4 method), set `lab.defaultProfile=<bot>` in `gradle.properties`, push. Recreate in-progress features as `bots/<bot>/feature/<feature>` and open PRs.

## 8. Pulling FIRST SDK updates mid-season
```bash
git fetch upstream --tags
git checkout -b sdk/v12.1 main && git merge v12.1    # resolve conflicts, then PR into main
```
After it merges, each robot pulls it in with a PR from `main` into `bots/<bot>/main`.

## Lessons from 2026
- Fork limit: GitHub allows one fork per account, so use a standalone copy (step 2).
- Case-insensitive file systems can rename files during a copy, so import with git objects (step 4).
- The CI APK build needs more than the 1 GB Gradle heap that FIRST's `gradle.properties` sets. The workflow passes `-Xmx4g`.
- A relative `lab.teamCodeDir` once resolved against the wrong folder and silently compiled nothing. The lab now resolves it from the project root and fails loudly.
