package com.workshop.models.enums;

public enum AchievementType {

    COMPLETION("Completion", "assets/Achievements/achievement__0000_100_complete.png"),
    SPEEDRUN("Speedrunner", "assets/Achievements/achievement_fast_completionist.png"),
    TRUE_HUNTER("True Hunter", "assets/Achievements/achievement_Hunter_Marks.png"),
    DEFEAT_FALSE_KNIGHT("Defeat False Knight", "assets/Achievements/achievement__0031_false_knight_dream.png");

    public final String title;
    public final String iconPath; // اسم متغیر رو هم برای خوانایی بهتر عوض کردیم

    AchievementType(String title, String iconPath) {
        this.title = title;
        this.iconPath = iconPath;
    }
}
