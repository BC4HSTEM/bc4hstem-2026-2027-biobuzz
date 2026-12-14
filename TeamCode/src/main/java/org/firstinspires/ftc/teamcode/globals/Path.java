package org.firstinspires.ftc.teamcode.globals;

import com.pedropathing.math.Pose;

public enum Path {
    INSTANCE;

    public enum PositionToFollow {
        PATH_1,
        PATH_2,
        PATH_3,
        PATH_4
    }

    // Where the robot was when the last auto stopped. Kept here (an enum singleton) because it lives as long as
    // the Robot Controller app, so TeleOp can read what the auto saved. RobotOpMode clears it when an auto starts
    // and saves it when an auto stops, so TeleOp never starts from an old run's pose.
    private Pose finalAutoPose = null;

    // [CHANGE 5] Fallback start poses if TeleOp runs without Auto first
    private static final Pose RED_START_POSE = new Pose(12.0, 24.0, 0.0);
    private static final Pose BLUE_START_POSE = new Pose(129.5, 117.5, Math.PI);

    private PositionToFollow selectedPathToFollow = PositionToFollow.PATH_1;

    public void setSelectedPathToFollow(PositionToFollow positionSide){
        selectedPathToFollow = positionSide;
    }

    public PositionToFollow getSelectedPathToFollow(){
        return selectedPathToFollow;
    }

    public void setFinalAutoPose(Pose finalPose){
        finalAutoPose = finalPose;
    }

    /** Forget the saved pose. RobotOpMode calls it when an auto starts. */
    public void clearFinalAutoPose(){
        finalAutoPose = null;
    }

    public Pose getFinalAutoPose(){
        return finalAutoPose;
    }

    public Pose getRedStartPose(){
        return RED_START_POSE;
    }

    public Pose getBlueStartPose() {
        return BLUE_START_POSE;
    }

    public static Path getInstance(){
        return INSTANCE;
    }
}