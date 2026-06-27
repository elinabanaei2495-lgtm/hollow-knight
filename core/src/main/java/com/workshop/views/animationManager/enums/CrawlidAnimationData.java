package com.workshop.views.animationManager.enums;

public enum CrawlidAnimationData implements AnimationMetaData{
    NORMAL_MOVING("assets/animations/Crawlid/Walk.png",4,4,1),
    MOVING_TOWARD_KNIGHT("assets/animations/Crawlid/Walk.png",4,4,1),
    ATTACKING("assets/animations/Crawlid/Walk.png",4,4,1),
    DEAD("assets/animations/Crawlid/Death Land.png",2,2,1),
    HIT("assets/animations/Crawlid/Walk.png",4,4,1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

   CrawlidAnimationData(String filePath, int frameCount, int columns, int rows) {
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
