package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

@Config
public class Launcher {

    enum Mode {
        ON,
        OFF
    }
    private DcMotorEx launcher = null;

    public static int LAUNCHER_TARGET_VELOCITY = 1150;
    public static int LAUNCHER_MIN_VELOCITY = 1100;
    public static int LAUNCHER_AUTO_TARGET_VELOCITY = 3200;
    public static int LAUNCHER_AUTO_MIN_VELOCITY = 3150;
    // false = TeleOp speeds, true = auto speeds (see setAutoVelocity). The speeds are read from the
    // constants every loop, so changing them in FTC Dashboard takes effect right away.
    private boolean useAutoVelocity = false;


    private boolean on = false;
    private Launcher.Mode mode = Launcher.Mode.OFF;

    private final Telemetry telemetry;

    public Launcher(Robot robot){

        launcher = robot.hardwareMap.get(DcMotorEx.class, "launcher");

        telemetry = robot.telemetry;
    }

    public void turnOn() {
        on = true;
    }

    public void turnOff() {
        on = false;
    }

    public Command on() {
        return instant(() -> mode = Launcher.Mode.ON).requiring(launcher);
    }

    public Command off() {
        return instant(() -> mode = Launcher.Mode.OFF).requiring(launcher);
    }

    public Command toggle() {
        return conditional(() -> mode == Launcher.Mode.OFF, on(), off());
    }



    public double getVelocity() {
        return launcher.getVelocity();
    }
    public double getTargetVelocity() {
        return useAutoVelocity ? LAUNCHER_AUTO_TARGET_VELOCITY : LAUNCHER_TARGET_VELOCITY;
    }

    public double getMinVelocity() {
        return useAutoVelocity ? LAUNCHER_AUTO_MIN_VELOCITY : LAUNCHER_MIN_VELOCITY;
    }

    public boolean atTargetVelocity(){
        return getVelocity() > getMinVelocity();
    }
    /**
     * Use the LAUNCHER_AUTO_* speeds instead of the TeleOp ones. Until Dec 2026 this method had no
     * effect (the speeds it set were never read), so autos have always shot at TeleOp speed. The
     * autos' calls are commented out to keep that proven behaviour; uncomment one to try auto speeds.
     */
    public void setAutoVelocity(){
        useAutoVelocity = true;
    }


    private void setVelocity(double velocity) {
        launcher.setVelocity(velocity);

    }

    public Command periodic() {
        return infinite(() -> {
            if (mode == Launcher.Mode.ON) {
                setVelocity(getTargetVelocity());
            } else {
                setVelocity(0);
            }

            //telemetry.addData("Launcher Velocity", getVelocity());
            //telemetry.addData("Launcher Target", getTargetVelocity());

        });
    }
}
