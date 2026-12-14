package org.firstinspires.ftc.teamcode.opmodes.autonomous.paths;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

public class RedAllianceFlowerSidePath1 {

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

    private Robot robot = null;
    private Telemetry telemetry = null;
    public RedAllianceFlowerSidePath1(Robot robot, Telemetry telemetry){

        this.robot = robot;
        this.telemetry = telemetry;

    }


    public Pose startPose() { return start; }

    public void init(){
        robot.drivetrain.setPose(start);
        robot.drivetrain.update();

        // Auto speeds off: the launcher picks its speed from the distance table (see Launcher). Uncommenting
        // setAutoVelocity() would override the table with LAUNCHER_AUTO_TARGET_VELOCITY.

        // robot.launcher.setAutoVelocity();

        robot.launcher.on().schedule();
        //make sure pusher is up
        robot.pusher.pusherUp().schedule();

        schedule(autoRoutine());
    }

    public Command autoRoutine() {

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

                robot.launcher.off(),
                robot.feeder.off(),
                robot.pusher.pusherDown(),
                //path 2
                robot.drivetrain.followPath(path2()),
                robot.drivetrain.followPath(path3()),
                robot.drivetrain.followPath(path4()),

                instant(() -> {
                    org.firstinspires.ftc.teamcode.globals.Path.getInstance().setFinalAutoPose(robot.drivetrain.follower.pose());
                })



        );
    }

    private Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    private Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);}

    private Path path3() {
        return Paths.line(point3Start,point3).linear(point3Start,point3);
    }
    private Path path4(){
        return Paths.line(point4Start,point4).linear(point4Start,point4);
    }

}
