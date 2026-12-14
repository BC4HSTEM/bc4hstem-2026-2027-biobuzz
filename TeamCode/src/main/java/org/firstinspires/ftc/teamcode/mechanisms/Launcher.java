package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import java.util.function.DoubleSupplier;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * The launcher: one flywheel motor ("launcher") that throws POLLEN at the HIVE.
 *
 * How it decides how fast to spin (walk through it in this order):
 *   1. Autos call setAutoVelocity()?        -> LAUNCHER_AUTO_TARGET_VELOCITY.   (their calls are commented out today)
 *   2. Robot called aimWith(...) (it does, for every OpMode) and the table is on (Y in TeleOp)?
 *                                           -> a speed from the distance table, for the turret's distance to the HIVE.
 *   3. Otherwise                            -> LAUNCHER_TARGET_VELOCITY, one fixed speed (1150).
 *
 * How it decides it is READY to shoot (atTargetVelocity(), which the feeder waits for):
 *   - Table speeds: inside a window, target - TABLE_SPEED_TOLERANCE to target + TABLE_SPEED_TOLERANCE.
 *     Too slow falls short; too fast flies over. Either way the feeder waits.
 *   - Fixed speeds: just above the minimum, the way it has always worked on the real robot.
 *
 * @Config makes every "public static" value below show up in FTC Dashboard (192.168.43.1:8080/dash),
 * where you can change it while the robot runs. Changes there are lost at restart: type good values back here.
 */
@Config
public class Launcher {

    // ON = spin at the target speed, OFF = stop. on(), off() and toggle() switch it; periodic() acts on it.
    enum Mode {
        ON,
        OFF
    }
    private DcMotorEx launcher = null;

    // Speeds are in encoder ticks per second (what DcMotorEx.getVelocity() reports), not RPM.
    public static int LAUNCHER_TARGET_VELOCITY = 1150;
    public static int LAUNCHER_MIN_VELOCITY = 1100;
    public static int LAUNCHER_AUTO_TARGET_VELOCITY = 3200;
    public static int LAUNCHER_AUTO_MIN_VELOCITY = 3150;
    // false = TeleOp speeds, true = auto speeds (see setAutoVelocity). The speeds are read from the
    // constants every loop, so changing them in FTC Dashboard takes effect right away.
    private boolean useAutoVelocity = false;

    // ---------------------------------------------------------------------------------------------
    // The distance table. Each row: a distance in inches (as the turret reports it) and the launcher
    // speed that scores from there. Between two rows the speed is blended (see speedForDistance);
    // closer than row 1 uses row 1, farther than row 6 uses row 6. Keep the rows in order, nearest first.
    //
    // Row 1 is REAL: the autos shoot from about 54-56 in at 1150, which scored about 1 in 3 in Dec 2026.
    // Rows 2-6 come from the simulator (lab hiveShotTable) with the HIVE opening set to 32 in, the height that
    // makes the simulator agree with row 1. The 45° launch angle and that 32 in are still to be measured.
    // To replace a row with a real one:
    //   1. Drive until telemetry's "Hive distance (in)" reads about that row's distance.
    //   2. In FTC Dashboard, change that row's speed until shots score, then try a bit above and below.
    //   3. Type the middle of the speeds that scored back into this file and commit it (a T commit).
    // ---------------------------------------------------------------------------------------------
    public static boolean USE_DISTANCE_TABLE = true;   // Y on gamepad 1 flips it in TeleOp
    public static double TABLE_1_IN = 54,  TABLE_1_SPEED = 1150;   // real: the autos' shooting spot
    public static double TABLE_2_IN = 72,  TABLE_2_SPEED = 1215;
    public static double TABLE_3_IN = 96,  TABLE_3_SPEED = 1345;
    public static double TABLE_4_IN = 108, TABLE_4_SPEED = 1410;
    public static double TABLE_5_IN = 120, TABLE_5_SPEED = 1473;
    public static double TABLE_6_IN = 132, TABLE_6_SPEED = 1533;
    // The ready window with the table on: the feeder runs only within this many ticks/s of the target,
    // above or below. Narrower = more consistent shots but more waiting. Tune it with real shots too.
    // The simulator's scoring windows are about ±20 to ±40, so 35.
    public static double TABLE_SPEED_TOLERANCE = 35;

    // Where the distance comes from. Robot.java hands in the turret's getDistanceToHive (see aimWith).
    // null means nobody did: then the table is never used.
    private DoubleSupplier distanceToHive = null;


    private boolean on = false;
    private Launcher.Mode mode = Launcher.Mode.OFF;

    private final Telemetry telemetry;

    public Launcher(Robot robot){

        launcher = robot.hardwareMap.get(DcMotorEx.class, "launcher");

        telemetry = robot.telemetry;
    }

    public void turnOn() {
        on = true;
    }

    public void turnOff() {
        on = false;
    }

    // Commands for the Ivy scheduler: schedule() them from an OpMode, e.g. robot.launcher.on().schedule().
    public Command on() {
        return instant(() -> mode = Launcher.Mode.ON).requiring(launcher);
    }

