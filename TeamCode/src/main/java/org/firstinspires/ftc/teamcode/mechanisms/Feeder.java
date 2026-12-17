package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

import java.util.function.BooleanSupplier;

@Config        // FTC Dashboard: 192.168.43.1:8080/dash
@Configurable  // Panels: 192.168.43.1:8001
public class Feeder {

    enum Mode {
        ON,
        OFF
    }
    private CRServo feeder = null;

    public static double onPower = 1;
    public static double offPower = 0;

    public static double numberOfShots = 4;

    private double getNumberOfShotsRemaining = 0;

    private Mode mode = Mode.OFF;

    private final Telemetry telemetry;

    public Feeder(Robot robot) {

        feeder = robot.hardwareMap.get(CRServo.class, "windMill");
        feeder.setPower(0);
        feeder.setDirection(CRServo.Direction.REVERSE);

        telemetry = robot.telemetry;
    }

    public double setGetNumberOfShotsRemaining(){
        return getNumberOfShotsRemaining;
    }

    public Command on() {
        return instant(() -> mode = Mode.ON).requiring(feeder);
    }

    public Command off() {
        return instant(() -> mode = Mode.OFF).requiring(feeder);
    }

    public Command toggle() {
        return conditional(() -> mode == Mode.OFF, on(), off());
    }

    /**
     * Feed only while ready says so, checked every loop, and keep doing it until this command is stopped.
     * The autos race it against a timer:
     *   race(waitMs(shotsWaitTime), robot.feeder.feedWhileReady(robot.launcher::atTargetVelocity))
     * so after each shot, while the flywheel speeds back up, the feeder pauses instead of throwing a slow ball.
     * TeleOp does the same thing by hand in its loop().
     */
    public Command feedWhileReady(BooleanSupplier ready) {
        return infinite(() -> mode = ready.getAsBoolean() ? Mode.ON : Mode.OFF).requiring(feeder);
    }

    public BooleanSupplier isOn(){
        return () -> mode == Mode.ON;
    }

    public Command periodic() {
        return infinite(() -> {
            switch (mode) {
                case ON:
                    feeder.setPower(onPower);
                    break;
                case OFF:
                    feeder.setPower(offPower);
                    break;
            }

            //telemetry.addData("Windmill Is On?", feeder.getPower());

        });
    }
}
