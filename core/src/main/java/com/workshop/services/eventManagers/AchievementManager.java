package com.workshop.services.eventManagers;

import com.workshop.models.enums.AchievementType;
import com.workshop.models.enums.EventType;
import java.util.HashSet;
import java.util.Set;

public class AchievementManager {
    private static AchievementManager instance;
    private Set<AchievementType> unlockedAchievements = new HashSet<>();

    // متغیرهای مربوط به دستاورد شکارچی
    private Set<String> killedEnemyTypes = new HashSet<>();
    private final int TOTAL_ENEMY_TYPES = 4; // Crawlid, HuskHornhead, Mossfly // come and turn this to 4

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
        // این شرط باعث میشه حتی اگه هزار بار تابع صدا زده بشه، دستاورد فقط یک بار باز بشه
        if (!unlockedAchievements.contains(achievement)) {
            unlockedAchievements.add(achievement);

            // خبر دادن به کل بازی از طریق بلندگوی مرکزی
            EventManager.getInstance().notify(EventType.ACHIEVEMENT_UNLOCKED, achievement);
        }
    }

    public boolean isUnlocked(AchievementType achievement) {
        return unlockedAchievements.contains(achievement);
    }
}
