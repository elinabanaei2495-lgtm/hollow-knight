package com.workshop.views.animationManager.enums;

public enum HuskHornHeadAnimationData implements AnimationMetaData{

    NORMAL_MOVING("assets/animations/Husk_HornHead/Walk.png",7,7,1),
    MOVING_TOWARD_KNIGHT("assets/animations/Husk_HornHead/Attack Lunge.png",12,12,1),
    ATTACKING("assets/animations/Husk_HornHead/Attack Lunge_011.png",1,1,1),
    DEAD("assets/animations/Husk_HornHead/Death Land.png",8,8,1),
    HIT("assets/animations/Husk_HornHead/Idle.png",6,6,1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    HuskHornHeadAnimationData(String filePath, int frameCount, int columns, int rows) {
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
