package com.workshop.services.eventManagers;

import com.workshop.models.enums.AchievementType;
import com.workshop.models.enums.EventType;
import java.util.HashSet;
import java.util.Set;

public class AchievementManager {
    private static AchievementManager instance;
    private Set<AchievementType> unlockedAchievements = new HashSet<>();

    private Set<String> killedEnemyTypes = new HashSet<>();
    private final int TOTAL_ENEMY_TYPES = 4; // come and turn this to 4

    private AchievementManager() {}

    public static AchievementManager getInstance() {
        if (instance == null) instance = new AchievementManager();
        return instance;
    }

    // بررسی و ثبت انواع دشمنان کشته شده
    public void registerEnemyKilled(String enemyType) {
        killedEnemyTypes.add(enemyType);

        if (killedEnemyTypes.size() >= TOTAL_ENEMY_TYPES) {
            unlock(AchievementType.TRUE_HUNTER);
        }
    }

    public void unlock(AchievementType achievement) {
        if (!unlockedAchievements.contains(achievement)) {
            unlockedAchievements.add(achievement);

            EventManager.getInstance().notify(EventType.ACHIEVEMENT_UNLOCKED, achievement);

            com.workshop.services.SaveManager.getInstance().saveGlobalData();
        }
    }


    public Set<AchievementType> getUnlockedAchievements() {
        return unlockedAchievements;
    }

    public void setUnlockedAchievements(Set<AchievementType> unlockedAchievements) {
        this.unlockedAchievements = unlockedAchievements;
    }

    public Set<String> getKilledEnemyTypes() {
        return killedEnemyTypes;
    }

    public void setKilledEnemyTypes(Set<String> killedEnemyTypes) {
        this.killedEnemyTypes = killedEnemyTypes;
    }
    public boolean isUnlocked(AchievementType achievement) {
        return unlockedAchievements.contains(achievement);
    }


}
