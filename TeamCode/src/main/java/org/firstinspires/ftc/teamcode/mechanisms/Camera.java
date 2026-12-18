package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.commands.Commands.infinite;

import android.util.Size;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.globals.Alliance;
import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

/**
 * The camera: a Logitech C920 webcam ("Webcam 1") that looks for our alliance's HIVE by its AprilTags.
 *
 * In BIOBUZZ the tags sit under each CELL in groups of four (a "cluster"). The SDK turns a cluster into one
 * detection whose ftcPose points at the CELL opening. Every loop, periodic() does these steps:
 *   1. Ask the AprilTag processor what it saw in its latest picture (getDetections).
 *   2. Keep only clusters of our alliance's HIVE: their names start with RED or BLUE ("RED SCORING", "RED AUDIENCE").
 *   3. Of those, keep the nearest CELL, the one the turret aims at too.
 *   4. Remember its range (inches), bearing (degrees, + = to the left) and elevation, and show them in telemetry.
 *   5. Work out where the CELL is from the robot's center (forward and left, in inches), using where the lens
 *      sits on the robot (CAMERA_FORWARD_IN and the values under it).
 * Other code asks seesHive(), getRangeInches() and getBearingDegrees(). The turret uses hasNewSighting(),
 * getCellForwardInches() and getCellLeftInches() to aim at the CELL the camera sees (see Turret).
 *
 * Tags move with the HIVE when it TIPS, so they say where the CELL is, not where the robot is on the field.
 *
 * FTC Dashboard's Camera view shows what the webcam sees (192.168.43.1:8080/dash; in the simulator,
 * localhost:8080/dash). saveSnapshot("name") saves the next picture for the notebook: on the robot to the
 * Control Hub's /sdcard, in the simulator to Pictures/Partytime lab. Add it to a ShopTalk note with Library.
 *
 * @Config and @Configurable put the "public static" values in FTC Dashboard and Panels, where they can be
 * changed while the robot runs. Changes there are lost at restart: type good values back here.
 * Values marked "at start" are read once, when the OpMode builds the robot.
 */
@Config        // FTC Dashboard: 192.168.43.1:8080/dash
@Configurable  // Panels: 192.168.43.1:8001
public class Camera {

    // [CHANGE 1] The webcam's name in the Driver Hub configuration. A robot without it still runs.
    public static String WEBCAM_NAME = "Webcam 1";

    // [CHANGE 2] Picture size, at start. 640 x 480 is calibrated in the SDK for the C920; other sizes may not be.
    public static int WIDTH_PX = 640;
    public static int HEIGHT_PX = 480;

    // Send the picture to FTC Dashboard's Camera view (at start), at most this many frames a second.
    // Streaming costs the Control Hub some time every frame: turn it off for matches if loops get slow.
    public static boolean STREAM_TO_DASHBOARD = true;
    public static int DASHBOARD_MAX_FPS = 10;

    // [TUNE] Decimation: the processor shrinks the picture by this much before looking for tags.
    // Higher = faster, but tags far away are missed. 2 sees up to about 8 ft on a C920; try 1 for farther.
    // (The simulator ignores it.)
    public static double DECIMATION = 2;

    // [TUNE] A sighting older than this counts as lost, so nothing acts on where the HIVE was a moment ago.
    public static double MAX_AGE_MS = 250;

    // [CHANGE 3] Where the lens sits on the robot, from the robot's center (inches: + forward, + left), and which
    // way it looks (degrees, + = turned left; 0 = straight ahead). These are for a camera fixed to the chassis,
    // the same as the robot profile (robot-profiles/mentors-green.json). Measure them on the robot.
    // A camera on the turret would turn with it: then the turret would need its own angle added here.
    public static double CAMERA_FORWARD_IN = 7.0;
    public static double CAMERA_LEFT_IN = 0.0;
    public static double CAMERA_HEADING_DEG = 0.0;

    private final Telemetry telemetry;
    private VisionPortal portal = null;
    private AprilTagProcessor tags = null;
    private double appliedDecimation = -1;

    // The latest sighting, kept between loops (see step 4).
    private boolean seesHive = false;
    private String cellName = "";
    private double rangeInches = 0, bearingDegrees = 0, elevationDegrees = 0;
    private int percentFound = 0;
    private long seenAtNanos = 0;
    // Step 5: the CELL from the robot's center, and whether this loop brought a new sighting.
    private double cellForwardInches = 0, cellLeftInches = 0;
    private boolean newSighting = false;

