package com.workshop.views.animationManager.enums;

public enum FalseKnightAnimationData implements AnimationMetaData {
    IDlE("assets/animations/False_knight/Idle.png",5,5,1),
    MACE_SLAM_TO_KNIGHT("assets/animations/False_knight/Attack.png",3,3,1),
    MACE_SLAM_TO_FLOOR("assets/animations/False_knight/Attack.png",3,3,1),
    CHARGE_RUN("assets/animations/False_knight/Run.png",5,5,1),
    LEAP("assets/animations/False_knight/Jump.png",4,4,1),
    STUNNED("assets/animations/False_knight/Body.png",5,5,1),
    STUNNED_HIT("assets/animations/False_knight/Body.png",5,5,1),
    DEAD("assets/animations/False_knight/DeathLand.png",11,11,1),
    HIT("assets/animations/False_knight/Idle.png",5,5,1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    FalseKnightAnimationData(String filePath, int frameCount, int columns, int rows) {
        this.filePath = filePath;
        this.frameCount = frameCount;
        this.columns = columns;
        this.rows = rows;
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    @Override
    public int getFrameCount() {
        return frameCount;
    }

    @Override
    public int getColumns() {
        return columns;
    }

    @Override
    public int getRows() {
        return rows;
    }
}
