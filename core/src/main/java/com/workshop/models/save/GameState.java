package com.workshop.models.save;

import com.workshop.models.enums.AchievementType;

import java.util.ArrayList;

public class GameState {

    public float knightX;
    public float knightY;
    public int hp;
    public int currentSoul;


    public String currentWorldName;
    public String currentRoomId;

    public int falseKnightHp;
    public float falseKnightX;
    public float falseKnightY;
    public boolean isFalseKnightDefeated;

    public GameState() {}
}