    public Camera(Robot robot) {
        telemetry = robot.telemetry;
        // try/catch: hardwareMap.get throws if the webcam isn't in the configuration. Catching it keeps every
        // OpMode running without a camera; portal stays null and seesHive() is always false.
        WebcamName webcam;
        try {
            webcam = robot.hardwareMap.get(WebcamName.class, WEBCAM_NAME);
        } catch (IllegalArgumentException e) {
            telemetry.addLine("No \"" + WEBCAM_NAME + "\" in the configuration: the camera is off");
            return;
        }

        // The SDK's tag library for this season is the default. Inches and degrees, like the rest of our code.
        tags = new AprilTagProcessor.Builder()
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();
        portal = new VisionPortal.Builder()
                .setCamera(webcam)
                .setCameraResolution(new Size(WIDTH_PX, HEIGHT_PX))
                .addProcessor(tags)
                .build();

        if (STREAM_TO_DASHBOARD) FtcDashboard.getInstance().startCameraStream(portal, DASHBOARD_MAX_FPS);
    }

    /** True when the camera saw one of our alliance's CELLS within the last MAX_AGE_MS. */
    public boolean seesHive() {
        return seesHive && (System.nanoTime() - seenAtNanos) / 1e6 <= MAX_AGE_MS;
    }

    /** Straight-line distance from the lens to the CELL opening, in inches (only meaningful if seesHive()). */
    public double getRangeInches() {
        return rangeInches;
    }

    /** How far to turn to face the CELL, in degrees: + = it is to the left of where the camera looks. */
    public double getBearingDegrees() {
        return bearingDegrees;
    }

    /**
     * True only in the loop that brought a new sighting of our HIVE. The turret turns each new sighting into
     * a spot on the field, using where the robot is right then.
     */
    public boolean hasNewSighting() {
        return newSighting;
    }

    /** How far in front of the robot's center the CELL is, in inches, at the last sighting (- = behind). */
    public double getCellForwardInches() {
        return cellForwardInches;
    }

    /** How far left of the robot's center the CELL is, in inches, at the last sighting (- = to the right). */
    public double getCellLeftInches() {
        return cellLeftInches;
    }

    /** Saves the next picture (without outlines) as VisionPortal-<name>.png, for the notebook. */
    public void saveSnapshot(String name) {
        if (portal != null) portal.saveNextFrameRaw(name);
    }

    /** Stops the camera. RobotOpMode.stop() calls it, so the next OpMode can open the webcam again. */
    public void close() {
        if (portal != null) portal.close();
        portal = null;
        tags = null;
    }

    public Command periodic() {
        return infinite(() -> {
            newSighting = false;
            if (tags == null) return;   // no camera on this robot

            // DECIMATION can change in FTC Dashboard: hand the new value to the processor when it does.
            if (DECIMATION != appliedDecimation) {
                tags.setDecimation((float) DECIMATION);
                appliedDecimation = DECIMATION;
            }

            // Step 1: what the processor saw in its latest picture. getFreshDetections() is null when no new
            // picture came since the last loop: then keep the last sighting (seesHive() ages it out).
            List<AprilTagDetection> fresh = tags.getFreshDetections();
            if (fresh != null) {
                boolean red = Alliance.getInstance().getAllianceTeam() == Alliance.AllianceTeam.RED;
                AprilTagClusterDetection nearest = null;
                for (AprilTagDetection d : fresh) {
                    // Step 2: our alliance's clusters only. A cluster without a pose can't be aimed at.
                    if (!(d instanceof AprilTagClusterDetection) || d.ftcPose == null) continue;
                    AprilTagClusterDetection c = (AprilTagClusterDetection) d;
                    if (!c.metadata.name.startsWith(red ? "RED" : "BLUE")) continue;
                    // Step 3: the nearest one.
                    if (nearest == null || c.ftcPose.range < nearest.ftcPose.range) nearest = c;
                }
                // Step 4: remember it.
                seesHive = nearest != null;
                if (nearest != null) {
                    cellName = nearest.metadata.name;
                    rangeInches = nearest.ftcPose.range;
                    bearingDegrees = nearest.ftcPose.bearing;
                    elevationDegrees = nearest.ftcPose.elevation;
                    percentFound = nearest.percentClusterFound;
                    seenAtNanos = System.nanoTime();
                    newSighting = true;

                    // Step 5: ftcPose.y is how far ahead of the lens the CELL is, ftcPose.x how far to the right
                    // (inches, flat on the floor; height is ftcPose.z and doesn't matter for aiming sideways).
                    // Turn that by the way the lens looks, then add where the lens sits.
                    double ahead = nearest.ftcPose.y;
                    double left = -nearest.ftcPose.x;
                    double look = Math.toRadians(CAMERA_HEADING_DEG);
                    cellForwardInches = CAMERA_FORWARD_IN + ahead * Math.cos(look) - left * Math.sin(look);
                    cellLeftInches = CAMERA_LEFT_IN + ahead * Math.sin(look) + left * Math.cos(look);
                }
            }

            if (seesHive()) {
                telemetry.addData("Camera", "%s: %.1f in, turn %.1f°, up %.1f° (%d%% of its tags)",
                        cellName, rangeInches, bearingDegrees, elevationDegrees, percentFound);
            } else {
                telemetry.addData("Camera", "no %s HIVE in view", Alliance.getInstance().getAllianceTeam());
            }
        });
    }
}
