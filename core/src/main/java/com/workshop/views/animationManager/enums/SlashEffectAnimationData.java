package com.workshop.views.animationManager.enums;


public enum SlashEffectAnimationData implements AnimationMetaData {

    SLASH("assets/animations/Effects/SlashEffectAlt.png", 6, 6, 1),
    UP_SLASH("assets/animations/Effects/UpSlashEffect.png", 5, 5, 1),
    DOWN_SLASH("assets/animations/Effects/DownSlashEffect.png", 5, 5, 1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    SlashEffectAnimationData(String filePath, int frameCount, int columns, int rows) {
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
