package org.firstinspires.ftc.teamcode.opmodes.autonomous;


import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.acmerobotics.dashboard.FtcDashboard;
//import com.acmerobotics.roadrunner.geometry.Pose2d;
//import com.acmerobotics.roadrunner.geometry.Vector2d;
/*import com.arcrobotics.ftclib.command.CommandOpMode;
import com.arcrobotics.ftclib.command.CommandScheduler;
import com.arcrobotics.ftclib.command.InstantCommand;
import com.arcrobotics.ftclib.command.SequentialCommandGroup;
import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;*/
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.globals.Alliance;

import org.firstinspires.ftc.teamcode.globals.Path;
//import org.firstinspires.ftc.teamcode.globals.Positions;
import org.firstinspires.ftc.teamcode.globals.Side;
//import org.firstinspires.ftc.teamcode.mechanisms.leds.CreateLEDMechanism;
//import org.firstinspires.ftc.teamcode.mechanisms.position_identifier.CreatePositionIdentifierMechanism;

//import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.BlueAllianceStageSidePath1;
//import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.BlueAllianceNonStageSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.RedAllianceFlowerSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.BlueAllianceFlowerSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.RedAllianceNonFlowerSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.BlueAllianceNonFlowerSidePath1;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;


@Autonomous(name="Auto Gamepad", group="Competition")
public class AutonomousGamePad extends RobotOpMode {

    @Override
    public void init() {
        super.init();
        FtcDashboard dashboard = FtcDashboard.getInstance();
        showOptions();
        placeRobotAtStart();


    }

    @Override
    public void init_loop() {


        configureAllianceButtons();
        configureSelectSideButtons();
        configureSelectPathButtons();


    }


    @Override
    public void start() {
        telemetry.addLine("Path Executing.....");
        telemetry.update();
        executePath();

    }

    @Override
    public void loop() {
        super.loop();

        telemetry.addData("x", robot.drivetrain.pose().x());
        telemetry.addData("y", robot.drivetrain.pose().y());
        telemetry.addData("heading", robot.drivetrain.pose().heading());

        if (robot.drivetrain.currentPath() != null) {
            telemetry.addData("Current path distance remaining", robot.drivetrain.distanceToEndpoint());
            telemetry.addData("Path number", robot.drivetrain.pathIndex());
        }

        telemetry.update();
    }


    private void configureAllianceButtons(){

        if(gamepad1.xWasPressed()){
            Alliance.getInstance().setAllianceTeam(Alliance.AllianceTeam.BLUE);
            robot.leds.showAlliance(); // the Blinkin turns blue, so everyone can see the choice
            showSelection();

        }

        if(gamepad1.bWasPressed()){
            Alliance.getInstance().setAllianceTeam(Alliance.AllianceTeam.RED);
            robot.leds.showAlliance(); // the Blinkin turns red
            showSelection();
        }

    }

    private void configureSelectSideButtons(){

        if(gamepad1.yWasPressed()){
            Side.getInstance().setPositionSide(Side.PositionSide.FLOWER_SIDE);
            showSelection();
        }

        if(gamepad1.aWasPressed()){
            Side.getInstance().setPositionSide(Side.PositionSide.NON_FLOWER_SIDE);
            showSelection();
        }
        //op.getGamepadButton(GamepadKeys.Button.Y).whenPressed(yBind).whenReleased(yBind::cancel);

        //op.getGamepadButton(GamepadKeys.Button.A).whenPressed(aBind).whenReleased(aBind::cancel);


    }

    private void configureSelectPathButtons(){


        if(gamepad1.dpadUpWasPressed()){
            Path.getInstance().setSelectedPathToFollow(Path.PositionToFollow.PATH_1);
            showSelection();
        }

        if(gamepad1.dpadRightWasPressed()){
            Path.getInstance().setSelectedPathToFollow(Path.PositionToFollow.PATH_2);
            showSelection();
        }

        if(gamepad1.dpadDownWasPressed()){
            Path.getInstance().setSelectedPathToFollow(Path.PositionToFollow.PATH_3);
            showSelection();
        }

        if(gamepad1.dpadLeftWasPressed()){
            Path.getInstance().setSelectedPathToFollow(Path.PositionToFollow.PATH_4);
            showSelection();
        }
    }

    private void placeRobotAtStart() {
        boolean red = Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED;
        boolean flower = Side.getInstance().getPositionSide() == Side.PositionSide.FLOWER_SIDE;
        Pose start;
        if (red && flower)      start = new RedAllianceFlowerSidePath1(robot, telemetry).startPose();
        else if (red)           start = new RedAllianceNonFlowerSidePath1(robot, telemetry).startPose();
        else if (flower)        start = new BlueAllianceFlowerSidePath1(robot, telemetry).startPose();
        else                    start = new BlueAllianceNonFlowerSidePath1(robot, telemetry).startPose();
        robot.drivetrain.setPose(start);
    }

