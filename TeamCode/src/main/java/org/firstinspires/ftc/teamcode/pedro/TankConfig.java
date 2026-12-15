package org.firstinspires.ftc.teamcode.pedro;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot.LogoFacingDirection;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot.UsbFacingDirection;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Settings for the orange bot's tank drivetrain (Tank) and its wheel-encoder localizer (TankIMULocalizer).
 * Everything that is a guess says "check": measure it on the real robot, then type the real value here.
 */
public class TankConfig {
    // Hardware names: must match the Driver Hub configuration (the starter bot used these).
    public String leftName = "backLeft";     // port 0
    public String rightName = "backRight";   // port 1
    public String imuName = "imu";           // the Control Hub's built-in IMU

    // The starter bot had left FORWARD and right REVERSE, and its to-do list said "Reverse driving direction":
    // it drove backwards. Both are flipped here. The simulator agrees: like a real robot, the left motor
    // must be REVERSED to drive forward. If pushing the stick forward spins the robot, flip just one.
    public DcMotorSimple.Direction leftDirection = DcMotorSimple.Direction.REVERSE;
    public DcMotorSimple.Direction rightDirection = DcMotorSimple.Direction.FORWARD;

    // Brake when the driver lets go of the sticks (the robot stops quicker and doesn't drift).
    public boolean manualBrakeMode = true;

    // How the Control Hub is mounted. check: look at the hub on the robot.
    public LogoFacingDirection logoFacingDirection = LogoFacingDirection.UP;
    public UsbFacingDirection usbFacingDirection = UsbFacingDirection.FORWARD;

    // Encoder ticks -> inches. check: motor and wheel.
    //   ticks per wheel turn: 537.7 for a goBILDA 312 RPM motor (28 ticks x 19.2:1 gearbox).
    //   wheel diameter: 96 mm = 3.78 in. (robot-profiles/mentors-orange.json uses the same numbers.)
    // Calibrate: push the robot exactly 48 in straight ahead, read "left ticks" and "right ticks"
    // in telemetry, and set INCHES_PER_TICK = 48 / (the average of the two).
    public double ticksPerWheelTurn = 537.7;
    public double wheelDiameterIn = 96 / 25.4;

    public double inchesPerTick() {
        return Math.PI * wheelDiameterIn / ticksPerWheelTurn;
    }
}
