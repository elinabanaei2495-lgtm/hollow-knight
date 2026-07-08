package com.workshop.services;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.workshop.models.gameModels.worlds.DoorData;
import com.workshop.models.gameModels.worlds.SolidBlock;
import com.workshop.models.gameModels.worlds.SpawnPointData;

import java.util.HashMap;
import java.util.Map;

public class MapDataService {

    private final Array<SolidBlock> solidBlocks = new Array<>();
    private final Array<SpawnPointData> spawnPoints = new Array<>();
    private final Array<DoorData> exitDoors = new Array<>();
    private Vector2 initialKnightSpawn = null;
    private Rectangle meetZoteZone = null; // ناحیه ملاقات با زوت (مستطیلی با type=meetZote)

    private int[] backgroundLayers;
    private int[] foregroundLayers;
    private int[] mainLayers;
    private final TiledMap tiledMap;

    public MapDataService(TiledMap tiledMap) {
        this.tiledMap = tiledMap;

        // دیکشنری موقت برای دوختن نقاط فرود به درها
        Map<String, Vector2> tempDoorPoints = new HashMap<>();

        extractPoints(tiledMap, tempDoorPoints);
        extractRectangles(tiledMap, tempDoorPoints);

        // فراخوانی متد دسته‌بندی لایه‌ها
        categorizeGraphicLayers(tiledMap);
    }

    private void extractPoints(TiledMap tiledMap, Map<String, Vector2> tempDoorPoints) {
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {
            if (!(object instanceof RectangleMapObject) && object.getProperties().containsKey("type")) {
                String type = object.getProperties().get("type", String.class);
                float x = object.getProperties().get("x", Float.class);
                float y = object.getProperties().get("y", Float.class);

                if ("spawningPoint".equals(type)) {
                    String creatureType = object.getProperties().get("creatureToSpawn", String.class);
                    if ("HollowKnight".equals(creatureType)) {
                        initialKnightSpawn = new Vector2(x, y);
                    } else {
                        spawnPoints.add(new SpawnPointData(x, y, creatureType));
                    }
                }
                else if ("doorPoint".equals(type)) {
                    String doorName = object.getProperties().get("doorName", String.class);
                    tempDoorPoints.put(doorName, new Vector2(x, y));
                }
            }
        }
    }

    private void extractRectangles(TiledMap tiledMap, Map<String, Vector2> tempDoorPoints) {
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {
            if (object instanceof RectangleMapObject && object.getProperties().containsKey("type")) {
                String type = object.getProperties().get("type", String.class);
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                if ("solid".equals(type)) {
                    boolean isDeadly = object.getProperties().containsKey("deadly") ?
                        object.getProperties().get("deadly", Boolean.class) : false;
                    solidBlocks.add(new SolidBlock(rect.x, rect.y, rect.width, rect.height, isDeadly));
                }
                else if ("meetZote".equals(type)) {
                    meetZoteZone = new Rectangle(rect.x, rect.y, rect.width, rect.height);
                }
                else if ("door".equals(type)) {
                    String name = object.getProperties().get("name", String.class);
                    String targetRoomId = object.getProperties().get("targetRoomId", String.class);
                    String targetWorldName = object.getProperties().containsKey("targetWorldName") ?
                        object.getProperties().get("targetWorldName", String.class) : null;
                    String targetDoorName = object.getProperties().containsKey("targetDoorName") ?
                        object.getProperties().get("targetDoorName", String.class) : null;

                    // وصل کردن مختصات پادری به خود در
                    Vector2 doorSpawnPoint = tempDoorPoints.get(name);
                    if (doorSpawnPoint == null) {
                        System.err.println("هشدار: doorPoint برای دری با نام " + name + " پیدا نشد!");
                        doorSpawnPoint = new Vector2(0, 0);
                    }

                    exitDoors.add(new DoorData(
                        rect.x, rect.y, rect.width, rect.height,
                        name, targetWorldName, targetRoomId, targetDoorName,
                        doorSpawnPoint
                    ));
                }
            }
        }
    }

    // ==========================================
    // متد جا افتاده: دسته‌بندی لایه‌های گرافیکی
    // ==========================================
    private void categorizeGraphicLayers(TiledMap tiledMap) {
        IntArray bgIndices = new IntArray();
        IntArray fgIndices = new IntArray();
        IntArray mainIndices = new IntArray();

        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            String layerName = tiledMap.getLayers().get(i).getName();

            // لایه Objects فقط دیتای منطقی است و نباید رندر شود
            if (layerName.equals("Objects")) continue;

            if (layerName.startsWith("Foreground")) {
                fgIndices.add(i);
            } else if (layerName.startsWith("Main")) {
                mainIndices.add(i);
            } else {
                // هر لایه دیگری غیر از فورگراند و مین، پس‌زمینه محسوب می‌شود
                bgIndices.add(i);
            }
        }

        backgroundLayers = bgIndices.toArray();
        foregroundLayers = fgIndices.toArray();
        mainLayers = mainIndices.toArray();
    }

    // --- Getter ها ---
    public DoorData getDoorByName(String doorName) {
        for (DoorData door : exitDoors) {
            if (door.name != null && door.name.equals(doorName)) {
                return door;
            }
        }
        return null;
    }

    public Array<SolidBlock> getSolidBlocks() { return solidBlocks; }
    public Array<SpawnPointData> getSpawnPoints() { return spawnPoints; }
    public Array<DoorData> getExitDoors() { return exitDoors; }
    public Vector2 getInitialKnightSpawn() { return initialKnightSpawn; }
    public Rectangle getMeetZoteZone() { return meetZoteZone; }

    public int[] getBackgroundLayers() { return backgroundLayers; }
    public int[] getForegroundLayers() { return foregroundLayers; }
    public int[] getMainLayers() { return mainLayers; }
    public TiledMap getTiledMap() { return tiledMap; }
}
