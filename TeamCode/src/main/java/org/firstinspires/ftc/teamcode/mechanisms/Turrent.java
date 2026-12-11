package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.robot.Robot;

public class Turrent {
    private DcMotorEx turretMotor;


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
    // [CHANGE 4] SHIFTED TARGET COORDINATES ((0,0) AT LEFT OF RED BOX, 141.5" FIELD)
    // =========================================================================

    private static final double RED_HIVE_X = 70.75;
    private static final double RED_HIVE_Y = 56.0;

    private static final double BLUE_HIVE_X = 70.75;
    private static final double BLUE_HIVE_Y = 85.5;

    // [CHANGE 5] Fallback start poses if TeleOp runs without Auto first


    private double targetX = RED_HIVE_X;
    private double targetY = RED_HIVE_Y;
    private boolean isRedAlliance = true;
    private boolean loadedFromAuto = false;

    //
    // =========================================================================
    // [CHANGE 6] TURRET ROTATION PD GAINS
    // =========================================================================
    private static final double TURRET_kP = 0.025;
    private static final double TURRET_kD = 0.001;
    private double lastTurretError = 0.0;
    private DriveTrain driveTrain = null;

    public Turrent(Robot robot){

        driveTrain = robot.drivetrain;
        targetX = Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED ? RED_HIVE_X :BLUE_HIVE_X;
        targetY  = Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED ?RED_HIVE_Y : BLUE_HIVE_Y;

        // [CHANGE 8] Verify device names ("turretMotor", "shooterMotor") match Driver Hub config
        turretMotor = robot.hardwareMap.get(DcMotorEx.class, "turretMotor");
        turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);










    }


    private double angleWrap(double radians) {
        while (radians > Math.PI) radians -= 2.0 * Math.PI;
        while (radians < -Math.PI) radians += 2.0 * Math.PI;
        return radians;
    }

    public Command periodic() {
        return infinite(() -> {

            Pose robotPose = driveTrain.follower.pose();
            double robotX = robotPose.x();
            double robotY = robotPose.y();
            double robotHeadingRad = robotPose.heading();

            double turretFieldX = robotX + (TURRET_OFFSET_X * Math.cos(robotHeadingRad))
                    - (TURRET_OFFSET_Y * Math.sin(robotHeadingRad));
            double turretFieldY = robotY + (TURRET_OFFSET_X * Math.sin(robotHeadingRad))
                    + (TURRET_OFFSET_Y * Math.cos(robotHeadingRad));

            double deltaX = targetX - turretFieldX;
            double deltaY = targetY - turretFieldY;
            double distanceInches = Math.hypot(deltaX, deltaY);

            double fieldAngleRad = Math.atan2(deltaY, deltaX);
            double robotRelativeAngleRad = angleWrap(fieldAngleRad - robotHeadingRad);
            double targetTurretDeg = Range.clip(Math.toDegrees(robotRelativeAngleRad), MIN_ANGLE_DEG, MAX_ANGLE_DEG);

            double currentTurretDeg = turretMotor.getCurrentPosition() / TICKS_PER_DEGREE;
            double error = targetTurretDeg - currentTurretDeg;
            double derivative = error - lastTurretError;
            lastTurretError = error;

            double turretPower = Range.clip((error * TURRET_kP) + (derivative * TURRET_kD), -0.8, 0.8);
            turretMotor.setPower(turretPower);

            /*double targetShooterVelocity = getInterpolatedVelocity(distanceInches);
            double currentShooterVelocity = shooterMotor.getVelocity();
            boolean isFlywheelReady = false;*/






        });
    }






}
