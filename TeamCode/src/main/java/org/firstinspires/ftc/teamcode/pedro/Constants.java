package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Pedro Pathing set-up for the orange bot: a tank drivetrain (two wheels, see Tank) that knows where
 * it is from its wheel encoders and the IMU (see TankIMULocalizer). Hardware names and measurements
 * are in TankConfig.
 */
public class Constants {
    public static TankConfig tankConfig = new TankConfig();

    // The follower's tuning. These numbers came from the green mentor bot (mecanum) and are a starting
    // point only: run the Foresight tuner (pedro/Tuning) on the orange bot and replace them.
    // The strafe numbers don't matter for a tank, which can't strafe.
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2529400761612781);
                Controller secondaryTranslationalForward = Controller.proportional(0.09345459945828079);
                Controller primaryTranslationalLateral = Controller.proportional(0.28654567416367815);
                Controller secondaryTranslationalLateral = Controller.proportional(0.10587096996205103);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.025120860690390098));
                c.brake.set(Controller.proportionalFeedforward(0.021352731586831583));

                c.headingFeedback.set(Controller.proportional(2.8793484093200847));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06081674387407727, 0.001876662725053994));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07956730834072609, 0.06053703189531383));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.001239950741014053, 0.0015925871077991298));

                c.maxAchievableForwardVelocity.set(39.15853349382216);
                c.maxAchievableStrafeVelocity.set(14.333293539901884);
                c.naturalForwardDeceleration.set(37.179492423362184);
                c.naturalStrafeDeceleration.set(56.9961962043621);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new TankIMULocalizer(h, tankConfig),
                new Tank(h, tankConfig),
                new Foresight(foresightConfig)
        );
    }
}
