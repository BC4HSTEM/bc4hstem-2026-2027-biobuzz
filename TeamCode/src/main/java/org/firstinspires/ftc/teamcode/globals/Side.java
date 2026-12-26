package org.firstinspires.ftc.teamcode.globals;

public enum Side {
    INSTANCE;

    public enum PositionSide {
       FLOWER_SIDE,
        NON_FLOWER_SIDE
    }

    private PositionSide selectedPositionSide = PositionSide.FLOWER_SIDE;

    public void setPositionSide(PositionSide positionSide){
        selectedPositionSide = positionSide;
    }

    public PositionSide getPositionSide(){
        return selectedPositionSide;
    }

    public static Side getInstance(){
        return INSTANCE;
    }
}