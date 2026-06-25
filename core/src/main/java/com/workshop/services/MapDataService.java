package com.workshop.services;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.workshop.models.gameModels.worlds.DoorData;
import com.workshop.models.gameModels.worlds.SolidBlock;
import com.workshop.models.gameModels.worlds.SpawnPointData;

public class MapDataService {

    private final Array<SolidBlock> solidBlocks;
    private final Array<SpawnPointData> spawnPoints;

    // ۱. اضافه شدن لیست درهای خروج
    private final Array<DoorData> exitDoors;

    private int[] backgroundLayers;
    private int[] foregroundLayers;
    private int[] mainLayers;

    public MapDataService(TiledMap tiledMap) {
        this.solidBlocks = new Array<>();
        this.spawnPoints = new Array<>();

        // ۲. مقداردهی اولیه لیست درها
        this.exitDoors = new Array<>();

        extractSolidBlocks(tiledMap);
        extractSpawnPoints(tiledMap);

        // ۳. صدا زدن متد استخراج درها
        extractExitDoors(tiledMap);

        categorizeGraphicLayers(tiledMap);
    }

    private void extractExitDoors(TiledMap tiledMap) {
        // فرض می‌کنیم درها رو هم تو همون لایه Objects قرار دادی
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {

            // بررسی می‌کنیم که آبجکت حتماً مستطیل باشه و کلید targetRoomId رو داشته باشه
            if (object instanceof RectangleMapObject && object.getProperties().containsKey("targetRoomId")) {

                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                // ۱. خوندن اسم اتاقِ مقصد (اجباری)
                String targetRoomId = object.getProperties().get("targetRoomId", String.class);

                // ۲. خوندن نام دنیای مقصد (اختیاری)
                // اگر این متغیر تو Tiled تنظیم نشده باشه، مقدارش null می‌مونه
                // که یعنی جابه‌جایی فقط داخل همین دنیای فعلیه
                String targetWorldName = null;
                if (object.getProperties().containsKey("targetWorldName")) {
                    targetWorldName = object.getProperties().get("targetWorldName", String.class);
                }

                // ۳. خوندن مختصات ورود در اتاق جدید
                // اگر یادت رفت تو Tiled مقدار بدی، دیفالت ۰ در نظر می‌گیره تا بازی کرش نکنه
                float targetSpawnX = 0f;
                if (object.getProperties().containsKey("targetSpawnX")) {
                    targetSpawnX = object.getProperties().get("targetSpawnX", Float.class);
                }

                float targetSpawnY = 0f;
                if (object.getProperties().containsKey("targetSpawnY")) {
                    targetSpawnY = object.getProperties().get("targetSpawnY", Float.class);
                }

                // ساختن آبجکت DoorData با فرمت جدید و اضافه کردن به لیست درها
                exitDoors.add(new DoorData(
                    rect.x, rect.y, rect.width, rect.height,
                    targetWorldName, targetRoomId, targetSpawnX, targetSpawnY
                ));
            }
        }
    }

    private void extractSpawnPoints(TiledMap tiledMap) {
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {
            if (object.getProperties().containsKey("creatureToSpawn")) {
                String creatureType = object.getProperties().get("creatureToSpawn", String.class);
                float x = object.getProperties().get("x", Float.class);
                float y = object.getProperties().get("y", Float.class);
                spawnPoints.add(new SpawnPointData(x, y, creatureType));
            }
        }
    }

    private void extractSolidBlocks(TiledMap tiledMap) {
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {
            // برای اینکه درهای خروج رو به اشتباه به عنوان دیوار (SolidBlock) نشناسه،
            // شرط گذاشتیم که فقط اونایی دیوارن که targetRoomId "نداشته" باشن
            if (object instanceof RectangleMapObject && !object.getProperties().containsKey("targetRoomId")) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                boolean isDeadly = false;
                if (object.getProperties().containsKey("deadly")) {
                    isDeadly = object.getProperties().get("deadly", Boolean.class);
                }

                // اگر property خاصی به اسم isSpawnPoint نداره، پس دیواره
                if (!object.getProperties().containsKey("creatureToSpawn")) {
                    solidBlocks.add(new SolidBlock(rect.x, rect.y, rect.width, rect.height, isDeadly));
                }
            }
        }
    }

    private void categorizeGraphicLayers(TiledMap tiledMap) {
        IntArray bgIndices = new IntArray();
        IntArray fgIndices = new IntArray();
        IntArray mainIndices = new IntArray();

        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            String layerName = tiledMap.getLayers().get(i).getName();

            if (layerName.equals("Objects")) continue;

            if (layerName.startsWith("Foreground")) {
                fgIndices.add(i);
            } else if (layerName.startsWith("Main")) {
                mainIndices.add(i);
            } else {
                bgIndices.add(i);
            }
        }

        backgroundLayers = bgIndices.toArray();
        foregroundLayers = fgIndices.toArray();
        mainLayers = mainIndices.toArray();
    }

    // --- Getter ها ---
    public Array<SolidBlock> getSolidBlocks() { return solidBlocks; }
    public Array<SpawnPointData> getSpawnPoints() { return spawnPoints; }

    // ۵. Getter برای درهای خروج
    public Array<DoorData> getExitDoors() { return exitDoors; }

    public int[] getBackgroundLayers() { return backgroundLayers; }
    public int[] getForegroundLayers() { return foregroundLayers; }
    public int[] getMainLayers() { return mainLayers; }
}
