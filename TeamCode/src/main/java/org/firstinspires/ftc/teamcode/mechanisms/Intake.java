package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import static com.pedropathing.ivy.commands.Commands.infinite;

/**
 * The orange bot's intake: the "intake" motor plus two continuous servos, left_intake_servo and
 * right_intake_servo, that all run at the same power (from the starter bot).
 *
 * The power comes from the driver: right trigger pulls POLLEN in, left trigger pushes it out
 * (power = right trigger - left trigger, from -1 to 1). While the feeder is feeding, the intake also gets
 * FEED_BOOST extra power: it helps push stuck POLLEN along toward the launcher (the starter bot did this too).
 */
@Config
public class Intake {

    public static double FEED_BOOST = 0.5;

    private final DcMotorEx intakeMotor;
    private final CRServo leftServo, rightServo;
    private final DoubleSupplier driverPower;
    private BooleanSupplier feeding = () -> false;
    private final Telemetry telemetry;

    public Intake(Robot robot, DoubleSupplier driverPower) {
        intakeMotor = robot.hardwareMap.get(DcMotorEx.class, "intake");                // port 3
        leftServo = robot.hardwareMap.get(CRServo.class, "left_intake_servo");          // servo port 1
        rightServo = robot.hardwareMap.get(CRServo.class, "right_intake_servo");        // servo port 0
        // The two servos face each other, so one turns the other way for both to pull POLLEN in.
        rightServo.setDirection(DcMotorSimple.Direction.REVERSE);
        this.driverPower = driverPower;
        telemetry = robot.telemetry;
    }

    /** Add FEED_BOOST while this says the feeder is feeding. Robot.java hands it the feeder's isOn(). */
    public void boostWhile(BooleanSupplier feeding) {
        this.feeding = feeding;
    }

    /** Runs every loop: set all three to the driver's power, plus the boost while feeding. */
    public Command periodic() {
        return infinite(() -> {
            double power = driverPower.getAsDouble() + (feeding.getAsBoolean() ? FEED_BOOST : 0);
            power = Math.max(-1, Math.min(1, power));
            intakeMotor.setPower(power);
            leftServo.setPower(power);
            rightServo.setPower(power);
            telemetry.addData("Intake power", "%.2f", power);
        });
    }
}
