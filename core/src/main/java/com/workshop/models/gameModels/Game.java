package com.workshop.models.gameModels;

import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.models.gameModels.worlds.World;
import com.workshop.services.MapDataService;
import com.workshop.services.eventManagers.EventManager;

import java.util.HashMap;
import java.util.Map;

public class Game {

    private final static float gravity = 1800.0f;
    private static final Game instance = new Game();
    private final Map<String, World> worlds = new HashMap<>();
    private final HollowKnight hollowKnight = HollowKnight.getInstance();

    private World currWorld = null;
    private Room currRoom = null;

    // در کلاس Game
    private float totalPlayTime = 0f;
    private boolean godMode = false;
    private boolean noclip = false;
    private boolean emergencyHealArmed = false;
    // این متغیر را بالای کلاس (کنار بقیه فیلدها) تعریف کن
    private boolean falseKnightDefeated = false;
    private int deathCount = 0;
    private int killCount = 0;
    private boolean gameWon = false;

    public boolean isGameWon() { return gameWon; }
    public void setGameWon(boolean gameWon) { this.gameWon = gameWon; }


    public boolean isEmergencyHealArmed() {
        return emergencyHealArmed;
    }

    public void setEmergencyHealArmed(boolean emergencyHealArmed) {
        this.emergencyHealArmed = emergencyHealArmed;
    }

    public void addPlayTime(float delta) {
        this.totalPlayTime += delta;
    }

    public float getTotalPlayTime() {
        return this.totalPlayTime;
    }

    private Game() {
        initWorlds();
    }

    public static Game getInstance() {
        return instance;
    }

    private void initWorlds() {
        // ساخت دنیاها و اتاق‌ها
        World crossroads = new World("Crossroads");
        Room cross1 = new Room(new MapDataService(new TmxMapLoader().load("assets/tileMaps/RoomOneOfCrossRoads.tmx")));
        crossroads.addRoom("roomOne", cross1);

        Room cross2 = new Room(new MapDataService(new TmxMapLoader().load("assets/tileMaps/FalseKnightRoom.tmx")));
        crossroads.addRoom("roomTwo",cross2);


        World greenPath = new World("GreenPath");
        Room green1 = new Room(new MapDataService(new TmxMapLoader().load("assets/tileMaps/RoomOneOfGreenPath.tmx")));
        greenPath.addRoom("roomThree", green1);

        worlds.put(crossroads.getWorldName(), crossroads);
        worlds.put(greenPath.getWorldName(), greenPath);

        // تنظیم نقطه شروع
        this.currWorld = crossroads;
        this.currWorld.setStartingRoom("roomOne");

        this.currRoom = this.currWorld.getCurrentRoom();

        // تنظیم داینامیک جایگاه اولیه شوالیه (New Game) از روی Tiled
        Vector2 startPos = this.currRoom.getMapDataService().getInitialKnightSpawn();
        if (startPos != null) {
            hollowKnight.getPosition().set(startPos);
        } else {
            System.err.println("هشدار: نقطه شروع HollowKnightStart در نقشه پیدا نشد.");
            hollowKnight.getPosition().set(100f, 100f);
        }
    }

    public void update(float delta) {
        if (currRoom != null) {
            currRoom.update(delta);
        }
    }

    // متد انتقال بین دنیاهای مختلف با استفاده از targetDoorName
    public void transitionToDifferentWorld(String targetWorldName, String targetRoomId, String targetDoorName) {
        World nextWorld = worlds.get(targetWorldName);

        if (nextWorld != null) {
            this.currWorld = nextWorld;
            this.currWorld.transitionToRoom(targetRoomId, targetDoorName);
           EventManager.getInstance().notify(EventType.WORLD_CHANGED, currWorld.getWorldName());
        } else {
            System.err.println("خطا: دنیایی با نام '" + targetWorldName + "' پیدا نشد!");
        }
    }

    public void reset() {

        this.deathCount = 0;
        this.killCount = 0;
        // ۱. پاک کردن تمام دنیاها و مپ‌های قبلی از حافظه
        this.worlds.clear();

        // ۲. ریست کردن متغیرهای وضعیت بازی
        this.totalPlayTime = 0f;
        this.falseKnightDefeated = false;

        // ۳. ریست کردن وضعیت شوالیه
        this.hollowKnight.setHp(8);
        this.hollowKnight.setSoul(0);
        // نکته: موقعیت (Position) شوالیه در متد initWorlds تنظیم می‌شود

        // ۴. ساخت دوباره‌ی دنیاها از صفر (انگار بازی تازه باز شده)
        initWorlds();

        // ۵. پرتاب رویداد برای پخش شدن موزیکِ مپِ شروع
        EventManager.getInstance().notify(com.workshop.models.enums.EventType.WORLD_CHANGED, this.currWorld.getWorldName());
        this.gameWon = false;
    }

    // 🌟 متد آپدیت شده‌ی ریسپاون
    public void respawn() {
        // ۱. پر کردن خون و خالی کردن روح
        this.hollowKnight.setHp(8);
        this.hollowKnight.setSoul(0);
        this.hollowKnight.getVelocity().set(0, 0);

        // با این خط به مغز شوالیه می‌گوییم که سر پا بایستد و دکمه‌ها را آزاد کند
        this.hollowKnight.setActionState(ActionState.NONE);

        // ۳. به بازی می‌گوییم که فراموش کند باس‌فایت کشته شده بود!
        this.falseKnightDefeated = false;

        // ۴. پاک کردن تمام مپ‌های کثیف و ساخت مجدد دنیای بازی از صفر
        this.worlds.clear();
        initWorlds();

        // ۵. پخش مجدد موسیقی مپ شروع
        com.workshop.services.eventManagers.EventManager.getInstance().notify(
            com.workshop.models.enums.EventType.WORLD_CHANGED,
            this.currWorld.getWorldName()
        );
        this.gameWon = false;
    }

    public static float getGravity() { return gravity; }
    public HollowKnight getHollowKnight() { return hollowKnight; }
    public World getCurrWorld() { return currWorld; }
    public Room getCurrRoom() { return currRoom; }
    public void setCurrRoom(Room currRoom) { this.currRoom = currRoom; }
    public boolean isGodMode() {
        return godMode;
    }

    public void setGodMode(boolean godMode) {
        this.godMode = godMode;
    }

    public boolean isNoclip() {
        return noclip;
    }

    public void setNoclip(boolean noclip) {
        this.noclip = noclip;
    }
    public boolean isFalseKnightDefeated() {
        return falseKnightDefeated;
    }

    public void setFalseKnightDefeated(boolean falseKnightDefeated) {
        this.falseKnightDefeated = falseKnightDefeated;
    }

    public void incrementDeathCount() { this.deathCount++; }
    public void incrementKillCount() { this.killCount++; }

    // متدهای دریافت آمار
    public int getDeathCount() { return this.deathCount; }
    public int getKillCount() { return this.killCount; }
}
