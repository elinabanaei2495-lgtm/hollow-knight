package com.workshop.services;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Json;
import com.workshop.models.save.GameState;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.save.GlobalState;
import com.workshop.services.eventManagers.AchievementManager;

public class SaveManager {
    private static SaveManager instance;
    private int currentSaveSlot = -1;// -1 یعنی بازی جدید است
    private static final String SAVE_DIR = "saveFiles/";

    private SaveManager() {}

    public static SaveManager getInstance() {
        if (instance == null) instance = new SaveManager();
        return instance;
    }

    // متد ۱: ذخیره بازی
    public void saveGame(com.workshop.models.gameModels.Game gameModel) {
        com.workshop.models.save.GameState state = new com.workshop.models.save.GameState();
        com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight knight = gameModel.getHollowKnight();

        // ۱. استخراج اطلاعات شوالیه (اضافه شدن maxHp برای رفع باگ خون)
        state.knightX = knight.getPosition().x;
        state.knightY = knight.getPosition().y;
        state.hp = knight.getHp();
        state.currentSoul = knight.getSoul();

        // ۲. استخراج اطلاعات مکان
        state.currentWorldName = gameModel.getCurrWorld().getWorldName();
        state.currentRoomId = gameModel.getCurrWorld().getCurrentRoomId();

        // ۳. استخراج اطلاعات باس فایت
        com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight boss = gameModel.getCurrRoom().getFalseKnight();
        state.isFalseKnightDefeated = gameModel.isFalseKnightDefeated();

        if (boss != null && boss.getFalseKnightState() != com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState.DEAD) {
            state.falseKnightHp = boss.getHp();
            state.falseKnightX = boss.getPosition().x;
            state.falseKnightY = boss.getPosition().y;
        } else {
            state.falseKnightHp = -1; // -1 یعنی باسی در اتاق نیست
        }

        // پیدا کردن اسلات و ذخیره
        if (currentSaveSlot == -1) {
            currentSaveSlot = findAvailableSlot();
        }

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        String fileName = SAVE_DIR + "save_slot_" + currentSaveSlot + ".json";
        com.badlogic.gdx.Gdx.files.local(fileName).writeString(json.toJson(state), false);
        System.out.println("Game saved to " + fileName);
    }

    public void loadGame(com.workshop.models.gameModels.Game gameModel, int slotIndex) {
        String fileName = SAVE_DIR + "save_slot_" + slotIndex + ".json";
        if (!com.badlogic.gdx.Gdx.files.local(fileName).exists()) {
            System.out.println("Save file not found!");
            return;
        }

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        com.workshop.models.save.GameState state = json.fromJson(com.workshop.models.save.GameState.class, com.badlogic.gdx.Gdx.files.local(fileName).readString());

        this.currentSaveSlot = slotIndex;
        com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight knight = gameModel.getHollowKnight();

        // ۱. ابتدا اتاق را لود می‌کنیم تا مپ ساخته شود
        gameModel.transitionToDifferentWorld(state.currentWorldName, state.currentRoomId, "spawn_door");

        // ۲. تنظیم اطلاعات شوالیه (ترتیب maxHp و hp بسیار مهم است)
        knight.getPosition().set(state.knightX, state.knightY);
        knight.setHp(state.hp);
        knight.setSoul(state.currentSoul);

        // ۳. اعمال وضعیت باس فایت توسط کارگردان (SaveManager)
        gameModel.setFalseKnightDefeated(state.isFalseKnightDefeated);
        com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight boss = gameModel.getCurrRoom().getFalseKnight();

        if (boss != null) {
            if (state.isFalseKnightDefeated || state.falseKnightHp <= 0) {
                gameModel.getCurrRoom().removeBoss();
            }
            else if (state.falseKnightHp > 0) {
                // تنظیم مقادیرِ مدل زنده
                boss.getPosition().set(state.falseKnightX, state.falseKnightY);
                boss.setHp(state.falseKnightHp);

                // چک کردن فاز دوم (چون MAX_HP کلاس ۱۰۰ است، نصف آن ۵۰ می‌شود)
                if (state.falseKnightHp <= 50) {
                    boss.forcePhaseTwo();
                }
            }
        }

        System.out.println("Game loaded from " + fileName);
    }

    // متد ۳: خواندن تمام اسلات‌ها برای منوی شروع
    public GameState[] getAllSaveSlots() {
        GameState[] slots = new GameState[4];
        Json json = new Json();
        for (int i = 1; i <= 4; i++) {
            String fileName = SAVE_DIR+"save_slot_" + i + ".json";
            if (Gdx.files.local(fileName).exists()) {
                slots[i - 1] = json.fromJson(GameState.class, Gdx.files.local(fileName).readString());
            }
        }
        return slots;
    }

    // متد کمکی: پیدا کردن اسلات خالی
    private int findAvailableSlot() {
        for (int i = 1; i <= 4; i++) {
            if (!Gdx.files.local(SAVE_DIR+"save_slot_" + i + ".json").exists()) {
                return i;
            }
        }
        return 4; // اگر پر بود، روی آخری بنویس
    }

    public void saveGlobalData() {
       GlobalState globalState = new com.workshop.models.save.GlobalState();

        // تبدیل Set به ArrayList برای ذخیره امن
        globalState.unlockedAchievements = new java.util.ArrayList<>(
            AchievementManager.getInstance().getUnlockedAchievements()
        );
        globalState.killedEnemyTypes = new java.util.ArrayList<>(
            AchievementManager.getInstance().getKilledEnemyTypes()
        );

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        com.badlogic.gdx.Gdx.files.local(SAVE_DIR+"global_data.json").writeString(json.toJson(globalState), false);
        System.out.println("Global data (Achievements) saved!");
    }

    public void loadGlobalData() {
        if (!com.badlogic.gdx.Gdx.files.local(SAVE_DIR+"global_data.json").exists()) return;

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        GlobalState globalState = json.fromJson(GlobalState.class,
            com.badlogic.gdx.Gdx.files.local(SAVE_DIR+"global_data.json").readString()
        );

        // برگرداندن به حالت HashSet و تزریق به AchievementManager
        if (globalState.unlockedAchievements != null) {
            AchievementManager.getInstance()
                .setUnlockedAchievements(new java.util.HashSet<>(globalState.unlockedAchievements));
        }
        if (globalState.killedEnemyTypes != null) {
            AchievementManager.getInstance()
                .setKilledEnemyTypes(new java.util.HashSet<>(globalState.killedEnemyTypes));
        }
    }

    // 🌟 متد آپدیت شده و هماهنگ با معماری شما برای شروع بازی جدید
    public void startNewGame(com.workshop.models.gameModels.Game gameModel) {
        // ۱. اسلات سیو رو ریست می‌کنیم تا روی یک اسلات خالی ذخیره بشه
        this.currentSaveSlot = -1;

        // ۲. نابود کردن وضعیت قبلی و ساخت دوباره‌ی کل بازی از پایه
        gameModel.reset();

        System.out.println("New game initialized. Progress reset for the current session.");
    }

    public int getCurrentSaveSlot() { return currentSaveSlot; }
    public void setCurrentSaveSlot(int slot) { this.currentSaveSlot = slot; }
}
