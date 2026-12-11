package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;

@Autonomous

public class RedAutoPark1 extends RobotOpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(79.6007, 9.2531, 90);
    private final Pose path1 = poseFactory.of(79.183,32.0317,90);
    private final Pose point2Start = poseFactory.of(79.183,32.0317,39);
    private final Pose point2 = poseFactory.of(125.07,24.5369,170);


    public static double shotsWaitTime = 4000; //ms

    public Command autoRoutine() {

        return sequential(

                //path1
                robot.drivetrain.followPath(path1()),

                //path 2
                robot.drivetrain.followPath(path2()),
                instant(() -> {
                    org.firstinspires.ftc.teamcode.globals.Path.getInstance().setFinalAutoPose(robot.drivetrain.follower.pose());


                })

        );
    }

    @Override
    public void init() {
        super.init();

        robot.drivetrain.setPose(start);
        robot.drivetrain.update();

    }

    @Override
    public void start() {
        Scheduler.execute();

        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        robot.drivetrain.update();
        Scheduler.execute();

        telemetry.addData("x", robot.drivetrain.pose().x());
        telemetry.addData("y", robot.drivetrain.pose().y());
        telemetry.addData("heading", robot.drivetrain.pose().heading());

        if (robot.drivetrain.currentPath() != null) {
            telemetry.addData("Current path distance remaining", robot.drivetrain.distanceToEndpoint());
            telemetry.addData("Path number", robot.drivetrain.pathIndex());
        }

        telemetry.update();
    }

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);}


}
