package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.*;

import java.util.function.DoubleSupplier;

public class Robot {
    public final HardwareMap hardwareMap;
    public final Telemetry telemetry;
    public final DriveTrain drivetrain;
    public final Intake intake;

    public final Feeder feeder;
    public final Pusher pusher;
    public final Launcher launcher;
    public final LEDs leds;
    //public final Blocker blocker;
    public final Turret turret;
    public final Camera camera;
    //public final TapeSensor tapeSensor;

    public Robot(OpMode opMode) {
        hardwareMap = opMode.hardwareMap;
        // Every telemetry line goes to the Driver Hub, FTC Dashboard (192.168.43.1:8080/dash)
        // and Panels (192.168.43.1:8001). In the simulator: localhost:8080/dash and localhost:8001.
        telemetry = new MultipleTelemetry(
                opMode.telemetry,
                FtcDashboard.getInstance().getTelemetry(),
                PanelsTelemetry.INSTANCE.getFtcTelemetry()
        );

        drivetrain = new DriveTrain(this);
        intake = new Intake(this, (() -> opMode.gamepad1.left_trigger), (() -> - opMode.gamepad1.right_trigger));
        pusher = new Pusher(this);
        launcher = new Launcher(this);
        camera = new Camera(this); // the webcam; the robot still runs if "Webcam 1" isn't in the configuration
        // The turret must come after the drivetrain and the camera: its constructor keeps both, to read the
        // pose and the camera's sightings.
        turret = new Turret(this);
        // Every OpMode (TeleOp and the autos) picks the launcher speed from the distance table, using the
        // turret's distance to the HIVE. "::" passes the method, so the launcher asks for the latest distance each loop.
        launcher.aimWith(turret::getDistanceToHive);
        //blocker = new Blocker(this);
        feeder = new Feeder(this);
        leds = new LEDs(this); // the Blinkin; the robot still runs if "leds" isn't in the configuration
        //tapeSensor = new TapeSensor(this);
    }

}
