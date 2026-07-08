package com.workshop.views.animationManager.enums;

public enum KnightAnimationData implements AnimationMetaData {

    IDLE("assets/animations/Idle.png", 9, 9, 1),
    RUN("assets/animations/Run.png", 13, 13, 1),
    JUMP("assets/animations/Knight Jump.png", 6, 6, 1),
    FALL("assets/animations/Knight Fall.png", 6, 6, 1),
    DOUBLE_JUMP("assets/animations/Double jump.png", 8, 8, 1),

    // انیمیشن‌های حمله
    ATTACK("assets/animations/SlashAlt.png", 5, 5, 1),
    RUN_ATTACK("assets/animations/SlashAlt.png", 5, 5, 1),
    AIR_ATTACK("assets/animations/SlashAlt.png", 5, 5, 1),

    UP_ATTACK("assets/animations/UpSlash.png", 5, 5, 1),
    DOWN_ATTACK("assets/animations/DownSlash.png", 5, 5, 1),

    // اکشن‌ها
    FOCUS("assets/animations/Focus.png",4,4,1),
    DASH("assets/animations/Dash.png", 12, 12, 1),
    HIT("assets/animations/Idle Hurt.png", 12, 12, 1),
    DEAD("assets/animations/Death.png", 18, 18, 1);


    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    KnightAnimationData(String filePath, int frameCount, int columns, int rows) {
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
