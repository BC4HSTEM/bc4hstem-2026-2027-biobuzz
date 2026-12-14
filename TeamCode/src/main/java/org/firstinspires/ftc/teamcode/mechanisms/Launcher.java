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

@Config
public class Launcher {

    enum Mode {
        ON,
        OFF
    }
    private DcMotorEx launcher = null;

    public static int LAUNCHER_TARGET_VELOCITY = 1150;
    public static int LAUNCHER_MIN_VELOCITY = 1100;
    public static int LAUNCHER_AUTO_TARGET_VELOCITY = 3200;
    public static int LAUNCHER_AUTO_MIN_VELOCITY = 3150;
    // false = TeleOp speeds, true = auto speeds (see setAutoVelocity). The speeds are read from the
    // constants every loop, so changing them in FTC Dashboard takes effect right away.
    private boolean useAutoVelocity = false;

    // Speed from the distance to the HIVE. Each row: distance in inches (as the turret reports it) and
    // launcher ticks/s. Between rows the speed is blended; past the ends it stays at the end row.
    // SEED VALUES from the simulator (lab hiveShotTable, 45° launch and a 50 in opening are guesses).
    // Replace each row with real shots: stand where telemetry says that distance, find the speed that
    // scores, and type it here or in FTC Dashboard. Y on gamepad 1 switches the table off and on.
    public static boolean USE_DISTANCE_TABLE = true;
    public static double TABLE_1_IN = 72,  TABLE_1_SPEED = 1550;
    public static double TABLE_2_IN = 84,  TABLE_2_SPEED = 1568;
    public static double TABLE_3_IN = 96,  TABLE_3_SPEED = 1600;
    public static double TABLE_4_IN = 108, TABLE_4_SPEED = 1650;
    public static double TABLE_5_IN = 120, TABLE_5_SPEED = 1703;
    public static double TABLE_6_IN = 132, TABLE_6_SPEED = 1760;
    // With the table on, the feeder may run once the launcher is within this many ticks/s of its target.
    public static double TABLE_SPEED_TOLERANCE = 50;

    // Where the distance comes from (the turret, in TeleOp). null = no table, fixed speed.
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

    public Command on() {
        return instant(() -> mode = Launcher.Mode.ON).requiring(launcher);
    }

    public Command off() {
        return instant(() -> mode = Launcher.Mode.OFF).requiring(launcher);
    }

    public Command toggle() {
        return conditional(() -> mode == Launcher.Mode.OFF, on(), off());
    }



    /** Pick the speed from the distance table, using this distance (inches). TeleOp passes the turret's. */
    public void aimWith(DoubleSupplier distanceInches) {
        distanceToHive = distanceInches;
    }

    /** True when the speed comes from the distance table (not in auto speeds, and only once aimWith was called). */
    public boolean usingTable() {
        return USE_DISTANCE_TABLE && !useAutoVelocity && distanceToHive != null;
    }

    /** The table's speed for a distance: blended between the two nearest rows, held at the end rows. */
    public static double speedForDistance(double inches) {
        double[] in = {TABLE_1_IN, TABLE_2_IN, TABLE_3_IN, TABLE_4_IN, TABLE_5_IN, TABLE_6_IN};
        double[] speed = {TABLE_1_SPEED, TABLE_2_SPEED, TABLE_3_SPEED, TABLE_4_SPEED, TABLE_5_SPEED, TABLE_6_SPEED};
        if (inches <= in[0]) return speed[0];
        for (int i = 1; i < in.length; i++) {
            if (inches <= in[i]) {
                double fraction = (inches - in[i - 1]) / (in[i] - in[i - 1]);
                return speed[i - 1] + fraction * (speed[i] - speed[i - 1]);
            }
        }
        return speed[in.length - 1];
    }

    public double getVelocity() {
        return launcher.getVelocity();
    }
    public double getTargetVelocity() {
        if (useAutoVelocity) return LAUNCHER_AUTO_TARGET_VELOCITY;
        if (usingTable()) return speedForDistance(distanceToHive.getAsDouble());
        return LAUNCHER_TARGET_VELOCITY;
    }

    public double getMinVelocity() {
        if (useAutoVelocity) return LAUNCHER_AUTO_MIN_VELOCITY;
        if (usingTable()) return getTargetVelocity() - TABLE_SPEED_TOLERANCE;
        return LAUNCHER_MIN_VELOCITY;
    }

    public boolean atTargetVelocity(){
        return getVelocity() > getMinVelocity();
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

    public Command periodic() {
        return infinite(() -> {
            if (mode == Launcher.Mode.ON) {
                setVelocity(getTargetVelocity());
            } else {
                setVelocity(0);
            }

            telemetry.addData("Launcher (ticks/s)", "%s  %.0f of %.0f",
                    usingTable() ? "TABLE" : "FIXED", getVelocity(), getTargetVelocity());

        });
    }
}
