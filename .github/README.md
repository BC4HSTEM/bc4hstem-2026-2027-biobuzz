# Partytime ^s · FTC #14169 · BIOBUZZ 2026–2027

<p align="center"><a href="https://github.com/BC4HSTEM/virtual-robot-partytime-lab/blob/main/docs/PARTY.md"><img src="https://raw.githubusercontent.com/BC4HSTEM/virtual-robot-partytime-lab/main/docs/assets/party-poster.svg" alt="Every design goes through the PARTY" width="380"></a></p>

Robot code for the **BIOBUZZ** season, built on FIRST's FTC SDK **12.0**, with Pedro Pathing 3, Ivy commands, FTC Dashboard, Panels, and the **Partytime lab simulator**. You write code once, then run it in the simulator or deploy it to the robot.

## Quick start
1. **Clone with submodules.** In SourceTree, use *Clone* → `https://github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz.git`; SourceTree includes submodules automatically. From a terminal: `git clone --recurse-submodules https://github.com/BC4HSTEM/bc4hstem-2026-2027-biobuzz.git`
2. **Open the folder in Android Studio** and wait for Gradle sync. The first sync downloads everything, including the simulator's JDK.
3. **Switch to your robot's branch:** `bots/green/main` or `bots/orange/main` (mentors: `bots/mentors/green/main` or `bots/mentors/orange/main`). Then make a feature branch from it (see [branching](../docs/branching.md)).
4. **Run it:**
   - 🖥️ **Simulate Robot:** choose it in the run menu, then ▶ to run or 🐞 to debug. It opens on your branch's robot, built from `robot-profiles/<bot>.json`.
   - 🛠️ **Robot Workbench:** edit your robot's profile (motors, names, odometry) with a live drawing, then save and simulate.
   - 📊 **Dashboards:** while the simulator runs, open FTC Dashboard at http://localhost:8080/dash and Panels at http://localhost:8001. Telemetry, live tuning (`@Config`, `@Configurable`) and INIT/START/STOP work like on the robot.
   - 🟡 **Pollen:** the field starts with the pieces in `field/field.json`, and each robot starts with 4. The intake picks pieces up, the windmill feeds them past the pusher, and the launcher shoots them. Watch the console for where they land.
   - 🤖 **TeamCode:** the normal robot app. Deploy only when you're connected to *your* robot's Control Hub and it's safe.

## How we work
- Every design, including code, goes through **PARTY**. Commit messages and PRs use the PARTY steps.
- Branches: `main` → `bots/<bot>/main` → `bots/<bot>/feature/<feature>`. All merges go through pull requests. See [docs/branching.md](../docs/branching.md).
- CI checks every PR: the robot APK builds, contains no simulator code, and the simulator still compiles. CI never deploys to a robot.

## Docs
- [Branching and pull requests](../docs/branching.md)
- [Robot profiles](../lab/docs/robot-profiles.md): how the simulator knows your robot's motors and servos
- [Dashboards](../lab/docs/dashboards.md): FTC Dashboard and Panels in the simulator
- [Mechanisms](../lab/docs/mechanisms.md): flywheel, servos and game pieces in the simulator
- [Simulator compatibility](../docs/simulation-compatibility.md): which OpModes run in the simulator
- [New-season runbook](../docs/season-setup.md): how this repo was created, and how to create next season's
- FTC SDK documentation: [README.md](../README.md) (FIRST's own)
