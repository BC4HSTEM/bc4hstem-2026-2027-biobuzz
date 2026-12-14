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
        robot.launcher.aimWith(robot.turret::getDistanceToHive); // launcher speed from the distance table

        if (Path.getInstance().getFinalAutoPose() != null){
            robot.drivetrain.follower.setPose(Path.getInstance().getFinalAutoPose());
        }
        else{

            robot.drivetrain.follower.setPose(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED ? Path.getInstance().getRedStartPose() : Path.getInstance().getBlueStartPose());
        }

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

        if(gamepad1.yWasPressed()){
            Launcher.USE_DISTANCE_TABLE = !Launcher.USE_DISTANCE_TABLE; // table speed <-> fixed speed
        }

        telemetry.addData("Intake Velocity", "in the loop");
        telemetry.update();


    }
}
