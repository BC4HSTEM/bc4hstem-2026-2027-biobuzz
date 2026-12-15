package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import java.util.function.DoubleSupplier;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * The launcher: one flywheel motor ("launcher") that throws POLLEN at the HIVE.
 *
 * ORANGE BOT: it has no turret, so Robot.java doesn't call aimWith and the launcher always uses the
 * fixed speed below (1250, the starter bot's). The distance table stays for later: hand aimWith a
 * distance worked out from the robot's pose, once the drivers aim by turning the robot.
 *
 * How it decides how fast to spin (walk through it in this order):
 *   1. Autos call setAutoVelocity()?        -> LAUNCHER_AUTO_TARGET_VELOCITY.   (their calls are commented out today)
 *   2. Robot called aimWith(...) (it does, for every OpMode) and the table is on (Y in TeleOp)?
 *                                           -> a speed from the distance table, for the turret's distance to the HIVE.
 *   3. Otherwise                            -> LAUNCHER_TARGET_VELOCITY, one fixed speed (1250 on the orange bot).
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
    public static int LAUNCHER_TARGET_VELOCITY = 1250;   // the starter bot's speeds
    public static int LAUNCHER_MIN_VELOCITY = 1200;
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
    // From the simulator (lab hiveShotTable, shooting straight at the CELL, -Plab.shotBearing=-90), with the
    // HIVE opening at 32 in: the height that makes the simulator agree with the real robot (1150 from 54 in
    // scored about 1 in 3 in Dec 2026). Each speed is the middle of the range that scores. The 45° launch
    // angle and the 32 in are still to be measured on the real robot and HIVE.
    // To replace a row with a real one:
    //   1. Drive until telemetry's "Hive distance (in)" reads about that row's distance.
    //   2. In FTC Dashboard, change that row's speed until shots score, then try a bit above and below.
    //   3. Type the middle of the speeds that scored back into this file and commit it (a T commit).
    // ---------------------------------------------------------------------------------------------
    public static boolean USE_DISTANCE_TABLE = true;   // Y on gamepad 1 flips it in TeleOp
    public static double TABLE_1_IN = 42,  TABLE_1_SPEED = 1095;   // scores 1090-1100
    public static double TABLE_2_IN = 60,  TABLE_2_SPEED = 1155;   // 1130-1180 (the autos shoot from 54-56 in)
    public static double TABLE_3_IN = 72,  TABLE_3_SPEED = 1218;   // 1190-1245
    public static double TABLE_4_IN = 96,  TABLE_4_SPEED = 1348;   // 1320-1375
    public static double TABLE_5_IN = 120, TABLE_5_SPEED = 1473;   // 1445-1500
    public static double TABLE_6_IN = 132, TABLE_6_SPEED = 1535;   // 1510-1560
    // The ready window with the table on: the feeder runs only within this many ticks/s of the target,
    // above or below. Narrower = more consistent shots but more waiting. Tune it with real shots too.
    // The simulator's scoring ranges are only about ±15 to ±30 around each speed (narrowest up close), so 20.
    // At ±35 the feeder fired up to 1190 from 55 in, where above about 1170 flies over the CELL.
    public static double TABLE_SPEED_TOLERANCE = 20;
    // Closer than this, nothing can score: a ball launched at 45° is still rising as it passes the CELL's
    // opening, so it flies over at any speed (the simulator: nothing under about 39 in). With the table on,
    // the launcher is not READY this close, and telemetry says TOO CLOSE: back up.
    public static double MIN_SHOT_DISTANCE_IN = 40;

    // Where the distance comes from. Robot.java hands in the turret's getDistanceToHive (see aimWith).
    // null means nobody did: then the table is never used.
    private DoubleSupplier distanceToHive = null;


    private boolean on = false;
    private Launcher.Mode mode = Launcher.Mode.OFF;

    private final Telemetry telemetry;

    public Launcher(Robot robot){

        launcher = robot.hardwareMap.get(DcMotorEx.class, "launcher");   // port 2
        // From the starter bot: hold a speed using the encoder (needs the launcher's encoder cable plugged in
        // next to the motor's port), with its tuned PIDF numbers. F does most of the work: power per speed.
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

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
     * The table's speed for a distance. Example with rows 3 and 4: 84 in is halfway from row 3 (72 in, 1218)
     * to row 4 (96 in, 1348), so the speed is halfway too: 1218 + 0.5 × (1348 - 1218) = 1283.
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

    /** With the table on: far enough from the HIVE to score at all (see MIN_SHOT_DISTANCE_IN). */
    public boolean inRange() {
        return !usingTable() || distanceToHive.getAsDouble() >= MIN_SHOT_DISTANCE_IN;
    }

    /**
     * Ready to shoot: far enough away, and the speed is inside the window.
     * TeleOp's feeder and the autos' feedWhileReady wait for this.
     */
    public boolean atTargetVelocity(){
        double velocity = getVelocity();
        return inRange() && velocity >= getMinVelocity() && velocity <= getMaxVelocity();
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
     * Telemetry reads like "Launcher (ticks/s)  TABLE 1240 of 1283  WAIT":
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
                    !inRange() ? "TOO CLOSE" : atTargetVelocity() ? "READY" : "WAIT");
            // Plain numbers, so FTC Dashboard's Graph view can plot them (it can't plot the line above).
            // Graph "launcher speed" against "launcher target" to see the dip after each shot and how fast it recovers.
            telemetry.addData("launcher speed", getVelocity());
            telemetry.addData("launcher target", getTargetVelocity());
            if (distanceToHive != null) telemetry.addData("launcher distance in", distanceToHive.getAsDouble());

        });
    }
}
