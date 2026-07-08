package com.workshop.views.animationManager.enums;

/**
 * مسیر اسپرایت‌شیت Idle زوت را با فایل خودت جایگزین کن.
 * پارامترها به ترتیب: مسیر فایل، تعداد کل فریم‌ها، تعداد ستون‌ها، تعداد ردیف‌ها
 */
public enum ZoteAnimationData implements AnimationMetaData {

    IDLE("assets/animations/Zote/Idle.png", 5, 5, 1);

    private final String filePath;
    private final int frameCount;
    private final int columns;
    private final int rows;

    ZoteAnimationData(String filePath, int frameCount, int columns, int rows) {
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
