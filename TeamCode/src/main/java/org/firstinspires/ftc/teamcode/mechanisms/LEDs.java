package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.hardware.rev.RevBlinkinLedDriver.BlinkinPattern;

import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * The REV Blinkin LEDs.
 * With no OpMode running, the Blinkin shows its own idle pattern (orange/green), set on the device.
 * The code only changes it to the alliance colour once an alliance is chosen.
 */
@Config        // FTC Dashboard: 192.168.43.1:8080/dash
@Configurable  // Panels: 192.168.43.1:8001
public class LEDs {

    public static BlinkinPattern RED_ALLIANCE = BlinkinPattern.LIGHT_CHASE_RED;
    public static BlinkinPattern BLUE_ALLIANCE = BlinkinPattern.LIGHT_CHASE_BLUE;

    private RevBlinkinLedDriver blinkin = null;

    public LEDs(Robot robot) {
        // try/catch: hardwareMap.get throws if "leds" isn't in the robot's configuration. Catching it
        // keeps every OpMode running on a robot without LEDs; blinkin just stays null.
        try {
            blinkin = robot.hardwareMap.get(RevBlinkinLedDriver.class, "leds");
        } catch (IllegalArgumentException e) {
            robot.telemetry.addLine("No \"leds\" in the configuration: LEDs are off");
        }
    }

    /** Flow the chosen alliance's colour. */
    public void showAlliance() {
        if (blinkin == null) return;   // no LEDs on this robot: nothing to do
        if (Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED) {
            blinkin.setPattern(RED_ALLIANCE);
        } else {
            blinkin.setPattern(BLUE_ALLIANCE);
        }
    }
}