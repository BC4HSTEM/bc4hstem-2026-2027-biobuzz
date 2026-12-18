package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.globals.Path;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

/**
 * The orange bot's TeleOp: the starter bot's controls (BioBuzzStarterbotTeleop) in the mechanisms architecture.
 *
 *   left stick up/down   drive forward / back
 *   left bumper          drive slow mode scales speed
 *   right stick sideways turn
 *   right trigger        intake in      left trigger  intake out   (Intake reads these itself)
 *   hold right bumper    spin the launcher up; once it is fast enough AND the robot has stopped,
 *                        the feeder feeds POLLEN in. Let go to stop both.
 *
 * Where the starter bot did everything inside loop(), here each part is a mechanism with its own
 * periodic() (scheduled in RobotOpMode). loop() only turns driver buttons into what the mechanisms should do.
 */
@TeleOp(name = "Orange: TeleOp")
public class OrangeTeleOp extends RobotOpMode {

    @Override
    public void init() {
        super.init();
        // Start where an auto left the robot (saved by RobotOpMode.stop), or at our alliance's start pose.
        // In the simulator this also places the robot there (see TankIMULocalizer.setPose).
        if (Path.getInstance().getFinalAutoPose() != null) {
            robot.drivetrain.setPose(Path.getInstance().getFinalAutoPose());
            robot.telemetry.addData("Start pose", "from auto: %s", Path.getInstance().getFinalAutoPose());
        } else {
            boolean red = Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED;
            robot.drivetrain.setPose(red ? Path.getInstance().getRedStartPose() : Path.getInstance().getBlueStartPose());
            robot.telemetry.addData("Start pose", "no auto ran: %s alliance start", Alliance.getInstance().getAllianceTeam());
        }
        robot.telemetry.update();
    }

    @Override
    public void loop() {
        super.loop();

        // Arcade drive. The starter bot used rotate = right_stick_x with "left = forward + rotate", so
        // pushing right turned right. Pedro counts a left turn as positive, so the sign flips here.
        robot.drivetrain.arcadeDrive(-gamepad1.left_stick_y, -gamepad1.right_stick_x, gamepad1.left_bumper);

        // Launcher: on while the right bumper is held (the starter bot's way).
        boolean shooting = gamepad1.right_bumper;
        if (shooting) robot.launcher.on().schedule();
        else robot.launcher.off().schedule();

        // Feed only while holding the bumper, the launcher is up to speed, and the robot has stopped:
        // a ball leaves with the robot's own speed added, so shooting on the move sends it long or short.
        if (shooting && robot.launcher.atTargetVelocity() && robot.drivetrain.isStill()) {
            robot.feeder.on().schedule();
        } else {
            robot.feeder.off().schedule();
        }

        robot.telemetry.addData("Pose", robot.drivetrain.pose());
    }
}
