package com.workshop.models.save;

import com.workshop.models.enums.AchievementType;

import java.util.ArrayList;

public class GameState {
    // اطلاعات شوالیه
    public float knightX;
    public float knightY;
    public int hp;
    public int currentSoul;

    // اطلاعات مکان
    public String currentWorldName;
    public String currentRoomId;

    public int falseKnightHp;
    public float falseKnightX;
    public float falseKnightY;
    public boolean isFalseKnightDefeated;

    // کانستراکتور خالی برای اینکه کتابخانه Json بتواند کار کند
    public GameState() {}
}
