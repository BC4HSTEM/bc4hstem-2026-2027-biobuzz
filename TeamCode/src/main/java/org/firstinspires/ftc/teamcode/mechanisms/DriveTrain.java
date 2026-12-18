package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.Robot;

import static com.pedropathing.ivy.pedro.PedroCommands.follow;

public class DriveTrain {

    // The orange bot is a two-wheel tank. Its drive motors (backLeft, backRight) live inside Pedro's follower
    // (pedro/Tank, set up in pedro/Constants and pedro/TankConfig).
    public final Follower follower;
    private final Telemetry telemetry;

    public DriveTrain(Robot robot) {
        follower = Constants.create(robot.hardwareMap);

        telemetry = robot.telemetry;
    }

    /**
     * Arcade drive, the way the starter bot drives: forward and back, and turn.
     * forward: -1 (full back) to 1 (full ahead). turn: positive turns left (counter-clockwise), like Pedro.
     * A tank robot can't strafe, so Pedro's sideways power is always 0.
     */
    public void arcadeDrive(double forward, double turn){
        follower.manual(forward, 0, turn);
        update();
    }

    /** Kept so the TeleOp's three-stick call still works. A tank can't strafe, so strafe is ignored. */
    public void mecanumDrive(double forward, double strafe, double turn){
        arcadeDrive(forward, turn);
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
