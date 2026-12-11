package org.firstinspires.ftc.teamcode.opmodes.autonomous;


import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.globals.Path;
import org.firstinspires.ftc.teamcode.globals.Side;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.BlueAllianceFlowerSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.BlueAllianceNonFlowerSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.RedAllianceFlowerSidePath1;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.paths.RedAllianceNonFlowerSidePath1;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

import java.util.ArrayList;


@Autonomous(name="Select Path By Name", group="Stage")
public class AutonomousSelectPathByName extends RobotOpMode {

    int curPath = 0;

    ArrayList<String> autoSelections = new ArrayList<>();



    @Override
    public void init() {
        super.init();
        autoSelections.add("Red-Score-Park");
        autoSelections.add("Red-Park");
        autoSelections.add("Blue-Score-Park");
        autoSelections.add("Blue-Park");

        telemetry.setDisplayFormat(Telemetry.DisplayFormat.HTML);

        FtcDashboard dashboard = FtcDashboard.getInstance();
        showOptions();


    }

    @Override
    public void init_loop() {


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


    private void configureSelectPathButtons(){


        if(gamepad1.dpadUpWasPressed()){
            curPath = Math.max(curPath - 1, 0);

        }

        if(gamepad1.dpadDownWasPressed()){
            curPath = (curPath + 1 >= autoSelections.size()) ? autoSelections.size() - 1 : curPath + 1;

        }

        showOptions();

    }

    private void executePath(){


        telemetry.clearAll();
        telemetry.addData("Selection:", autoSelections.get(curPath));



        if(curPath == 0){
            RedAllianceFlowerSidePath1 rfPath1 = new RedAllianceFlowerSidePath1(robot, telemetry);
            rfPath1.init();
        }
        else if(curPath == 1){
            RedAllianceNonFlowerSidePath1 rnfPath1 = new RedAllianceNonFlowerSidePath1 (robot, telemetry);
            rnfPath1.init();
        }
        if(curPath == 2){
            BlueAllianceFlowerSidePath1 bnfPath1 = new BlueAllianceFlowerSidePath1(robot, telemetry);
            bnfPath1.init();
        }
        if(curPath == 3){
            BlueAllianceNonFlowerSidePath1 bnfPath1 = new BlueAllianceNonFlowerSidePath1(robot, telemetry);
            bnfPath1.init();
        }

    }

    private void showOptions() {

        int prevPath = curPath - 1;
        int nextPath = curPath + 1;


        telemetry.addData("Previous Path", prevPath < 0 ? "" : autoSelections.get(prevPath));
        telemetry.addData("Selected Path", "<b>%s</b>",autoSelections.get(curPath));
        telemetry.addData("Next Path", nextPath >= autoSelections.size() ? "" : autoSelections.get(nextPath));


    }

}