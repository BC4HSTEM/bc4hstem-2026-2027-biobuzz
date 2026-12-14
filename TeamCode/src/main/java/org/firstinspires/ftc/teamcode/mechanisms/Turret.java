package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * The turret: one motor ("turretMotor") that turns the launcher to face our alliance's HIVE, all match long.
 *
 * Every loop, periodic() does the same steps (walk through them in order; step 2b picks the CELL):
 *   1. Where is the robot? Pedro's follower knows its pose: x, y in inches and its heading.
 *   2. Where is the turret? The pivot sits TURRET_OFFSET_X/Y from the robot's center, turned with the robot.
 *   3. Which way is the HIVE, and how far? deltaX, deltaY from the turret to the HIVE; hypot gives the distance.
 *   4. What angle should the turret be at? The HIVE's direction minus the robot's heading, kept inside the stops.
 *   5. Drive the motor toward that angle with a PD controller (P: push by how far off, D: brake by how fast it closes).
 *
 * The distance from step 3 is shared with the launcher (getDistanceToHive), which picks its speed from it.
 */
public class Turret {

    private DcMotorEx turretMotor = null;

    // =========================================================================
    // [CHANGE 1] TURRET ROTATION MOTOR SPECS (Update once you pick your motor)
    // goBILDA ticks/rev: 1150 RPM=145.1 | 435 RPM=384.5 | 312 RPM=537.7 | 223 RPM=751.8
    // =========================================================================
    private static final double MOTOR_TICKS_PER_REV = 537.7;
    private static final double TURRET_GEAR_RATIO = 4.0;
    private static final double TICKS_PER_DEGREE = (MOTOR_TICKS_PER_REV * TURRET_GEAR_RATIO) / 360.0;

    // [CHANGE 2] Mechanical rotation limits so wires don't twist/snap
    private static final double MIN_ANGLE_DEG = -135.0;
    private static final double MAX_ANGLE_DEG = 135.0;

    // [CHANGE 3] Turret pivot offset from robot center (inches: +X forward, +Y left)
    private static final double TURRET_OFFSET_X = -3.5;
    private static final double TURRET_OFFSET_Y = 0.0;

    // =========================================================================
    // [CHANGE 4] TARGETS: the centers of each HIVE's two CELLS, in Pedro inches (the same coordinates as the
    // robot's pose and the simulator). From field/field.json: the HIVE's pivot, plus and minus half the CELL
    // spacing (27.2 / 2 = 13.6 in) along y.
    //   red:  pivot (59.2, 75.0) -> lower CELL (59.2, 61.4), upper CELL (59.2, 88.6). The lower one starts UP.
    //   blue: pivot (85.0, 69.5) -> lower CELL (85.0, 55.9), upper CELL (85.0, 83.1). The upper one starts UP.
    // A TIP swaps which CELL is UP. The turret aims at whichever of our CELLS is nearer: we only ever shoot
    // from the UP CELL's side, so the nearer one is the one we can score in.
    // If the HIVEs move in field/field.json, change these to match.
    // =========================================================================
    private static final double RED_HIVE_X = 59.2;
    private static final double RED_LOWER_CELL_Y = 61.4;
    private static final double RED_UPPER_CELL_Y = 88.6;

    private static final double BLUE_HIVE_X = 85.0;
    private static final double BLUE_LOWER_CELL_Y = 55.9;
    private static final double BLUE_UPPER_CELL_Y = 83.1;




    private double targetX = RED_HIVE_X;
    private double targetY = RED_LOWER_CELL_Y;
    private boolean isRedAlliance = true;
    private boolean loadedFromAuto = false;

    // =========================================================================
    // [CHANGE 6] TURRET ROTATION PD GAINS
    // =========================================================================
    private static final double TURRET_kP = 0.025;
    private static final double TURRET_kD = 0.001;
    private double lastTurretError = 0.0;

    private DriveTrain driveTrain = null;
    private final Telemetry telemetry;

    // Updated every loop by periodic(): how far the turret pivot is from the hive target, in inches.
    // The launcher reads it to pick its speed from the distance table. Kept in a field (not a local
    // variable inside periodic) so getDistanceToHive() can hand it out between loops.
    private double distanceInches = 0.0;

