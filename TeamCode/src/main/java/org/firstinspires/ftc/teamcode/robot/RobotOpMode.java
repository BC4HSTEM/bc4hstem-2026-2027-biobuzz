package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.globals.Path;

import static com.pedropathing.ivy.Scheduler.schedule;

public abstract class RobotOpMode extends OpMode {
    protected Robot robot;

    @Override
    public void init() {
        // An auto starting: forget the last run's end pose, so TeleOp can't pick up a stale one.
        if (isAuto()) Path.getInstance().clearFinalAutoPose();

        Scheduler.reset();
        robot = new Robot(this);

        // Each mechanism's periodic() is a command that runs every loop until the OpMode stops.
        // The turret runs after the launcher; the launcher reads the turret's distance from the loop
        // before, which is 20 ms or so old: close enough. The camera runs before the turret, so the turret
        // aims with this loop's sighting.
        schedule(
                robot.drivetrain.periodic(),
                robot.intake.periodic(),
                robot.feeder.periodic(),
                robot.pusher.periodic(),
                robot.launcher.periodic(),
                robot.camera.periodic(),
                robot.turret.periodic()
        );
    }

    @Override
    public void init_loop() {
        Scheduler.execute();
    }

    @Override
    public void loop() {
        Scheduler.execute();
        robot.telemetry.update();
    }

    /**
     * Runs when the OpMode ends, whether its steps finished, the 30 seconds ran out or a driver pressed STOP.
     * For an auto, save where the robot is, so TeleOp starts from there (see TeleOp1.init).
     */
    @Override
    public void stop() {
        if (isAuto() && robot != null) {
            Path.getInstance().setFinalAutoPose(robot.drivetrain.follower.pose());
        }
        // Let go of the webcam, so the next OpMode can open it.
        if (robot != null) robot.camera.close();
    }

    /** True for OpModes marked @Autonomous (every auto), false for TeleOps. */
    protected boolean isAuto() {
        return getClass().isAnnotationPresent(Autonomous.class);
    }
}
