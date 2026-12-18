package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.globals.Path;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

@TeleOp(name="Pedro: Command")
@Config
public class TeleOp1 extends RobotOpMode {


    @Override
    public void init() {
        super.init();
        // The launcher already picks its speed from the turret's distance: Robot.java sets that up for every OpMode.

        // Start where the auto left the robot (saved by RobotOpMode.stop), or at our alliance's start pose
        // if no auto ran since the app started. Telemetry says which, so the drivers can check before START.
        if (Path.getInstance().getFinalAutoPose() != null){
            robot.drivetrain.follower.setPose(Path.getInstance().getFinalAutoPose());
            robot.telemetry.addData("Start pose", "from auto: %s", Path.getInstance().getFinalAutoPose());
        }
        else{

            robot.drivetrain.follower.setPose(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED ? Path.getInstance().getRedStartPose() : Path.getInstance().getBlueStartPose());
            robot.telemetry.addData("Start pose", "no auto ran: %s alliance start", Alliance.getInstance().getAllianceTeam());
        }
        robot.telemetry.update();

    }

    @Override
    public void start(){
        //robot.intake.on().schedule();
    }
    @Override
    public void loop() {
        super.loop();
        
       robot.drivetrain.mecanumDrive(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x

        );


        if (gamepad1.left_trigger != 0) robot.intake.on().schedule();
        if (gamepad1.right_trigger != 0) robot.intake.reverse().schedule();
        if (gamepad1.rightBumperWasPressed()){
            robot.launcher.on().schedule();
        }


        if(gamepad1.bWasPressed()){
            robot.launcher.off().schedule();
        }

        // The feeder only pushes POLLEN in while the launcher is READY: inside the speed window
        // (see Launcher.atTargetVelocity). After each shot the flywheel slows, so the feeder pauses until it recovers.
        // It also waits for the robot to stop (DriveTrain.isStill): a ball carries the robot's own motion,
        // so shooting on the move sends it long or short. The autos wait the same way.
        if(robot.launcher.atTargetVelocity() && robot.drivetrain.isStill()){
            robot.feeder.on().schedule();
        }
        else{
            robot.feeder.off().schedule();
        }


        if(gamepad1.dpadUpWasPressed()){
            robot.pusher.pusherUp().schedule();
        }
        if(gamepad1.dpadDownWasPressed()){
            robot.pusher.pusherDown().schedule();
        }

        // Y switches the launcher between the distance table and the old fixed speed (1150).
        // "!" flips true/false. Telemetry shows TABLE or FIXED. It is static, so FTC Dashboard shows it too.
        if(gamepad1.yWasPressed()){
            Launcher.USE_DISTANCE_TABLE = !Launcher.USE_DISTANCE_TABLE;
        }

        // BACK saves the camera's next picture for the notebook (robot: /sdcard; simulator: Pictures/Partytime lab).
        if(gamepad1.backWasPressed()){
            robot.camera.saveSnapshot("teleop-" + System.currentTimeMillis());
        }

        telemetry.addData("Intake Velocity", "in the loop");
        telemetry.update();


    }
}
