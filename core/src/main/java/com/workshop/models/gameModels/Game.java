package com.workshop.models.gameModels;

import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.models.gameModels.worlds.World;
import com.workshop.services.MapDataService;

import java.util.HashMap;
import java.util.Map;

public class Game {

    private final static float gravity = 1800.0f;
    private static final Game instance = new Game();
    private final Map<String, World> worlds = new HashMap<>();
    private final HollowKnight hollowKnight = HollowKnight.getInstance();

    private World currWorld = null;
    private Room currRoom = null;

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

        // تست مسیر فایل:
        try {
            new TmxMapLoader().load("assets/tileMaps/RoomOneOfCrossRoads.tmx");
            System.out.println("Path check: File found at assets/tileMaps/RoomOneOfCrossRoads.tmx");
        } catch (Exception e) {
            System.err.println("Path check: File NOT found at assets/tileMaps/RoomOneOfCrossRoads.tmx");
        }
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
        } else {
            System.err.println("خطا: دنیایی با نام '" + targetWorldName + "' پیدا نشد!");
        }
    }

    public static float getGravity() { return gravity; }
    public HollowKnight getHollowKnight() { return hollowKnight; }
    public World getCurrWorld() { return currWorld; }
    public Room getCurrRoom() { return currRoom; }
    public void setCurrRoom(Room currRoom) { this.currRoom = currRoom; }
}
