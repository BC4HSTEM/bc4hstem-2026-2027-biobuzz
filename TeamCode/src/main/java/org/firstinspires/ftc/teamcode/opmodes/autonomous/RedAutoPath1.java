package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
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
import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.robot.RobotOpMode;
@Autonomous (name = "RedAutoPath1")
public class RedAutoPath1 extends RobotOpMode {


    private final PoseFactory poseFactory = PoseFactory.degrees();

    // The start pose is the robot's CENTER. With its back against the wall the center is half the robot's length
    // from the wall: 9 in for an 18 in robot. (It was y = 3.8, inside the wall: the robot couldn't be there, so
    // every pose after it was 5 in off, the launcher thought the HIVE was 5 in farther than it was, and shot over.)
    // [CHANGE] Measure our robot: y = half its length, front to back.
    private final Pose start = poseFactory.of(58.924, 9.0, 90);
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
                // Wait for the launcher to be READY, then feed for shotsWaitTime, pausing whenever it isn't
                // (after each shot the flywheel slows; a slow ball falls short). See Feeder.feedWhileReady.
                // ...and the robot has stopped: a ball leaves with the robot's speed added, so shooting while
                // still rolling toward the HIVE overshoots (DriveTrain.isStill).
                waitUntil(() -> robot.launcher.atTargetVelocity() && robot.drivetrain.isStill()),
                race(waitMs(shotsWaitTime), robot.feeder.feedWhileReady(
                        () -> robot.launcher.atTargetVelocity() && robot.drivetrain.isStill())), // 4 shots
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
        // This auto is for the red alliance: tell the turret (and TeleOp afterwards) which HIVE is ours.
        Alliance.getInstance().setAllianceTeam(Alliance.AllianceTeam.RED);

        // Auto speeds off: the launcher picks its speed from the distance table (see Launcher). Uncommenting
        // setAutoVelocity() would override the table with LAUNCHER_AUTO_TARGET_VELOCITY.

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
        // RobotOpMode.loop() runs every mechanism (the drivetrain's periodic() updates Pedro's follower, so
        // calling robot.drivetrain.update() here too would update it twice a loop) and sends robot.telemetry
        // to the Driver Hub, FTC Dashboard and Panels. OpMode's own "telemetry" only reaches the Driver Hub.
        robot.telemetry.addData("x", robot.drivetrain.pose().x());
        robot.telemetry.addData("y", robot.drivetrain.pose().y());
        robot.telemetry.addData("heading (deg)", Math.toDegrees(robot.drivetrain.pose().heading()));

        if (robot.drivetrain.currentPath() != null) {
            robot.telemetry.addData("Current path distance remaining", robot.drivetrain.distanceToEndpoint());
            robot.telemetry.addData("Path number", robot.drivetrain.pathIndex());
        }

        super.loop();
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
