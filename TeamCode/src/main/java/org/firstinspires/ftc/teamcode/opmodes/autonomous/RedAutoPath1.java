package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;
@Autonomous (name = "RedAutoPath1")
public class RedAutoPath1 extends RobotOpMode {


    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(58.924, 3.8229, 90);
    private final Pose path1 = poseFactory.of(59.924,9.0576,90);
    private final Pose point2Start = poseFactory.of(59.924,9.0576, 90);
    //private final Pose point2Start = poseFactory.of(59.3417, 19.2915, 90);
    private final Pose point2 = poseFactory.of(59.3417, 19.2915, 90);
    private final Pose point3Start = poseFactory.of(59.3417, 19.2915, 90);
    //private final Pose point3Start = poseFactory.of(27.9636, 44., 141.7815);
    private final Pose point3 = poseFactory.of(27.9636,44.,0);
    private final Pose point4Start = poseFactory.of(27.9636,44.,0);
    //private final Pose point4Start = poseFactory.of(22.1011, 86.1452,-6);
    private final Pose point4 = poseFactory.of(22.1011,86.1452,-6);

    public static double shotsWaitTime = 4000; //ms

    public Command autoRoutine() {

        robot.launcher.on().schedule();
        //make sure pusher is up
        robot.pusher.pusherUp().schedule();

        return sequential(



                //path1

                robot.drivetrain.followPath(path1()),
                waitUntil(robot.launcher::atTargetVelocity).then(robot.feeder.on()),
                waitMs(shotsWaitTime), //wait until all 4 shots fired
                robot.drivetrain.followPath(path1()),
                robot.launcher.off(),
                robot.feeder.off(),
                robot.pusher.pusherDown(),
                //path 2
                robot.drivetrain.followPath(path2()),
                robot.drivetrain.followPath(path3()),
                robot.drivetrain.followPath(path4()),
                //might not need this, we already have access to robot object?
                instant(() -> {
                    org.firstinspires.ftc.teamcode.globals.Path.getInstance().setFinalAutoPose(robot.drivetrain.follower.pose());
                })



        );


    }

    @Override
    public void init() {
        super.init();

        // Auto speeds off: autos shoot at TeleOp speed, which works on the field. See Launcher.setAutoVelocity().

        // robot.launcher.setAutoVelocity();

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


    public Path path3() {
        return Paths.line(point3Start,point3).linear(point3Start,point3);
    }
    public Path path4(){
        return Paths.line(point4Start,point4).linear(point4Start,point4);
    }
}
