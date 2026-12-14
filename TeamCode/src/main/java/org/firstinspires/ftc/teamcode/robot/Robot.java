package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.*;

import java.util.function.DoubleSupplier;

public class Robot {
    public final HardwareMap hardwareMap;
    public final Telemetry telemetry;
    public final DriveTrain drivetrain;
    public final Intake intake;

    public final Feeder feeder;
    public final Pusher pusher;
    public final Launcher launcher;
    public final LEDs leds;
    //public final Blocker blocker;
    public final Turret turret;
    //public final TapeSensor tapeSensor;

    public Robot(OpMode opMode) {
        hardwareMap = opMode.hardwareMap;
        telemetry = new MultipleTelemetry(
                opMode.telemetry,
                FtcDashboard.getInstance().getTelemetry()
        );

        drivetrain = new DriveTrain(this);
        intake = new Intake(this, (() -> opMode.gamepad1.left_trigger), (() -> - opMode.gamepad1.right_trigger));
        pusher = new Pusher(this);
        launcher = new Launcher(this);
        // The turret must come after the drivetrain: its constructor keeps robot.drivetrain to read the pose.
        turret = new Turret(this);
        // Every OpMode (TeleOp and the autos) picks the launcher speed from the distance table, using the
        // turret's distance to the HIVE. "::" passes the method, so the launcher asks for the latest distance each loop.
        launcher.aimWith(turret::getDistanceToHive);
        //blocker = new Blocker(this);
        feeder = new Feeder(this);
        leds = new LEDs(this); // the Blinkin; the robot still runs if "leds" isn't in the configuration
        //tapeSensor = new TapeSensor(this);
    }

}
