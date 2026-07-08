package com.workshop.models.save;

import com.workshop.models.enums.AchievementType;
import java.util.ArrayList;

public class GlobalState {
    public ArrayList<AchievementType> unlockedAchievements = new ArrayList<>();
    public ArrayList<String> killedEnemyTypes = new ArrayList<>();

    public GlobalState() {}
}
