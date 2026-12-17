package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.Robot;

@Config        // FTC Dashboard: 192.168.43.1:8080/dash
@Configurable  // Panels: 192.168.43.1:8001
public class Pusher {

    enum Mode {
        UP,
        DOWN
    }

    private Servo pusher = null;

    public static double upPosition = 0.86;
    public static double downPosition = 0.17;

    private Pusher.Mode mode = Mode.UP;

    private final Telemetry telemetry;

    public Pusher(Robot robot){
        pusher = robot.hardwareMap.get(Servo.class, "pusher");

        telemetry = robot.telemetry;
    }

    public Command pusherUp() {

        return instant(() -> mode = Mode.UP).requiring(pusher);
    }

    public Command pusherDown() {

        return instant(() -> mode = Mode.DOWN).requiring(pusher);
    }

    public Command periodic() {
        telemetry.addData("Pusher Is At Position", pusher.getPosition());

        return infinite(() -> {
            switch (mode) {
                case UP:

                    pusher.setPosition(upPosition);
                    //telemetry.addData("Up was pressed", pusher.getPosition());
                    break;
                case DOWN:
                    pusher.setPosition(downPosition);
                    //telemetry.addData("Down was pressed", pusher.getPosition());
                    break;
            }

        });
    }
}