    private void executePath(){


        telemetry.clearAll();
        telemetry.addData("Selections Complete", String.format("Alliance: %s - Side: %s - Path: %s",
                Alliance.getInstance().getAllianceTeam().toString(),
                Side.getInstance().getPositionSide().toString(),
                Path.getInstance().getSelectedPathToFollow()));



        if (Path.getInstance().getSelectedPathToFollow() == Path.PositionToFollow.PATH_1) {

            if (Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.BLUE && Side.getInstance().getPositionSide() == Side.PositionSide.FLOWER_SIDE) {

                BlueAllianceFlowerSidePath1 bfPath1 = new BlueAllianceFlowerSidePath1(robot, telemetry);
                bfPath1.init();
            } else if(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED && Side.getInstance().getPositionSide() == Side.PositionSide.FLOWER_SIDE){

                RedAllianceFlowerSidePath1 rfPath1 = new RedAllianceFlowerSidePath1(robot, telemetry);
                rfPath1.init();
            }
            else if(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.BLUE && Side.getInstance().getPositionSide() == Side.PositionSide.NON_FLOWER_SIDE){
                BlueAllianceNonFlowerSidePath1 bnfPath1 = new BlueAllianceNonFlowerSidePath1(robot, telemetry);
                bnfPath1.init();
            }
            else if(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED && Side.getInstance().getPositionSide() == Side.PositionSide.NON_FLOWER_SIDE){
                RedAllianceNonFlowerSidePath1 rnfPath1 = new RedAllianceNonFlowerSidePath1 (robot, telemetry);
                rnfPath1.init();
            }
        }

        if (Path.getInstance().getSelectedPathToFollow() == Path.PositionToFollow.PATH_2) {
            Path.getInstance().setSelectedPathToFollow(Path.PositionToFollow.PATH_2);
            if (Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.BLUE && Side.getInstance().getPositionSide() == Side.PositionSide.FLOWER_SIDE) {
                //BlueAllianceStageSidePath2 bsPath2 = new BlueAllianceStageSidePath2(hardwareMap, selectedStartPos, telemetry);
                //bsPath2.createPath();
                //bsPath2.execute(this);

            } else if(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED && Side.getInstance().getPositionSide() == Side.PositionSide.FLOWER_SIDE){

                //RedAllianceStageSidePath2 rsPath2 = new RedAllianceStageSidePath2(hardwareMap, selectedStartPos, telemetry);
                //rsPath2.createPath();
                //rsPath2.execute(this);
            }
            else if(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.BLUE && Side.getInstance().getPositionSide() == Side.PositionSide.NON_FLOWER_SIDE){
                //BlueAllianceNonStageSidePath2 bnsPath2 = new BlueAllianceNonStageSidePath2(hardwareMap, selectedStartPos, telemetry);
                //bnsPath2.createPath();
                //bnsPath2.execute(this);
            }
            else if(Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED && Side.getInstance().getPositionSide() == Side.PositionSide.NON_FLOWER_SIDE){
                //RedAllianceNonStageSidePath2 rnsPath2 = new RedAllianceNonStageSidePath2 (hardwareMap, selectedStartPos, telemetry);
                //rnsPath2.createPath();
                //rnsPath2.execute(this);
            }
        }

        if (Path.getInstance().getSelectedPathToFollow() == Path.PositionToFollow.PATH_3) {}

        if (Path.getInstance().getSelectedPathToFollow() == Path.PositionToFollow.PATH_4) {}
    }

    private void showOptions(){

        telemetry.addLine("Press (X) for BLUE Alliance, (B) for RED Alliance");
        telemetry.addLine("Press (Y) for FLOWER Side, (A) for NON FLOWER Side");
        telemetry.addLine("Press (^) for Path 1");
        telemetry.addLine("Press (>) for Path 2");
        telemetry.addLine("Press (v) for Path 3");
        telemetry.addLine("Press (<) for Path 4");

    }

    private void showSelection(){
        showOptions();
        placeRobotAtStart();

        telemetry.addData("Selections ", String.format("Alliance: %s - Side: %s - Path: %s",
                Alliance.getInstance().getAllianceTeam().toString(),
                Side.getInstance().getPositionSide().toString(),
                Path.getInstance().getSelectedPathToFollow()));

        telemetry.update();

    }

}