package com.workshop.models.save;

import com.workshop.models.enums.AchievementType;
import java.util.ArrayList;

public class GlobalState {
    // 🌟 ذخیره اچیومنت‌ها و دشمنان کشته شده به صورت لیستِ سراسری
    public ArrayList<AchievementType> unlockedAchievements = new ArrayList<>();
    public ArrayList<String> killedEnemyTypes = new ArrayList<>();

    public GlobalState() {}
}
