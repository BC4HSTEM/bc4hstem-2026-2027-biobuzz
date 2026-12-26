package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.drivetrain.Drivetrain;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.HashMap;
import java.util.Map;

/**
 * A tank (two-wheel, "differential") drivetrain for Pedro Pathing. Pedro 3 ships Mecanum and Swerve,
 * so this is our own, written the same way as Pedro's Mecanum class.
 *
 * Pedro asks for three powers: forward, strafe (sideways) and turn. A tank robot can't move sideways,
 * so strafe is ignored:
 *   left wheel  = forward - turn
 *   right wheel = forward + turn
 * Positive turn spins the robot counter-clockwise (to the left), the same as Pedro's Mecanum.
 * Because it can't strafe, follow paths whose heading follows the path (tangential heading):
 * the robot then points where it is going, and the turn power keeps it on the line.
 */
public class Tank implements Drivetrain {
    public final TankConfig config;
    private final DcMotorEx left, right;
    private final double[] wheelPowers = new double[2];   // [left, right], after scaling into -1..1
    private DrivePowers drivePowers = DrivePowers.zero();

    public Tank(HardwareMap hardwareMap, TankConfig config) {
        this.config = config;
        left = hardwareMap.get(DcMotorEx.class, config.leftName);
        right = hardwareMap.get(DcMotorEx.class, config.rightName);
        left.setDirection(config.leftDirection);
        right.setDirection(config.rightDirection);
        setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    /** The two wheel powers before scaling; they can be bigger than 1. */
    private static double[] wheelPowersUnscaled(DrivePowers p) {
        return new double[]{p.forward() - p.turn(), p.forward() + p.turn()};
    }

    @Override
    public void drive(DrivePowers powers, boolean manual) {
        setZeroPowerBehavior(manual && config.manualBrakeMode ? DcMotor.ZeroPowerBehavior.BRAKE : DcMotor.ZeroPowerBehavior.FLOAT);
        drivePowers = powers;
        double[] p = wheelPowersUnscaled(powers);
        // If either wheel asks for more than full power, slow both by the same amount, so the robot
        // still turns along the same curve, just slower.
        double max = Math.max(1.0, Math.max(Math.abs(p[0]), Math.abs(p[1])));
        wheelPowers[0] = p[0] / max;
        wheelPowers[1] = p[1] / max;
        left.setPower(wheelPowers[0]);
        right.setPower(wheelPowers[1]);
    }

    /** How much of "delta" can be added to "current" before a wheel goes past full power (Pedro uses this). */
    @Override
    public double maxScaling(DrivePowers current, DrivePowers delta) {
        double lambda = 1.0;
        double[] a = wheelPowersUnscaled(current), b = wheelPowersUnscaled(delta);
        for (int i = 0; i < 2; i++) {
            if (Math.abs(b[i]) < 1e-9) continue;
            double t1 = (1.0 - a[i]) / b[i], t2 = (-1.0 - a[i]) / b[i];
            if (t1 >= 0 && t1 < lambda) lambda = t1;
            if (t2 >= 0 && t2 < lambda) lambda = t2;
        }
        return Math.max(0.0, Math.min(1.0, lambda));
    }

    @Override
    public void stop() {
        stop(config.manualBrakeMode);
    }

    @Override
    public void stop(boolean brake) {
        setZeroPowerBehavior(brake ? DcMotor.ZeroPowerBehavior.BRAKE : DcMotor.ZeroPowerBehavior.FLOAT);
        left.setPower(0);
        right.setPower(0);
    }

    /** Pedro's speed limit in any direction, blended between forward (x) and sideways (y). Same as Mecanum. */
    @Override
    public double interpolateVelocity(double xRadius, double yRadius, double theta) {
        return 1.0 / (Math.abs(Math.cos(theta)) / xRadius + Math.abs(Math.sin(theta)) / yRadius);
    }

    @Override
    public Map<String, Object> debug() {
        Map<String, Object> map = new HashMap<>();
        map.put("forward", drivePowers.forward());
        map.put("strafe (ignored)", drivePowers.strafe());
        map.put("turn", drivePowers.turn());
        map.put("leftWheelPower", wheelPowers[0]);
        map.put("rightWheelPower", wheelPowers[1]);
        return map;
    }

    private void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
        left.setZeroPowerBehavior(behavior);
        right.setZeroPowerBehavior(behavior);
    }
}
