

package org.firstinspires.ftc.teamcode.mechanisms;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;



import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

    public class Transfer {

    private final DcMotorEx transfer;

    // =========================================================================
    // [TUNE THESE] Transfer DC Motor Speeds (-1.0 to 1.0)
    // =========================================================================
    public static double INTAKE_SYNC_POWER = 0.85; // Speed when running alongside intake
    public static double FEED_SHOOTER_POWER = 1.0; // Speed when pushing Pollen into shooter
    public static double REVERSE_POWER = -0.85;    // Speed when reversing to clear a jam

    public enum State {
        STOPPED,
        SYNCED_WITH_INTAKE,
        FEEDING_SHOOTER,
        REVERSING
    }

    private State currentState = State.STOPPED;

    /**
     * Constructor: Call inside init() of your OpMode -> new Transfer(hardwareMap);
     */

    public Transfer(HardwareMap hardwareMap) {
        // Make sure "transferMotor" matches your Driver Hub hardware configuration
        transfer = hardwareMap.get(DcMotorEx.class, "transferMotor");

        // Flip FORWARD to REVERSE if positive power pushes Pollen away from the turret
        transfer.setDirection(DcMotorSimple.Direction.FORWARD);

        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        stop();
    }

    /**
     * Spins the transfer forward whenever your intake runs so Pollen travels to the turret.
     */

    public void runWithIntake() {
        transfer.setPower(INTAKE_SYNC_POWER);
        currentState = State.SYNCED_WITH_INTAKE;
    }

    /**
     * Spins the transfer at full feed speed to push staged Pollen into the 6000 RPM flywheel.
     */

    public void feedToShooter() {
        transfer.setPower(FEED_SHOOTER_POWER);
        currentState = State.FEEDING_SHOOTER;
    }

    /**
     * Reverses the transfer to unjam stuck Pollen.
     */

    public void reverse() {
        transfer.setPower(REVERSE_POWER);
        currentState = State.REVERSING;
    }

    /**
     * Stops the transfer immediately (BRAKE mode holds Pollen in place).
     */

    public void stop() {
        transfer.setPower(0.0);
        currentState = State.STOPPED;
    }

    /**
     * Helper method: Pass in your intake motor's current power and the transfer
     * will automatically match it (forward, reverse, or stopped).
     */

    public void syncToIntakePower(double intakePower) {
        if (intakePower > 0.05) {
            runWithIntake();
        } else if (intakePower < -0.05) {
            reverse();
        } else {
            stop();
        }
    }

    public State getState() {
        return currentState;
    }
}

