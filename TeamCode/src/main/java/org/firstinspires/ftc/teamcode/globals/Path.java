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