    public Command off() {
        return instant(() -> mode = Launcher.Mode.OFF).requiring(launcher);
    }

    public Command toggle() {
        return conditional(() -> mode == Launcher.Mode.OFF, on(), off());
    }

    /**
     * Pick the speed from the distance table, using this distance in inches. Robot.java calls it once:
     *   launcher.aimWith(turret::getDistanceToHive);
     * "robot.turret::getDistanceToHive" hands over the method itself (a DoubleSupplier), not today's number,
     * so the launcher asks the turret for the latest distance every loop.
     */
    public void aimWith(DoubleSupplier distanceInches) {
        distanceToHive = distanceInches;
    }

    /** True when the speed comes from the table: the table is on, we are not on auto speeds, and aimWith was called. */
    public boolean usingTable() {
        return USE_DISTANCE_TABLE && !useAutoVelocity && distanceToHive != null;
    }

    /**
     * The table's speed for a distance. Example with rows 2 and 3: 84 in is halfway from row 2 (72 in, 1215)
     * to row 3 (96 in, 1345), so the speed is halfway too: 1215 + 0.5 × (1345 - 1215) = 1280.
     * "static" because it only uses the table, not this launcher's motor, so it can be tried on its own.
     */
    public static double speedForDistance(double inches) {
        double[] in = {TABLE_1_IN, TABLE_2_IN, TABLE_3_IN, TABLE_4_IN, TABLE_5_IN, TABLE_6_IN};
        double[] speed = {TABLE_1_SPEED, TABLE_2_SPEED, TABLE_3_SPEED, TABLE_4_SPEED, TABLE_5_SPEED, TABLE_6_SPEED};
        if (inches <= in[0]) return speed[0];                     // nearer than the first row: hold row 1
        for (int i = 1; i < in.length; i++) {
            if (inches <= in[i]) {                                // between row i-1 and row i
                double fraction = (inches - in[i - 1]) / (in[i] - in[i - 1]);   // 0 at row i-1, 1 at row i
                return speed[i - 1] + fraction * (speed[i] - speed[i - 1]);
            }
        }
        return speed[in.length - 1];                              // farther than the last row: hold row 6
    }

    public double getVelocity() {
        return launcher.getVelocity();
    }

    /** The speed periodic() spins to. The order of the checks is the order in the class comment at the top. */
    public double getTargetVelocity() {
        if (useAutoVelocity) return LAUNCHER_AUTO_TARGET_VELOCITY;
        if (usingTable()) return speedForDistance(distanceToHive.getAsDouble());
        return LAUNCHER_TARGET_VELOCITY;
    }

    /** The slowest speed that still counts as ready. */
    public double getMinVelocity() {
        if (useAutoVelocity) return LAUNCHER_AUTO_MIN_VELOCITY;
        if (usingTable()) return getTargetVelocity() - TABLE_SPEED_TOLERANCE;
        return LAUNCHER_MIN_VELOCITY;
    }

    /**
     * The fastest speed that still counts as ready. Only the table has a top limit: as the robot drives closer,
     * the target drops, and the flywheel needs a moment to slow down; shooting then would fly over the HIVE.
     * Fixed speeds keep no top limit, the way they have always worked on the real robot.
     */
    public double getMaxVelocity() {
        if (usingTable()) return getTargetVelocity() + TABLE_SPEED_TOLERANCE;
        return Double.MAX_VALUE;
    }

    /** Ready to shoot: the speed is inside the window. TeleOp's feeder and the autos' feedWhileReady wait for this. */
    public boolean atTargetVelocity(){
        double velocity = getVelocity();
        return velocity >= getMinVelocity() && velocity <= getMaxVelocity();
    }
    /**
     * Use the LAUNCHER_AUTO_* speeds instead of the TeleOp ones. Until Dec 2026 this method had no
     * effect (the speeds it set were never read), so autos have always shot at TeleOp speed. The
     * autos' calls are commented out to keep that proven behaviour; uncomment one to try auto speeds.
     */
    public void setAutoVelocity(){
        useAutoVelocity = true;
    }


    private void setVelocity(double velocity) {
        launcher.setVelocity(velocity);

    }

    /**
     * Runs every loop (RobotOpMode schedules it): spin to the target when ON, stop when OFF, and report.
     * Telemetry reads like "Launcher (ticks/s)  TABLE 1240 of 1280  WAIT":
     * where the speed comes from, the speed now, the target, and READY or WAIT.
     */
    public Command periodic() {
        return infinite(() -> {
            if (mode == Launcher.Mode.ON) {
                setVelocity(getTargetVelocity());
            } else {
                setVelocity(0);
            }

            telemetry.addData("Launcher (ticks/s)", "%s  %.0f of %.0f  %s",
                    usingTable() ? "TABLE" : "FIXED", getVelocity(), getTargetVelocity(),
                    atTargetVelocity() ? "READY" : "WAIT");

        });
    }
}