    public Turret (Robot robot){

        driveTrain = robot.drivetrain;
        telemetry = robot.telemetry;
        // Which HIVE to aim at is picked every loop in periodic(), not here: Auto Gamepad and Select Path By Name
        // choose the alliance during INIT, after this constructor has already run.

        // [CHANGE 8] Verify device names ("turretMotor", "shooterMotor") match Driver Hub config
        turretMotor = robot.hardwareMap.get(DcMotorEx.class, "turretMotor");
        turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


    }

    /**
     * How far the turret is from the hive it aims at, in inches, as of the last loop.
     * TeleOp passes this method to the launcher: robot.launcher.aimWith(robot.turret::getDistanceToHive).
     */
    public double getDistanceToHive() {
        return distanceInches;
    }

    // Keeps an angle between -180° and +180° (in radians: -PI to PI), so the turret never turns the long way round.
    private double angleWrap(double radians) {
        while (radians > Math.PI) radians -= 2.0 * Math.PI;
        while (radians < -Math.PI) radians += 2.0 * Math.PI;
        return radians;
    }


    public Command periodic() {
        return infinite(() -> {
            // Step 1: the robot's pose from Pedro (inches; heading in radians, 0 = facing +x).
            Pose robotPose = driveTrain.follower.pose();
            double robotX = robotPose.x();
            double robotY = robotPose.y();
            double robotHeadingRad = robotPose.heading();

            // Step 2: rotate the pivot's offset by the robot's heading, then add it to the robot's position.
            double turretFieldX = robotX + (TURRET_OFFSET_X * Math.cos(robotHeadingRad))
                    - (TURRET_OFFSET_Y * Math.sin(robotHeadingRad));
            double turretFieldY = robotY + (TURRET_OFFSET_X * Math.sin(robotHeadingRad))
                    + (TURRET_OFFSET_Y * Math.cos(robotHeadingRad));

            // Step 2b: which CELL to aim at. Our alliance's HIVE (read every loop, so a choice made during INIT
            // takes effect), and of its two CELLS the one nearer the turret: the CELLS sit one above the other
            // in y, so that is the lower CELL when the turret is below the HIVE's pivot, else the upper one.
            boolean red = Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED;
            double lowerY = red ? RED_LOWER_CELL_Y : BLUE_LOWER_CELL_Y;
            double upperY = red ? RED_UPPER_CELL_Y : BLUE_UPPER_CELL_Y;
            targetX = red ? RED_HIVE_X : BLUE_HIVE_X;
            targetY = turretFieldY < (lowerY + upperY) / 2 ? lowerY : upperY;

            // Step 3: the arrow from the turret to the HIVE. Its length (Pythagoras: hypot) is the distance.
            double deltaX = targetX - turretFieldX;
            double deltaY = targetY - turretFieldY;
            distanceInches = Math.hypot(deltaX, deltaY);

            // Step 4: atan2 gives the arrow's direction on the field; minus the heading gives it from the robot's
            // front. Range.clip keeps it inside the stops so the wires don't wrap.
            double fieldAngleRad = Math.atan2(deltaY, deltaX);
            double robotRelativeAngleRad = angleWrap(fieldAngleRad - robotHeadingRad);
            double targetTurretDeg = Range.clip(Math.toDegrees(robotRelativeAngleRad), MIN_ANGLE_DEG, MAX_ANGLE_DEG);

            // Step 5: PD control. error = how far off we are; derivative = how much that changed since last loop.
            // Power = kP × error + kD × derivative, capped at 0.8 so the turret can't slam into its stops.
            double currentTurretDeg = turretMotor.getCurrentPosition() / TICKS_PER_DEGREE;
            double error = targetTurretDeg - currentTurretDeg;
            double derivative = error - lastTurretError;
            lastTurretError = error;

            double turretPower = Range.clip((error * TURRET_kP) + (derivative * TURRET_kD), -0.8, 0.8);
            turretMotor.setPower(turretPower);

            // Shown on the Driver Hub and in FTC Dashboard: use it to stand at each distance-table row.
            telemetry.addData("Hive distance (in)", "%.1f", distanceInches);
            telemetry.addData("Aiming at", "%s HIVE, %s CELL", red ? "red" : "blue", targetY == lowerY ? "lower" : "upper");

            /*double targetShooterVelocity = getInterpolatedVelocity(distanceInches);
            double currentShooterVelocity = shooterMotor.getVelocity();
            boolean isFlywheelReady = false;*/





        });
    }






}
