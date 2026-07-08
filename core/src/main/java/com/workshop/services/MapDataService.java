package com.workshop.services;

import com.badlogic.gdx.maps.MapGroupLayer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapImageLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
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
        extractZonesAndDoors(tiledMap, tempDoorPoints);

        categorizeGraphicLayers(tiledMap);
    }

    // ==========================================
    // ابزارهای کمکی برای خواندن آبجکت‌های Tiled
    // ==========================================

    /**
     * نوع آبجکت را برمی‌گرداند.
     * نسخه‌های جدید Tiled فیلد Type را با کلید "class" ذخیره می‌کنند،
     * پس هر دو کلید بررسی می‌شوند تا هیچ آبجکتی از قلم نیفتد.
     */
    private String getObjectType(MapObject object) {
        if (object.getProperties().containsKey("type")) {
            return object.getProperties().get("type", String.class);
        }
        if (object.getProperties().containsKey("class")) {
            return object.getProperties().get("class", String.class);
        }
        return null;
    }

    /**
     * نام آبجکت را از فیلد استاندارد Name می‌خواند و اگر خالی بود،
     * از پراپرتی سفارشی name برمی‌دارد.
     */
    private String getObjectName(MapObject object) {
        if (object.getName() != null) {
            return object.getName();
        }
        if (object.getProperties().containsKey("name")) {
            return object.getProperties().get("name", String.class);
        }
        return null;
    }

    /**
     * مستطیل آبجکت را برمی‌گرداند؛ حتی وقتی آبجکت مستطیل ساده نباشد
     * (مثلا وقتی در به صورت Tile Object یعنی با عکس داخل مپ گذاشته شده باشد).
     */
    private Rectangle getObjectBounds(MapObject object) {
        if (object instanceof RectangleMapObject) {
            return ((RectangleMapObject) object).getRectangle();
        }

        if (object.getProperties().containsKey("x") && object.getProperties().containsKey("y")) {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            float width = object.getProperties().containsKey("width") ?
                object.getProperties().get("width", Float.class) : 0f;
            float height = object.getProperties().containsKey("height") ?
                object.getProperties().get("height", Float.class) : 0f;
            return new Rectangle(x, y, width, height);
        }

        return null;
    }

    // ==========================================
    // استخراج دیتا از همه لایه‌های آبجکت (نه فقط لایه Objects)
    // ==========================================

    private void extractPoints(TiledMap tiledMap, Map<String, Vector2> tempDoorPoints) {
        for (MapLayer layer : tiledMap.getLayers()) {
            for (MapObject object : layer.getObjects()) {
                String type = getObjectType(object);
                if (type == null) continue;

                if ("spawningPoint".equals(type)) {
                    float x = object.getProperties().get("x", Float.class);
                    float y = object.getProperties().get("y", Float.class);

                    String creatureType = object.getProperties().get("creatureToSpawn", String.class);
                    if ("HollowKnight".equals(creatureType)) {
                        initialKnightSpawn = new Vector2(x, y);
                    } else {
                        spawnPoints.add(new SpawnPointData(x, y, creatureType));
                    }
                }
                else if ("doorPoint".equals(type)) {
                    float x = object.getProperties().get("x", Float.class);
                    float y = object.getProperties().get("y", Float.class);

                    String doorName = object.getProperties().get("doorName", String.class);
                    tempDoorPoints.put(doorName, new Vector2(x, y));
                }
            }
        }
    }

    private void extractZonesAndDoors(TiledMap tiledMap, Map<String, Vector2> tempDoorPoints) {
        for (MapLayer layer : tiledMap.getLayers()) {
            for (MapObject object : layer.getObjects()) {
                String type = getObjectType(object);
                if (type == null) continue;

                Rectangle rect = getObjectBounds(object);
                if (rect == null) continue;

                if ("solid".equals(type)) {
                    boolean isDeadly = object.getProperties().containsKey("deadly") ?
                        object.getProperties().get("deadly", Boolean.class) : false;
                    solidBlocks.add(new SolidBlock(rect.x, rect.y, rect.width, rect.height, isDeadly));
                }
                else if ("meetZote".equals(type)) {
                    meetZoteZone = new Rectangle(rect.x, rect.y, rect.width, rect.height);
                }
                else if ("door".equals(type)) {
                    String name = getObjectName(object);

                    // بررسی ایمن سایر ویژگی‌ها تا اگر در Tiled تعریف نشده بودند، کرش نکند
                    String targetRoomId = object.getProperties().containsKey("targetRoomId") ?
                        object.getProperties().get("targetRoomId", String.class) : null;

                    String targetWorldName = object.getProperties().containsKey("targetWorldName") ?
                        object.getProperties().get("targetWorldName", String.class) : null;

                    String targetDoorName = object.getProperties().containsKey("targetDoorName") ?
                        object.getProperties().get("targetDoorName", String.class) : null;

                    // وصل کردن مختصات پادری به خود در
                    Vector2 doorSpawnPoint = tempDoorPoints.get(name);

                    // برای درِ پایانی نیازی به doorSpawnPoint نداریم، پس نباید به خاطرش ارور بدهد
                    if (doorSpawnPoint == null && targetRoomId != null) {
                        System.err.println("هشدار: doorPoint برای دری با نام " + name + " پیدا نشد!");
                        doorSpawnPoint = new Vector2(0, 0);
                    }

                    exitDoors.add(new DoorData(
                        rect.x, rect.y, rect.width, rect.height,
                        name, targetWorldName, targetRoomId, targetDoorName,
                        doorSpawnPoint
                    ));

                    // پرینت تشخیصی: هر دری که واقعا پارس شده اینجا دیده می‌شود
                    System.out.println("Door loaded: " + name + " (layer: " + layer.getName() + ")");
                }
            }
        }
    }

    // ==========================================
    // دسته‌بندی لایه‌های گرافیکی
    // ==========================================
    private void categorizeGraphicLayers(TiledMap tiledMap) {
        IntArray bgIndices = new IntArray();
        IntArray fgIndices = new IntArray();
        IntArray mainIndices = new IntArray();

        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            MapLayer layer = tiledMap.getLayers().get(i);

            // فقط لایه‌های آبجکت (دیتای منطقی) رندر نمی‌شوند؛
            // لایه‌های کاشی، عکس (Image Layer مثل بک‌گراند) و گروه همگی گرافیکی‌اند
            boolean isRenderable = layer instanceof TiledMapTileLayer
                || layer instanceof TiledMapImageLayer
                || layer instanceof MapGroupLayer;
            if (!isRenderable) continue;

            String layerName = layer.getName();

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
