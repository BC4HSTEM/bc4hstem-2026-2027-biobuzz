package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.*;

/**
 * The orange bot (mentors' copy), built from the starter bot (BioBuzzStarterbotTeleop) in the mechanisms
 * architecture: each part of the robot is its own class in mechanisms/, and every OpMode makes one Robot.
 *
 *   drivetrain  tank: backLeft + backRight, driven through Pedro Pathing (pedro/Tank, pedro/TankIMULocalizer)
 *   intake      "intake" motor + left_intake_servo + right_intake_servo
 *   feeder      "windMill" continuous servo that pushes POLLEN into the launcher
 *   launcher    "launcher" flywheel at a fixed speed
 *
 * The green bot's turret, pusher (gate) and LEDs aren't on the orange bot, so they aren't here.
 */
public class Robot {
    public final HardwareMap hardwareMap;
    public final Telemetry telemetry;
    public final DriveTrain drivetrain;
    public final Intake intake;
    public final Feeder feeder;
    public final Launcher launcher;

    public Robot(OpMode opMode) {
        hardwareMap = opMode.hardwareMap;
        telemetry = new MultipleTelemetry(
                opMode.telemetry,
                FtcDashboard.getInstance().getTelemetry()
        );

        drivetrain = new DriveTrain(this);
        // Right trigger pulls in, left trigger pushes out: one number from -1 to 1, read every loop.
        intake = new Intake(this, () -> opMode.gamepad1.right_trigger - opMode.gamepad1.left_trigger);
        launcher = new Launcher(this);
        feeder = new Feeder(this);
        // While the feeder feeds, the intake pushes a little harder to keep POLLEN moving (starter bot trick).
        intake.boostWhile(feeder.isOn());
    }
}
