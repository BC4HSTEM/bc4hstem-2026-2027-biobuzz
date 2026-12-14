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

public class BlueAllianceFlowerSidePath1 {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86.0753, 133.5225, -90);
    private final Pose path1 = poseFactory.of(85.8664, 122.8841, -90);
    private final Pose point2Start = poseFactory.of(85.8664, 122.8841, -90);
    private final Pose point2 = poseFactory.of(126.189, 81.916, -134.545);
    private final Pose point3Start = poseFactory.of(126.189,81.916,-134.545);
    private final Pose point3 = poseFactory.of(122.4006, 52.7378,-180);

    public static double shotsWaitTime = 4000; //ms

    private Robot robot = null;
    private Telemetry telemetry = null;
    public BlueAllianceFlowerSidePath1(Robot robot, Telemetry telemetry){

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
        // Make sure the pusher is UP: it is the gate in front of the launcher, and DOWN keeps it shut,
        // so the feeder turns but nothing gets out (this said pusherDown until Dec 2026: blue never shot).
        robot.pusher.pusherUp().schedule();

        schedule(autoRoutine());
    }

    public Command autoRoutine() {

        return sequential(

                //path 1


                // Wait for the launcher to be READY, then feed for shotsWaitTime, pausing whenever it isn't
                // (after each shot the flywheel slows; a slow ball falls short). See Feeder.feedWhileReady.
                // ...and the robot has stopped: a ball leaves with the robot's speed added, so shooting while
                // still rolling toward the HIVE overshoots (DriveTrain.isStill).
                waitUntil(() -> robot.launcher.atTargetVelocity() && robot.drivetrain.isStill()),
                race(waitMs(shotsWaitTime), robot.feeder.feedWhileReady(
                        () -> robot.launcher.atTargetVelocity() && robot.drivetrain.isStill())), // 4 shots
                //robot.drivetrain.followPath(path1()),
                robot.launcher.off(),
                robot.feeder.off(),
               // robot.pusher.pusherDown(),
                robot.pusher.pusherUp(),

                // robot.pusher.pusherDown(),
                //path 2
                //robot.drivetrain.followPath(path2()),
                //robot.drivetrain.followPath(path3())

                instant(() -> {
                    org.firstinspires.ftc.teamcode.globals.Path.getInstance().setFinalAutoPose(robot.drivetrain.follower.pose());
                })

        );
    }

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);}


    public Path path3(){
        return Paths.line(point3Start,point3).linear(point3Start,point3);
    }

}
