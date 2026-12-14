package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.ivy.Scheduler.schedule;

public abstract class RobotOpMode extends OpMode {
    protected Robot robot;

    @Override
    public void init() {
        Scheduler.reset();
        robot = new Robot(this);

        // Each mechanism's periodic() is a command that runs every loop until the OpMode stops.
        // The turret runs after the launcher; the launcher reads the turret's distance from the loop
        // before, which is 20 ms or so old: close enough.
        schedule(
                robot.drivetrain.periodic(),
                robot.intake.periodic(),
                robot.feeder.periodic(),
                robot.pusher.periodic(),
                robot.launcher.periodic(),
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
}
