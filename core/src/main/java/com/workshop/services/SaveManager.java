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
    private int currentSaveSlot = -1;
    private static final String SAVE_DIR = "core/src/main/java/com/workshop/database/";

    private SaveManager() {}

    public static SaveManager getInstance() {
        if (instance == null) instance = new SaveManager();
        return instance;
    }

    public void saveGame(com.workshop.models.gameModels.Game gameModel) {
        com.workshop.models.save.GameState state = new com.workshop.models.save.GameState();
        com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight knight = gameModel.getHollowKnight();

        state.knightX = knight.getPosition().x;
        state.knightY = knight.getPosition().y;
        state.hp = knight.getHp();
        state.currentSoul = knight.getSoul();

        state.currentWorldName = gameModel.getCurrWorld().getWorldName();
        state.currentRoomId = gameModel.getCurrWorld().getCurrentRoomId();

        com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight boss = gameModel.getCurrRoom().getFalseKnight();
        state.isFalseKnightDefeated = gameModel.isFalseKnightDefeated();

        if (boss != null && boss.getFalseKnightState() != com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState.DEAD) {
            state.falseKnightHp = boss.getHp();
            state.falseKnightX = boss.getPosition().x;
            state.falseKnightY = boss.getPosition().y;
        } else {
            state.falseKnightHp = -1;
        }

        if (currentSaveSlot == -1) {
            currentSaveSlot = findAvailableSlot();
        }

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        String fileName = SAVE_DIR + "save_slot_" + currentSaveSlot + ".json";
        com.badlogic.gdx.Gdx.files.local(fileName).writeString(json.toJson(state), false);
    }

    public void loadGame(com.workshop.models.gameModels.Game gameModel, int slotIndex) {
        String fileName = SAVE_DIR + "save_slot_" + slotIndex + ".json";
        if (!com.badlogic.gdx.Gdx.files.local(fileName).exists()) {
            return;
        }

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        com.workshop.models.save.GameState state = json.fromJson(com.workshop.models.save.GameState.class, com.badlogic.gdx.Gdx.files.local(fileName).readString());

        this.currentSaveSlot = slotIndex;
        com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight knight = gameModel.getHollowKnight();

        gameModel.transitionToDifferentWorld(state.currentWorldName, state.currentRoomId, "spawn_door");

        knight.getPosition().set(state.knightX, state.knightY);
        knight.setHp(state.hp);
        knight.setSoul(state.currentSoul);

        gameModel.setFalseKnightDefeated(state.isFalseKnightDefeated);
        com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight boss = gameModel.getCurrRoom().getFalseKnight();

        if (boss != null) {
            if (state.isFalseKnightDefeated || state.falseKnightHp <= 0) {
                gameModel.getCurrRoom().removeBoss();
            }
            else if (state.falseKnightHp > 0) {
                boss.getPosition().set(state.falseKnightX, state.falseKnightY);
                boss.setHp(state.falseKnightHp);

                if (state.falseKnightHp <= 50) {
                    boss.forcePhaseTwo();
                }
            }
        }

    }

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


    private int findAvailableSlot() {
        for (int i = 1; i <= 4; i++) {
            if (!Gdx.files.local(SAVE_DIR+"save_slot_" + i + ".json").exists()) {
                return i;
            }
        }
        return 4;
    }

    public void saveGlobalData() {
       GlobalState globalState = new com.workshop.models.save.GlobalState();


        globalState.unlockedAchievements = new java.util.ArrayList<>(
            AchievementManager.getInstance().getUnlockedAchievements()
        );
        globalState.killedEnemyTypes = new java.util.ArrayList<>(
            AchievementManager.getInstance().getKilledEnemyTypes()
        );

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        com.badlogic.gdx.Gdx.files.local(SAVE_DIR+"global_data.json").writeString(json.toJson(globalState), false);
    }

    public void loadGlobalData() {
        if (!com.badlogic.gdx.Gdx.files.local(SAVE_DIR+"global_data.json").exists()) return;

        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        GlobalState globalState = json.fromJson(GlobalState.class,
            com.badlogic.gdx.Gdx.files.local(SAVE_DIR+"global_data.json").readString()
        );

        if (globalState.unlockedAchievements != null) {
            AchievementManager.getInstance()
                .setUnlockedAchievements(new java.util.HashSet<>(globalState.unlockedAchievements));
        }
        if (globalState.killedEnemyTypes != null) {
            AchievementManager.getInstance()
                .setKilledEnemyTypes(new java.util.HashSet<>(globalState.killedEnemyTypes));
        }
    }

    public void startNewGame(com.workshop.models.gameModels.Game gameModel) {
        this.currentSaveSlot = -1;

        gameModel.reset();
    }

    public int getCurrentSaveSlot() { return currentSaveSlot; }
    public void setCurrentSaveSlot(int slot) { this.currentSaveSlot = slot; }
}
