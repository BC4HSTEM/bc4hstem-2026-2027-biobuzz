package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.Tests;

/**
 * Pedro's tuning procedures for the orange bot (tank drivetrain, wheel-encoder localizer).
 * The mecanum and Pinpoint tuners are left out: the orange bot has neither.
 * Calibrate TankConfig's inches per tick first (push 48 in), then run the Foresight tuner.
 * Skip its strafe steps: a tank can't strafe.
 */
public class Tuning {
    @Tuner
    public static Procedure tests() {
        return new Tests(h -> new Tank(h, Constants.tankConfig), h -> new TankIMULocalizer(h, Constants.tankConfig), () -> new Foresight(Constants.foresightConfig));
    }

    @Tuner
    public static Procedure foresightTuner() {
        return new ForesightTuner(h -> new TankIMULocalizer(h, Constants.tankConfig), h -> new Tank(h, Constants.tankConfig));
    }
}
