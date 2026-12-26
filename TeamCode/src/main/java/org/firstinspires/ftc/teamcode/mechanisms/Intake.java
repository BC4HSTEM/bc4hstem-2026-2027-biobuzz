package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.robot.Robot;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import java.util.function.DoubleSupplier;

public class Intake {

    enum Mode {
        ON,
        OFF,
        REVERSE
    }

    private final DcMotorEx intakeMotor;
    private Mode mode = Mode.OFF;

    public static double fastPower = 0;

    private DoubleSupplier fastForwardPower;
    public static double offPower = 0;
    public static double reversePower = 0;

    private DoubleSupplier fastReversePower;

    private final Telemetry telemetry;

    public Intake(Robot robot) {
        intakeMotor = robot.hardwareMap.get(DcMotorEx.class, "intake");
        telemetry = robot.telemetry;

        intakeMotor.setZeroPowerBehavior(BRAKE);
    }

    public Intake(Robot robot, DoubleSupplier ldsPower, DoubleSupplier rdsPower) {
        intakeMotor = robot.hardwareMap.get(DcMotorEx.class, "intake");
        telemetry = robot.telemetry;

        fastForwardPower = ldsPower;
        fastReversePower = rdsPower;
        intakeMotor.setZeroPowerBehavior(BRAKE);
    }



    public Command on() {

        return instant(() ->
                mode = Mode.ON

        ).requiring(intakeMotor);
    }

    public Command off() {

        return instant(() -> mode = Mode.OFF).requiring(intakeMotor);
    }

    public Command reverse() {
        return instant(() -> mode = Mode.REVERSE).requiring(intakeMotor);
    }

    public Command toggle() {
        return conditional(() -> mode == Mode.OFF, on(), off());
    }

    public Command periodic() {
        telemetry.addData("Intake Current", intakeMotor.getCurrent(CurrentUnit.MILLIAMPS));
        telemetry.addData("Intake Velocity", intakeMotor.getVelocity());
        telemetry.addData("Intake Mode", mode);

        return infinite(() -> {
            switch (mode) {
                case ON:
                    intakeMotor.setPower(fastForwardPower.getAsDouble());
                    break;
                case OFF:
                    intakeMotor.setPower(offPower);
                    break;
                case REVERSE:
                    intakeMotor.setPower(fastReversePower.getAsDouble());
                    break;
            }


        });
    }
}
