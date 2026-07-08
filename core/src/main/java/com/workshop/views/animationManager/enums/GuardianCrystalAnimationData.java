package com.workshop.views.animationManager.enums;

public enum GuardianCrystalAnimationData implements AnimationMetaData {

    NORMAL_MOVING("assets/animations/Crystallized/Idle.png", 5, 5, 1),
    MOVING_TOWARD_KNIGHT("assets/animations/Crystallized/Run.png", 6, 6, 1),
    ATTACKING("assets/animations/Crystallized/Shoot.png", 7, 7, 1),
    DEAD("assets/animations/Crystallized/Death Land.png", 3, 3, 1),
    HIT("assets/animations/Crystallized/Idle.png", 5, 5, 1),
    LASER_BEAM("assets/animations/Effects/CrystalLaser.png", 11, 11, 1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    GuardianCrystalAnimationData(String filePath, int frameCount, int columns, int rows) {
        this.filePath = filePath;
        this.frameCount = frameCount;
        this.columns = columns;
        this.rows = rows;
    }

    @Override public String getFilePath() { return filePath; }
    @Override public int getFrameCount() { return frameCount; }
    @Override public int getColumns() { return columns; }
    @Override public int getRows() { return rows; }
}
