package com.workshop.views.animationManager.enums;

public enum MossflyAnimationData implements AnimationMetaData{
    NORMAL_MOVING("assets/animations/Mossfly/Shake.png",3,3,1),
    MOVING_TOWARD_KNIGHT("assets/animations/Mossfly/Fly.png",4,4,1),
    ATTACKING("assets/animations/Mossfly/Fly.png",4,4,1),
    DEAD("assets/animations/Mossfly/Death Land.png",2,2,1),
    HIT("assets/animations/Mossfly/Fly.png",4,4,1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    MossflyAnimationData(String filePath, int frameCount, int columns, int rows) {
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
