package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.globals.Path;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

@TeleOp(name="Pedro: Command")
@Config
public class TeleOp1 extends RobotOpMode {


    @Override
    public void init() {
        super.init();

        // Start where the auto left the robot, or at our alliance's start pose if no auto ran since the app started.
        // Telemetry says which, so the drivers can check before START.
        if(Path.getInstance().getFinalAutoPose()!= null){
            robot.drivetrain.follower.setPose(Path.getInstance().getFinalAutoPose());
            robot.telemetry.addData("Start pose", "from auto: %s", Path.getInstance().getFinalAutoPose());
        }
        else{
            robot.drivetrain.follower.setPose(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED ? Path.getInstance().getRedStartPose(): Path.getInstance().getBlueStartPose() );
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

        if(robot.launcher.atTargetVelocity()){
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


        telemetry.addData("Intake Velocity", "in the loop");
        telemetry.update();


    }
}
