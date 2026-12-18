package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.Robot;

import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Config
public class DriveTrain {

    // Below this speed (inches per second) the robot counts as stopped. The autos wait for it before shooting:
    // a ball leaves with the robot's own speed added, so a robot still rolling toward the HIVE overshoots.
    public static double STILL_IN_PER_S = 2.0;
    public static double SLOW_SCALE = 0.4;


    // The orange bot's two drive motors live inside Pedro's follower (pedro/Tank, set up in pedro/Constants).
    public final Follower follower;
    private final Telemetry telemetry;

    public DriveTrain(Robot robot) {
        follower = Constants.create(robot.hardwareMap);

        telemetry = robot.telemetry;
    }

    /**
     * Arcade drive, the way the starter bot drove: one stick drives forward and back, the other turns.
     * forward: -1 (full back) to 1 (full ahead). turn: positive turns left (counter-clockwise), like Pedro.
     * A tank robot can't strafe, so Pedro's sideways power is always 0. Pedro's Tank works out
     * left = forward - turn and right = forward + turn, the starter bot's formula with the turn sign flipped.
     * SLOW mode option added, falls back to full speed.
     */
    public void arcadeDrive(double forward, double turn, boolean slow){
        double scale;
        scale = slow ? SLOW_SCALE : 1.0;
        follower.manual(forward * scale, 0, turn * scale);
        update();
    }

    /** How fast the robot is moving, in inches per second (Pedro's estimate). */
    public double speed() {
        com.pedropathing.math.Velocity v = follower.velocity();
        return Math.hypot(v.vx, v.vy);   // the length of the velocity arrow (Pythagoras again)
    }

    /** True once the robot has (nearly) stopped: slower than STILL_IN_PER_S. */
    public boolean isStill() {
        return speed() < STILL_IN_PER_S;
    }

    public Pose pose() {
        return follower.pose();
    }

    public void setPose(Pose pose) {
        follower.setPose(pose);
    }
    public void update(){ follower.update();}
    public Path currentPath(){ return follower.currentPath(); }
    public double distanceToEndpoint() { return follower.distanceToEndpoint(); }

    public int pathIndex() { return follower.pathIndex(); }

    public void setStartingPose(Pose pose) {
        setPose(pose);
    }

    public void usePreviousStartingPose() {
        //setStartingPose(poseTransfer);
    }


    public CommandBuilder followPath(Path path){
         return follow(follower, path);
    }

    public Command periodic() {
        return infinite(() -> {
            follower.update();

            //telemetry.addData("Current X", follower.pose().x());
            //telemetry.addData("Current Y", follower.pose().y());
            //telemetry.addData("Current Heading", Math.toDegrees(follower.pose().heading()));

        });
    }
}
