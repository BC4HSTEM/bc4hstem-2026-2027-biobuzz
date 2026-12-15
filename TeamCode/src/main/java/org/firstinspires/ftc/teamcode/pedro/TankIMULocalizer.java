package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.localization.Localizer;
import com.pedropathing.localization.MotionState;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Where the orange bot is, from its two drive wheels' encoders and the Control Hub's IMU.
 * The orange bot has no odometry pods or Pinpoint, so this is what Pedro Pathing uses to know the pose.
 *
 * Each loop:
 *   distance moved = the average of how far the left and right wheels turned (in inches)
 *   heading        = the IMU's yaw (more trustworthy than the wheels, which slip when turning)
 * then it moves the pose that far along the heading. A tank robot can't slide sideways,
 * so there is no sideways part. Wheels slip a little, so the pose drifts over a match: expect
 * to be a few inches off after a lot of driving.
 */
public class TankIMULocalizer implements Localizer {
    private final DcMotorEx left, right;
    private final IMU imu;
    private final List<LynxModule> hubs;
    private final double inchesPerTick;
    private final GoBildaPinpointDriver simStartPose;   // only in the simulator (see setPose)

    private Pose pose = new Pose(0, 0, 0);
    private Velocity velocity = Velocity.zero();
    private double lastLeft, lastRight, lastYaw;
    private long lastTimeNs;

    public TankIMULocalizer(HardwareMap hardwareMap, TankConfig config) {
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        left = hardwareMap.get(DcMotorEx.class, config.leftName);
        right = hardwareMap.get(DcMotorEx.class, config.rightName);
        // Same directions as the drivetrain, so driving forward counts up on both sides.
        left.setDirection(config.leftDirection);
        right.setDirection(config.rightDirection);
        inchesPerTick = config.inchesPerTick();

        imu = hardwareMap.get(IMU.class, config.imuName);
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(config.logoFacingDirection, config.usbFacingDirection)));

        // The simulator adds a device called "simStartPose" so setPose can also place the simulated robot
        // on the field. The real robot doesn't have it: get() throws, and we carry on without it.
        GoBildaPinpointDriver sim;
        try {
            sim = hardwareMap.get(GoBildaPinpointDriver.class, "simStartPose");
        } catch (RuntimeException notInTheSimulator) {
            sim = null;
        }
        simStartPose = sim;

        reset();
    }

    @Override
    public void update() {
        for (LynxModule hub : hubs) hub.clearBulkCache();

        long now = System.nanoTime();
        double dt = (now - lastTimeNs) / 1e9;
        lastTimeNs = now;

        double l = left.getCurrentPosition(), r = right.getCurrentPosition();
        double forward = ((l - lastLeft) + (r - lastRight)) / 2.0 * inchesPerTick;
        lastLeft = l;
        lastRight = r;

        double yaw = yaw();
        double turned = wrap(yaw - lastYaw);
        lastYaw = yaw;

        // Move along the average heading of this step (half way through the turn): more accurate on curves.
        double midHeading = pose.heading() + turned / 2;
        double dx = forward * Math.cos(midHeading);
        double dy = forward * Math.sin(midHeading);
        pose = new Pose(pose.x() + dx, pose.y() + dy, normalize(pose.heading() + turned));
        if (dt > 0) velocity = new Velocity(dx / dt, dy / dt, turned / dt);
    }

    /** Pedro (and TeleOp) set the start pose here. Before START in the simulator, it also moves the robot there. */
    @Override
    public void setPose(Pose newPose) {
        pose = newPose;
        lastYaw = yaw();
        if (simStartPose != null) {
            simStartPose.setPosition(new Pose2D(DistanceUnit.INCH, newPose.x(), newPose.y(), AngleUnit.RADIANS, newPose.heading()));
        }
    }

    @Override
    public MotionState state() {
        return MotionState.ofVelocity(pose, velocity);
    }

    /** Start counting from here: remember the encoders and heading as they are now. */
    @Override
    public void reset() {
        lastLeft = left.getCurrentPosition();
        lastRight = right.getCurrentPosition();
        lastYaw = yaw();
        lastTimeNs = System.nanoTime();
        velocity = Velocity.zero();
    }

    @Override
    public Map<String, Object> debug() {
        Map<String, Object> map = new HashMap<>();
        map.put("left ticks", left.getCurrentPosition());
        map.put("right ticks", right.getCurrentPosition());
        map.put("imu yaw (deg)", Math.toDegrees(yaw()));
        return map;
    }

    private double yaw() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    }

    /** An angle change between -180° and 180° (in radians), so crossing 180° doesn't look like a full spin. */
    private static double wrap(double a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }

    /** A heading between 0 and 360° (in radians), the way Pedro keeps it. */
    private static double normalize(double a) {
        a %= 2 * Math.PI;
        return a < 0 ? a + 2 * Math.PI : a;
    }
}
