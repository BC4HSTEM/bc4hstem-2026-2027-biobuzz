package org.firstinspires.ftc.teamcode.opmodes.autonomous.paths;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

public class BlueAllianceNonFlowerSidePath1 {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(79.6007, 9.2531, -270);
    private final Pose path1 = poseFactory.of(79.183,32.0317,-270);
    private final Pose point2Start = poseFactory.of(79.183,32.0317,39);
    private final Pose point2 = poseFactory.of(125.07,24.5369,170);

    private Robot robot = null;
    private Telemetry telemetry = null;
    public BlueAllianceNonFlowerSidePath1(Robot robot, Telemetry telemetry){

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

                //path 2
                robot.drivetrain.followPath(path2()),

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

}
